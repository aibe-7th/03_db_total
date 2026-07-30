# 실습 가이드 — Spring AI 3단계로 걱정인형 만들기

이 저장소는 **기본 세팅 → 채팅 메모리 → RAG** 순서로 Spring AI 를 익히는 실습 프로젝트입니다.
각 단계는 앞 단계가 동작해야 다음으로 넘어갈 수 있게 구성되어 있고, 단계마다 **확인 지점**과
실습 중 실제로 부딪혔던 **함정**을 함께 적어 두었습니다.

- Spring Boot 4.1.0 / Spring AI 2.0.0 / Java 17
- 채팅 모델 : Groq (`openai/gpt-oss-120b`)
- 임베딩 모델 : Cloudflare Workers AI (`@cf/baai/bge-m3`, 1024차원)
- 저장소 : Neon(PostgreSQL) + pgvector
- 화면 : JSP (WAR 패키징)

세 제공자 모두 **OpenAI 호환 API** 라서 `spring-ai-starter-model-openai` 하나로 채팅과 임베딩을
모두 처리합니다. 별도 스타터를 추가하는 대신 `baseUrl` 만 갈아 끼우는 것이 이 실습의 핵심 아이디어입니다.

---

## 0. 준비물

| 항목 | 발급처 | 무료 여부 |
|---|---|---|
| Groq API Key | https://console.groq.com/keys | 무료 티어 |
| Cloudflare API Token + Account ID | https://dash.cloudflare.com → AI → Workers AI | 무료 티어 |
| PostgreSQL (pgvector) | https://console.neon.tech | 무료 티어 |

`.env.dev.sample` 을 `.env.dev` 로 복사해 값을 채웁니다. `application-dev.properties` 의
`spring.config.import=optional:file:.env.dev[.properties]` 덕분에 자동으로 읽힙니다.
`.env.dev` 는 `.gitignore` 대상이므로 절대 커밋하지 않습니다.

```bash
cp .env.dev.sample .env.dev
./mvnw spring-boot:run
# http://localhost:8080
```

---

## 1단계 — 기본 세팅

**목표** : 사용자 입력을 LLM 에 보내고 답을 받아 화면에 띄운다.

### 1-1. 자동 구성 끄기

`application-ai.properties` 에서 모델 자동 구성을 전부 끕니다.

```properties
spring.ai.model.chat=none
spring.ai.model.embedding=none
```

스타터가 만들어 주는 기본 빈은 `spring.ai.openai.api-key` 하나만 바라보기 때문에,
채팅(Groq)과 임베딩(Cloudflare)의 **엔드포인트와 키가 서로 다른** 이 구성에서는 쓸 수 없습니다.
그래서 `AiConfig` 에서 빈을 직접 만듭니다.

### 1-2. 설정값을 타입 안전하게 받기

`CloudflareProperties`, `GroqProperties` 는 `@ConfigurationProperties` 레코드입니다.
`WorrydollApplication` 의 `@ConfigurationPropertiesScan` 으로 등록됩니다.

### 1-3. ChatModel / ChatClient 빈 만들기

`AiConfig#groqChatModel` 은 `OpenAiChatModel` 에 Groq 의 `baseUrl` 과 키를 넣어 만듭니다.
`ChatClient` 는 그 위에 시스템 프롬프트(걱정인형 캐릭터)를 얹은 고수준 API 입니다.

### 1-4. 화면 연결

`ChatMessageController` → `ChatMessageService.chat()` → `ChatClient` → JSP.

> **확인 지점** : 로그인 후 채팅을 보내면 걱정인형이 한국어로 답한다.

### ⚠️ 함정 1 — 임베딩 응답에 `usage` 가 없다

```
com.openai.errors.OpenAIInvalidDataException: `usage` is not set
    at ...OpenAiEmbeddingModel.generateEmbeddingResponse
```

Cloudflare 의 OpenAI 호환 임베딩 응답은 `{object, data, model}` 만 돌려주는데,
Spring AI 2.0 이 쓰는 openai-java SDK 는 `usage` 를 **필수 필드**로 읽습니다.
설정으로는 우회가 불가능해서, OkHttp 인터셉터로 응답에 `usage` 를 채워 넣습니다.

```java
.httpClientBuilderCustomizer(b -> b.interceptor(usageInjector()))
```

`usageInjector()` 는 JSON 맨 앞에 `"usage":{"prompt_tokens":0,"total_tokens":0}` 을 끼워 넣습니다.
나중에 Cloudflare 가 `usage` 를 정식으로 주면 키가 두 번 나오지만 Jackson 이 뒤의 값을 채택하므로
그대로 두어도 안전하고, 그때 인터셉터 한 줄만 지우면 됩니다.

**배울 점** : "OpenAI 호환"은 100% 호환이 아닙니다. 스펙 차이는 HTTP 계층에서 흡수할 수 있습니다.

---

## 2단계 — 채팅 메모리

**목표** : 대화 맥락을 기억하게 만들고, 그 기록을 우리 DB 스키마에 저장한다.

### 2-1. ChatMemory 붙이기

```java
ChatClient.builder(chatModel)
        .defaultSystem(systemPrompt)
        .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
        .build();
```

`MessageWindowChatMemory` 는 최근 N개(기본 20)만 유지합니다. 호출할 때는 대화를 구분할
`CONVERSATION_ID` 를 넘겨야 하며, 이 프로젝트는 **사용자 ID** 를 대화 ID 로 씁니다.

```java
client.prompt()
      .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, dialog.userId()))
      .user(dialog.content())
      .call().content();
```

### 2-2. ChatMemoryRepository 직접 구현하기

Spring AI 가 제공하는 JDBC 저장소를 쓰면 전용 테이블이 생기지만, 여기서는
`ChatMemoryRepositoryImpl` 로 **기존 JPA 엔티티(`chat_message`)에 저장**합니다.
사용자 FK, 생성일시 감사(`BaseJpaEntity` + `@EnableJpaAuditing`), 순서(`seq`)를
우리 스키마 규칙대로 관리하기 위해서입니다.

`saveAll()` 이 대화 전체를 지우고 다시 넣는 구조라는 점에 주의하세요 — 메모리 창이 곧 진실입니다.

### 2-3. 클린 아키텍처 정리

- `domain` : `ChatDialog` 같은 순수 모델
- `application` : 서비스 인터페이스
- `infra` : Spring AI · JPA 구현체
- `presenstation` : 컨트롤러 · DTO

> **확인 지점** : "내 이름은 OO야" → 다음 메시지에서 이름을 기억한다. `chat_message` 테이블에 행이 쌓인다.

---

## 3단계 — RAG (과거 걱정 검색)

**목표** : 지금까지 털어놓은 걱정을 벡터로 저장하고, "예전에 비슷한 걱정 한 적 있어?"에 답한다.

### 3-1. 임베딩 모델과 pgvector

```properties
spring.ai.vectorstore.pgvector.dimensions=1024
spring.ai.vectorstore.pgvector.initialize-schema=true
```

`bge-m3` 의 출력 차원(1024)과 반드시 일치해야 합니다. 모델을 바꾸면 이 값도 바꾸고
기존 벡터를 다시 만들어야 합니다.

### 3-2. 저장

`ChatMessageServiceImpl.chat()` 에서 사용자 발화를 `VectorStore` 에 넣습니다.
이때 **누구의 걱정인지** 메타데이터로 남깁니다.

```java
Document.builder().text(dialog.content()).metadata(Map.of("userId", dialog.userId())).build()
```

### 3-3. 검색

`ChatRagServiceImpl` 이 `QuestionAnswerAdvisor` 로 검색 + 답변 생성을 한 번에 처리합니다.
사용자별 격리는 필터 표현식으로 합니다.

> **확인 지점** : 걱정을 몇 개 남긴 뒤 "돈 걱정 한 적 있어?" → 과거 발화를 요약해서 답한다.
> 다른 사용자로 로그인하면 그 기록이 보이지 않는다.

### ⚠️ 함정 2 — RAG 전용 ChatClient 가 필요하다

```
java.lang.IllegalArgumentException: conversationId cannot be null
```

걱정인형용 `ChatClient` 에는 메모리 어드바이저가 기본으로 붙어 있어 `CONVERSATION_ID` 를 요구합니다.
그런데 여기서 ID 를 넘겨 예외만 없애면, **검색 질문과 답변까지 대화 기록에 저장**되어
채팅창에 검색 로그가 섞입니다. 그래서 메모리 없는 `ragChatClient` 빈을 따로 두고
`@Qualifier` 로 주입합니다.

> Lombok 의 `@RequiredArgsConstructor` 는 기본적으로 `@Qualifier` 를 생성자 파라미터로 옮기지 않습니다.
> 루트의 `lombok.config` 에 `lombok.copyableAnnotations` 설정이 있는 이유입니다.

### ⚠️ 함정 3 — `.user()` 를 빠뜨리기 쉽다

`.system(...)` 만 있고 `.user(query)` 가 없으면 검색어 없이 호출됩니다. 예외도 나지 않고
모델이 그럴듯한 답을 지어내기 때문에 발견이 늦습니다.

### ⚠️ 함정 4 — 메타데이터 필터의 따옴표

`userId` 를 숫자(`Long`)로 저장했다면 필터도 숫자여야 합니다. 같은 데이터에 대해:

```
userId == '102'  ->  0건    (문자열 비교라 매칭 실패)
userId == 102    ->  1건
```

pgvector 는 메타데이터를 JSONB 로 저장하고 JSONPath 로 비교하므로 타입이 다르면 조용히 0건이 됩니다.

### ⚠️ 함정 5 — similarityThreshold 는 감으로 정하면 안 된다

`bge-m3` 로 실제 측정한 코사인 유사도입니다.

| 질의 유형 | 점수 |
|---|---|
| 저장된 문장과 거의 동일 | 0.82 |
| 의미가 통하는 질문 ("돈 걱정을 한 적 있어?") | 0.61 |
| 무관한 질문 ("고양이 키우고 싶다") | 0.45 |

흔히 예제에서 보이는 `0.7` 을 쓰면 **문장을 그대로 다시 입력했을 때만** 검색되고,
평소에는 항상 "찾을 수 없다"가 나옵니다. 이 프로젝트는 0.61 과 0.45 사이인 **0.55** 를 씁니다.
임계값은 모델·언어·데이터마다 다르므로 **직접 점수를 찍어보고 정하세요.**

### ⚠️ 함정 6 — 검색이 0건인지, 프롬프트 문제인지 구분하기

"찾을 수 없다"만 나올 때는 아래 순서로 좁히면 원인이 한 번에 드러납니다.

1. 테이블에 행이 있는가 (`select count(*) from vector_store`)
2. 메타데이터 필터만으로 걸리는가
3. 임계값 없이(0.0) 검색하면 몇 건이고 점수는 얼마인가
4. 어드바이저가 문서를 컨텍스트에 넣었는가 — `chatClientResponse().context()` 의 `qa_retrieved_documents`
5. 그래도 답이 이상하면 그때가 프롬프트 문제

---

## 더 해볼 것

- 검색 결과에 **원문과 날짜**를 함께 보여주기 (`Document` 메타데이터에 시각 추가)
- 걱정이 쌓이면 임계값을 0.6 근처로 올려 오탐 줄이기
- 사용자 발화뿐 아니라 인형의 답변도 저장할지 결정하기
- 스트리밍 응답(`.stream()`)으로 바꿔 보기
- 세션 기반 로그인을 Spring Security 로 교체하기
