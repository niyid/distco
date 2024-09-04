<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<h2>Capture Pole</h2>
		</title>
	</head>
	<body>
		<div id="poleDiv" style="width:600px;">
			<s:form id="poleRecordForm" action="poleRecord!save" namespace="/agent/ajax" theme="xhtml" method="post">
				<s:hidden id="lat" name="lat" />
				<s:hidden id="lon" name="lon" />
				<s:hidden id="locn" name="locn" />

				<sjm:checkbox name="feeder" label="Feeder Pole" />							
				<sjm:textfield name="poleId" label="Pole Number" required="true" />
			</s:form>
			<sjm:a button="true" buttonIcon="gear" formIds="poleRecordForm" dataTheme="a">Save</sjm:a>
			<s:include value="/common/msg.jsp" />
		</div>
		<s:include value="geolocator.jsp" />	
	</body>
</html>