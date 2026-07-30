<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${not empty user}">
        <section>
            <c:url value="/chat" var="chatUrl"/>
            <form style="display: flex; flex-direction: column; align-items: center; gap: 12px;"
                  action="${chatUrl}"
                  method="post">
                <label>
                    <input name="chatMessage" placeholder="대화를 입력해주세요">
                </label>
                <button>보내기</button>
            </form>
        </section>
        <section>
            <details open style="text-align: center">
                <summary>채팅 보기</summary>
                <section>
                    <c:forEach items="${messages}" var="message">
                        <p>${message}</p>
                    </c:forEach>
                </section>

            </details>

        </section>
    </c:when>
    <c:otherwise>
        <section>
            <p>로그인 후에 걱정인형과 채팅 할 수 있습니다!</p>
        </section>
    </c:otherwise>
</c:choose>
