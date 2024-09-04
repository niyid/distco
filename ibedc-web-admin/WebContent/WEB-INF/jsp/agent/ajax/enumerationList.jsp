<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>Customer Enumeration Records</title>
	</head>
	<body>
		<s:form id="enumerationFilterForm" action="enumerationSearch" namespace="/agent/ajax" theme="xhtml" method="post">
			<sjm:searchfield name="param" label="Search Parameters" />
		</s:form>
				
		<sjm:a id="enumerationSearchButton" button="true" buttonIcon="gear" formIds="enumerationFilterForm" dataTheme="e">Search</sjm:a>
		
		<s:form id="streetSelectionForm" action="streetSelection!search" namespace="/agent/ajax" theme="xhtml" method="post">
			<s:hidden id="lat" name="lat" />
			<s:hidden id="lon" name="lon" />
			<s:hidden id="locn" name="locn" />
		</s:form>
				
		<sjm:a id="streetSelectionButton" button="true" buttonIcon="gear" formIds="streetSelectionForm" dataTheme="e">Select Street</sjm:a>
		
		<s:url var="managePersonUrl" action="personList" namespace="/agent/ajax" />	
		<sjm:a href="%{managePersonUrl}" id="managePersonButton" button="true" buttonIcon="gear" dataTheme="e">Manage Personal Records</sjm:a>
		
		<s:url var="manageAddressUrl" action="addressList" namespace="/agent/ajax" />	
		<sjm:a href="%{manageAddressUrl}" id="manageAddressButton" button="true" buttonIcon="gear" dataTheme="e">Manage Addresses</sjm:a>
		
		<s:url var="newEnumerationUrl" action="enumerationRecord" namespace="/agent/ajax" />	
		<sjm:a href="%{newEnumerationUrl}" id="newEnumerationButton" button="true" buttonIcon="gear" dataTheme="e">New Customer Enumeration</sjm:a>
	
		<s:url var="enumerationSelUrl" action="enumerationRecord!select" namespace="/agent/ajax" />
		<sjm:list
		    id="enumerationListView"
		    inset="true"
		    list="accounts"
		    listKey="top.id"
		    listValue="top.primaryApplicant.firstName + ' ' + top.primaryApplicant.middleName + (top.primaryApplicant.middleName != null && !top.primaryApplicant.middleName.isEmpty() ? ' ' : '') + top.primaryApplicant.lastName + ' (' + top.primaryApplicant.mobilePhone + ')'"
		    listHref="%{enumerationSelUrl}"
		    listParam="accountId"
		/>	
				
		<s:include value="geolocator.jsp" />		
	</body>
</html>
