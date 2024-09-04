<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>Employers</title>
	</head>
	<body>
		<s:form id="employerFilterForm" action="employerSearch" namespace="/agent/ajax" theme="xhtml" method="post">
			<sjm:searchfield name="param" label="Search Parameters" />
		</s:form>
				
		<sjm:a id="employerSearchButton" button="true" buttonIcon="gear" formIds="employerFilterForm">Search</sjm:a>
		
		<s:url var="newEmployerUrl" action="employerRecord" namespace="/agent/ajax" />	
		<sjm:a href="%{newEmployerUrl}" id="newEmployerButton" button="true" buttonIcon="gear">New Employer</sjm:a>
	
		<s:url var="employerSelUrl" action="employerRecord!select" namespace="/agent/ajax" />
		<sjm:list
		    id="employerListView"
		    inset="true"
		    list="employers"
		    listKey="top.id"
		    listValue="top.employerName + ' (' + top.address.city + ' ' + top.address.addressLine1 + ')'"
		    listHref="%{employerSelUrl}"
		    listParam="employerId"
		/>	
	</body>
</html>
