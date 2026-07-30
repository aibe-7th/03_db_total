<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${empty user}">
        <section>
            <c:url value="/user" var="userUrl"/>
            <form style="display: flex; flex-direction: column; align-items: center; gap: 12px;"
                  action="${userUrl}"
                  method="post">
                <label>
                    이름 : <input name="userName" placeholder="이름을 입력해주세요">
                </label>
                <button>사용하기</button>
            </form>
        </section>
    </c:when>
    <c:otherwise>
        <section>
            <p>${user.name}님 환영합니다!</p>
        </section>
    </c:otherwise>
</c:choose>
