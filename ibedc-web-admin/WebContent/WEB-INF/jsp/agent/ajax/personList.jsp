<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>Personal Records</title>
	</head>
	<body>
		<s:form id="personFilterForm" action="personSearch" namespace="/agent/ajax" theme="xhtml" method="post">
			<sjm:searchfield name="param" label="Search Parameters" />
		</s:form>
				
		<sjm:a id="personSearchButton" button="true" buttonIcon="gear" formIds="personFilterForm">Search</sjm:a>
		
		<s:url var="manageAddressUrl" action="addressList" namespace="/agent/ajax" />	
		<sjm:a href="%{manageAddressUrl}" id="manageAddressButton" button="true" buttonIcon="gear" dataTheme="a">Manage Addresses</sjm:a>
		
		<s:url var="newPersonUrl" action="personRecord" namespace="/agent/ajax" />	
		<sjm:a href="%{newPersonUrl}" id="newPersonButton" button="true" buttonIcon="gear">New Personal Record</sjm:a>
	
		<s:url var="personSelUrl" action="personRecord!select" namespace="/agent/ajax" />
		<sjm:list
		    id="personListView"
		    inset="true"
		    list="persons"
		    listKey="top.id"
		    listValue="top.personName + ' (' + top.address.city + ' ' + top.address.addressLine1 + ')'"
		    listHref="%{personSelUrl}"
		    listParam="personId"
		/>	
	</body>
</html>
