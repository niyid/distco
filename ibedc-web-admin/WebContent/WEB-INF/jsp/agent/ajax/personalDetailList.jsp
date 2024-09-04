<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>Personal Details</title>
	</head>
	<body>
		<s:form id="personalDetailFilterForm" action="personalDetailSearch" namespace="/agent/ajax" theme="xhtml" method="post">
			<sjm:searchfield name="param" label="Search Parameters" />
		</s:form>
				
		<sjm:a id="personalDetailSearchButton" button="true" buttonIcon="gear" formIds="personalDetailFilterForm">Search</sjm:a>
		
		<s:url var="manageAddressUrl" action="addressList" namespace="/agent/ajax" />	
		<sjm:a href="%{manageAddressUrl}" id="manageAddressButton" button="true" buttonIcon="gear" dataTheme="a">Manage Addresses</sjm:a>
				
		<s:url var="newPersonalDetailUrl" action="personalDetailRecord" namespace="/agent/ajax" />	
		<sjm:a href="%{newPersonalDetailUrl}" id="newPersonalDetailButton" button="true" buttonIcon="gear">New Personal Detail</sjm:a>
	
		<s:url var="personalDetailSelUrl" action="personalDetailDetails" namespace="/agent/ajax" />
		<sjm:list
		    id="personalDetailListView"
		    inset="true"
		    list="personalDetails"
		    listKey="top.id"
		    listValue="top.firstName + ' ' + top.middleName + (top.middleName != null && !top.middleName.isEmpty() ? ' ' : '') + top.lastName + ' (' + top.mobilePhone + ')'"
		    listHref="%{personalDetailSelUrl}"
		    listParam="personalDetailId"
		/>	
	</body>
</html>
