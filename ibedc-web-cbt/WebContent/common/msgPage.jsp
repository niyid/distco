<%@ include file="/common/taglibs.jsp"%>
<html>
	<head>
		<title>Errors & Messages</title>
	</head>
	<body>
		<s:include value="msg.jsp" />
		<s:url var="homeUrl" action="index" namespace="/" />
		<sjm:a button="true" id="dialogCloseButton" buttonIcon="back" dataTheme="a" href="%{homeUrl}">OK</sjm:a>
	</body>
</html>
