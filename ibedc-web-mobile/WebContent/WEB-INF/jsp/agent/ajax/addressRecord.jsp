<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<s:if test="addressId == null">Add</s:if><s:else>Edit</s:else> Address : [<h2><s:property value="#session.sel_street_name" /></h2>]
		</title>
	</head>
	<body>
		
		<s:form id="addressRecordForm" action="addressRecord!save" namespace="/agent/ajax" theme="xhtml" method="post">
			<s:hidden name="addressId" />
	
			<sjm:textfield name="entity.addressNumber" label="Number" required="true" />
	
			<sjm:textfield name="entity.addressDuplicator" label="Duplicator" required="true" />
	
			<sjm:textfield name="entity.addressStairs" label="Stairs" required="true" />
	
			<sjm:textfield name="entity.addressFloor" label="Floor" required="true" />
	
			<sjm:textfield name="entity.addressWing" label="Wing" required="true" />
	
		</s:form>
		<sjm:a button="true" buttonIcon="gear" formIds="addressRecordForm" dataTheme="a">Save</sjm:a>
		<s:include value="/common/msg.jsp" />
	</body>
</html>