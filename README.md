# worrydoll (걱정인형)

걱정을 털어놓으면 들어주고, 나중에 **"예전에도 비슷한 걱정을 했었는지"** 를 찾아주는 웹 애플리케이션입니다.
Spring AI 를 **기본 세팅 → 채팅 메모리 → RAG** 세 단계로 익히기 위한 실습 프로젝트입니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 프레임워크 | Spring Boot 4.1.0, Spring AI 2.0.0, Java 17 (WAR) |
| 채팅 모델 | Groq `openai/gpt-oss-120b` |
| 임베딩 모델 | Cloudflare Workers AI `@cf/baai/bge-m3` (1024차원) |
| 저장소 | Neon(PostgreSQL) + pgvector, Spring Data JPA |
| 화면 | JSP + JSTL |

세 제공자 모두 OpenAI 호환 API 라서 `spring-ai-starter-model-openai` 하나로 채팅과 임베딩을 모두 처리합니다.
모델 자동 구성은 끄고(`spring.ai.model.*=none`) `AiConfig` 에서 빈을 직접 만듭니다.

## 기능

- 회원 등록 / 세션 로그인
- 걱정인형과의 대화 — 최근 대화 맥락을 기억 (`MessageWindowChatMemory`)
- 대화 기록을 프로젝트 JPA 스키마(`chat_message`)에 저장 (`ChatMemoryRepository` 직접 구현)
- 과거 걱정 검색 — pgvector 유사도 검색 + `QuestionAnswerAdvisor`, 사용자별 격리

## 실행

```bash
cp .env.dev.sample .env.dev   # Groq / Cloudflare / Neon 값 입력
./mvnw spring-boot:run        # http://localhost:8080
```

`.env.dev` 는 `.gitignore` 대상입니다. 키 발급처는 `.env.dev.sample` 의 주석을 참고하세요.

## 구조

```
domain        순수 모델 (ChatDialog, ChatUser)
application   서비스 인터페이스
infra         Spring AI · JPA 구현체 (AiConfig, ChatMemoryRepositoryImpl, ...)
presenstation 컨트롤러 · DTO
```

## 실습 가이드

단계별 구현 순서, 확인 지점, 실제로 부딪혔던 함정(Cloudflare 응답의 `usage` 누락,
메타데이터 필터 타입, `similarityThreshold` 측정값 등)은 **[EXERCISE.md](EXERCISE.md)** 에 정리했습니다.
