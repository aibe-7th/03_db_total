<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>나는 걱정인형이야 내게 걱정을 맡겨!</title>
</head>
<body>
<section style="display: flex; flex-direction: column; align-items: center; gap: 12px;">
    <h1>걱정인형과 대화하기</h1>
    <jsp:include page="../components/userForm.jsp"/>
    <jsp:include page="../components/chatForm.jsp"/>
</section>
</body>
</html>
