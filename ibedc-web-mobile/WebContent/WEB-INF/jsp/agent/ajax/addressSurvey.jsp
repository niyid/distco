<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<h2><s:property value="#session.survey_street_name" /> - Number <s:property value="#session.house_number" /></h2>
		</title>
	</head>
	<body>
		<span style="text-align: center;"><s:if test="statistics != null"><h2>Average Completion: <s:property value="getText('{0,number,####.0000}',{statistics.averageCompletion})" /> minutes</h2></s:if></span>
		<div id="addressDiv">
			<s:form id="addressSurveyForm" action="addressSurvey!save" namespace="/agent/ajax" theme="xhtml" method="post" enctype="multipart/form-data" data-ajax="false">
				<s:hidden id="itemId" name="itemId" />
				<s:hidden name="addressId" />
				<s:hidden id="lat" name="lat" />
				<s:hidden id="lon" name="lon" />
				<s:hidden id="locn" name="locn" />
				
				<sjm:checkbox name="asymmetric" label="Asymmetric" />
			
				<sjm:textfield name="duplicators" label="Duplicators" required="true" />
				
				<sjm:textfield name="stairs" label="Stairs" required="true" />
		
				<sjm:textfield name="floors" label="Floors" required="true" />
		
				<sjm:textfield name="wings" label="Wings" required="true" />
				
				<s:file name="upload" label="Elevation View" required="true" />
				
				<s:file name="upload" label="Axonometric View" required="true" />
				
			</s:form>
			<s:form id="addressSkipForm" action="addressSurvey!skip" namespace="/agent/ajax" theme="xhtml" method="post">
			</s:form>
			<sjm:a button="true" buttonIcon="gear" formIds="addressSurveyForm" dataTheme="a">Save</sjm:a>
			<sjm:a button="true" buttonIcon="gear" formIds="addressSkipForm" dataTheme="a">Skip</sjm:a>
			<s:include value="/common/msg.jsp" />
		</div>
		<s:include value="geolocator.jsp" />
	</body>
</html>