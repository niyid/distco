<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>Home</title>
</head>
<body>
<security:authorize access="hasAnyRole('ROLE_AGENT','ROLE_SUPERVISOR','ROLE_ADMIN')">
	<div>
		<s:url var="addressCbtUrl" action="nextq" namespace="/agent/ajax">
			<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@ADDRESS" />
		</s:url>
		<s:url var="polygonCbtUrl" action="nextq" namespace="/agent/ajax">
			<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@POLYGON" />
		</s:url>
		<s:url var="customerCbtUrl" action="nextq" namespace="/agent/ajax">
			<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@CUSTOMER" />
		</s:url>
		<sjm:a id="addressCbtButton" href="%{addressCbtUrl}" button="true" buttonIcon="gear" dataTheme="a">Address CBT</sjm:a>
		<sjm:a id="polygonCbtButton" href="%{polygonCbtUrl}" button="true" buttonIcon="gear" dataTheme="a">Polygon CBT</sjm:a>
		<sjm:a id="customerEnumerationButton" href="%{customerCbtUrl}" button="true" buttonIcon="gear" dataTheme="a">Customer Enumeration</sjm:a>
	</div>
</security:authorize>
<security:authorize access="hasAnyRole('ROLE_ANONYMOUS')">
	<h1>Welcome</h1>
	<p>This is the IBEDC CBT software. If you DO have authorization; please proceed to login. If you DO NOT, please refrain from visiting this page.</p>
	<p>Thank you</p>
	
	<h1>Help Desk</h1>
	<h2>Contact Phone Numbers</h2>
	<h2>Contact Email Addresses</h2>
</security:authorize>
</body>
</html>