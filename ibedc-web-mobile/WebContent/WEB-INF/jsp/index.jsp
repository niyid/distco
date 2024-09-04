<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>Home</title>
</head>
<body>
<security:authorize access="hasAnyRole('ROLE_AGENT','ROLE_SUPERVISOR','ROLE_ADMIN')">
	<s:hidden id="jsonScheduleCustomerItems" name="jsonScheduleCustomerItems" />
	<s:hidden id="jsonScheduleAddressItems" name="jsonScheduleAddressItems" />
	<s:hidden id="jsonSchedulePolygonItems" name="jsonSchedulePolygonItems" />
	<s:if test="#session.districtId != null">
		<div>
			<s:url var="addressSurveyUrl" action="addressSurvey" namespace="/agent/ajax" />
			<s:url var="polygonSurveyUrl" action="polygonSurvey" namespace="/agent/ajax" />
			<s:url var="customerSurveyUrl" action="customerSurvey" namespace="/agent/ajax" />
			<sjm:a id="addressSurveyButton" href="%{addressSurveyUrl}" button="true" buttonIcon="gear" dataTheme="a" data-ajax="false">Address Survey (<s:property value="addressItemsSize" />)</sjm:a>
			<sjm:a id="polygonSurveyButton" href="%{polygonSurveyUrl}" button="true" buttonIcon="gear" dataTheme="a" data-ajax="false">Polygon Survey (<s:property value="polygonItemsSize" />)</sjm:a>
			<sjm:a id="customerEnumerationButton" href="%{customerSurveyUrl}" button="true" buttonIcon="gear" dataTheme="a" data-ajax="false">Customer Enumeration (<s:property value="customerItemsSize" />)</sjm:a>
		</div>
	</s:if>
<script type="text/javascript">
	$(document).on("pagecreate",function(event){
		var jsonScheduleCustomerItems = $('#jsonScheduleCustomerItems').serializeArray();
		var jsonScheduleAddressItems = $('#jsonScheduleAddressItems').serializeArray();
		var jsonSchedulePolygonItems = $('#jsonSchedulePolygonItems').serializeArray();
		
		jsonScheduleCustomerItems.forEach(function (item, i) {
			simpleStorage.set('customerSurveyForm_' + item, "");
		});
		
		jsonScheduleAddressItems.forEach(function (item, i) {
			simpleStorage.set('addressSurveyForm_' + item, "");
		});
		
		jsonSchedulePolygonItems.forEach(function (item, i) {
			simpleStorage.set('polygonSurveyForm_' + item, "");
		});
	});
</script>
</security:authorize>
<security:authorize access="hasAnyRole('ROLE_ANONYMOUS')">
	<h1>Welcome</h1>
	<p>This is the IBEDC Enumeration software. If you DO have authorization; please proceed to login. If you DO NOT, please refrain from visiting this page.</p>
	<p>Thank you</p>
	
	<h1>Help Desk</h1>
	<h2>Contact Phone Numbers</h2>
	<h2>Contact Email Addresses</h2>
</security:authorize>
</body>
</html>