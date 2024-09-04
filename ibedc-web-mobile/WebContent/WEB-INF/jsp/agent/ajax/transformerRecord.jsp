<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<h2>Capture Transformer</h2>
		</title>
	</head>
	<body>
		<div id="transformerDiv" style="width:600px;">
			<s:form id="transformerRecordForm" action="transformerRecord!save" namespace="/agent/ajax" theme="xhtml" method="post">
				<s:hidden id="lat" name="lat" />
				<s:hidden id="lon" name="lon" />
				<s:hidden id="locn" name="locn" />
							
				<sjm:textfield name="transformerId" label="Transformer Number" required="true" />
			</s:form>
			<sjm:a button="true" buttonIcon="gear" formIds="transformerRecordForm" dataTheme="a">Save</sjm:a>
			<s:include value="/common/msg.jsp" />
		</div>
		<s:include value="geolocator.jsp" />	
	</body>
</html>