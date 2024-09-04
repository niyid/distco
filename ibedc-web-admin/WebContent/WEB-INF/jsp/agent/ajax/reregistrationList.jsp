<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>Customer Re-registration Records</title>
	</head>
	<body>
		<s:form id="enumerationFilterForm" action="enumerationSearch" namespace="/agent/ajax" theme="xhtml" method="post">
			<sjm:searchfield name="param" label="Search Parameters" />
		</s:form>
				
		<sjm:a id="enumerationSearchButton" button="true" buttonIcon="gear" formIds="enumerationFilterForm" dataTheme="e">Search</sjm:a>

		<s:url var="manageRelativeUrl" action="relativeList" namespace="/agent/ajax" />	
		<sjm:a href="%{manageRelativeUrl}" id="manageRelativeButton" button="true" buttonIcon="gear" dataTheme="e">Manage Personal Records</sjm:a>
		
		<s:url var="manageAddressUrl" action="addressList" namespace="/agent/ajax" />	
		<sjm:a href="%{manageAddressUrl}" id="manageAddressButton" button="true" buttonIcon="gear" dataTheme="e">Manage Addresses</sjm:a>
				
		<s:url var="newReregistrationUrl" action="reregistrationRecord" namespace="/agent/ajax" />	
		<sjm:a href="%{newReregistrationUrl}" id="newReregistrationButton" button="true" buttonIcon="gear" dataTheme="e">New Customer Re-registration</sjm:a>
	
		<s:url var="reregistrationSelUrl" action="reregistrationRecord!select" namespace="/agent/ajax" />
		<sjm:list
		    id="reregistrationListView"
		    inset="true"
		    list="accounts"
		    listKey="top.id"
		    listValue="top.primaryApplicant.firstName + ' ' + top.primaryApplicant.middleName + (top.primaryApplicant.middleName != null && !top.primaryApplicant.middleName.isEmpty() ? ' ' : '') + top.primaryApplicant.lastName + ' (' + top.primaryApplicant.mobilePhone + ')'"
		    listHref="%{enumerationSelUrl}"
		    listParam="accountId"
		/>	
	</body>
</html>
