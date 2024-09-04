<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<s:if test="accountId == null">Add</s:if><s:else>Edit</s:else> Customer Re-registration
		</title>
	</head>
	<body>	
		<table>
			<tr>
				<s:if test="photoId != null">
					<td><h2>Photo</h2></td>
				</s:if>
			</tr>
			<tr>
				<s:if test="photoId != null">
					<td>
						<img style='border: solid 1px #4f81bd;' src='<s:url action="imageDisplay" namespace="/download"><s:param name="fileId" value="%{photoId}" /></s:url>' />
					</td>
				</s:if>
			</tr>
		</table>		
		<s:form id="reregistrationRecordForm" action="reregistrationRecord!save" namespace="/agent/ajax" theme="xhtml" method="post">
			<s:hidden name="accountId" />
			<s:hidden name="primaryApplicantId" id="primaryApplicantId" />
			<s:hidden name="jointApplicantId" id="jointApplicantId" />
			<s:hidden name="thirdApplicantId" id="thirdApplicantId" />				
			<s:hidden id="addressId" name="addressId" />
		
			<s:url var="primaryApplicantFilterUrl" action="listPersonalDetail" namespace="/json" />
			
			<s:url var="jointApplicantFilterUrl" action="listPersonalDetail" namespace="/json" />
			
			<s:url var="thirdApplicantFilterUrl" action="listPersonalDetail" namespace="/json" />
			
			<s:url var="addressFilterUrl" action="listAddress" namespace="/json" />
			
			<fieldset form="reregistrationRecordForm" name="briefIntroduction" id="briefIntroduction">
				
				<legend><h1>Your Brief Introduction</h1></legend>
				
				<sjm:textfield name="entity.meterNumber" label="Customer Account Number" />
				
				<sjm:searchfield id="jointApplicantSearchField" name="jointApplicantSearchField" placeholder="Search persons..." label="Name on Bill" />
				<ul id="jointApplicantListView" data-role="listview" data-inset="true"></ul>
				
				<sjm:searchfield id="primaryApplicantSearchField" name="primaryApplicantSearchField" placeholder="Search persons..." label="Name of Occupier" />
				<ul id="primaryApplicantListView" data-role="listview" data-inset="true"></ul>					
				
				<sjm:searchfield id="thirdApplicantSearchField" name="thirdApplicantSearchField" placeholder="Search persons..." label="Owner of Premise" />
				<ul id="thirdApplicantListView" data-role="listview" data-inset="true"></ul>					
				
				<sjm:searchfield id="addressSearchField" name="addressSearchField" placeholder="Search addresses..." label="Billing Address" />
				<ul id="addressListView" data-role="listview" data-inset="true"></ul>
										
				<sjm:textfield name="entity.averageDailyHourSupply" label="Average daily hours of supply" />
				
				<sjm:select 
					list="#{'06:00am - 10:00am':'6:00am - 10:00am','10:00am - 05:00pm':'10:00am - 05:00pm','05:00pm - 10:00pm':'05:00pm - 10:00pm','10:00pm - 06:00am':'10:00pm - 06:00am'}" 
					label="Most required time slots" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
				
				<sjm:checkboxlist name="entity.supplyUsage" list="#{'Residential':'Residential','Shop':'Shop','Eatery':'Eatery','Bank':'Bank','Hotel':'Hotel','School':'School','Office':'Office','Religious Establishment':'Religious Establishment'}" 
					label="Electricity supply use">
				</sjm:checkboxlist>

				<sjm:textfield name="entity.electUseOther" label="Other uses" />
				
				<sjm:textfield name="entity.applianceCountBulbs" label="Number of Bulbs" />
				
				<sjm:textfield name="entity.applianceCountMixers" label="Number of Mixers/Grinders" />
				
				<sjm:textfield name="entity.applianceCountWaterHeaters" label="Number of Water Heaters" />
				
				<sjm:textfield name="entity.applianceCountFans" label="Number of Fans" />
				
				<sjm:textfield name="entity.applianceCountElectricCookers" label="Number of Electric Cookers" />
				
				<sjm:textfield name="entity.applianceCountAirConditioners" label="Number of Air Conditioners" />
				
				<sjm:textfield name="entity.applianceCountRefrigerators" label="Number of Refrigerators" />
				
				<sjm:textfield name="entity.applianceCountTelevisions" label="Number of Televisions" />
				
				<sjm:textfield name="entity.applianceCountPressingIrons" label="Number of Pressing Irons" />
				
				<sjm:textfield name="entity.applianceCountMicrowaveOvens" label="Number of Microwave Ovens" />
				
				<sjm:textfield name="entity.applianceCountOthers" label="Other Appliances" />
									
			</fieldset>
			
			<fieldset form="reregistrationRecordForm" name="serviceExpectations" id="serviceExpectations">
				
				<legend><h1>Your Service expectations</h1></legend>
						
				<sjm:checkboxlist name="entity.billRecvOptions" list="#{'Delivery to House':'Delivery to House','Delivery by Mail':'Delivery by Mail','Delivery by SMS':'Delivery by SMS','Through Website':'Through Website'}" 
					label="Options for receiving bills">
				</sjm:checkboxlist>		
						
				<sjm:checkboxlist name="entity.billPayOptions" list="#{'Cash at IBEDC office':'Cash at IBEDC office','Cash deposit at nearest bank':'Cash deposit at nearest bank','Cheque':'Cheque','Point of Sales Terminal (POS)':'Point of Sales Terminal (POS)','Debit card/ATM':'Debit card/ATM','Online Payment':'Online Payment'}" 
					label="Mode of bill payment">
				</sjm:checkboxlist>	
				
				<sjm:select 
					list="#{'GTBank':'GTBank','FCMB':'FCMB','Access Bank':'Access Bank','UBA':'UBA','Fidelity Bank':'Fidelity Bank','EcoBank':'EcoBank'}" 
					label="Nearest bank branch" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>				
			</fieldset>
			
			<sjm:textarea name="entity.existingIssues" label="Existing issues/complaints" rows="5" cols="100" />
			
			<sjm:textarea name="entity.suggestions" label="Service improvement suggestions" rows="5" cols="100" />
			
			<s:file name="entity.photo" label="Passport Photo" accept="image/*" required="false" />
			
	
		</s:form>
		<!--[if lt IE 9]>
		<script type="text/javascript" src="<c:url value='/script/flashcanvas.js'/>"></script>
		<![endif]-->
		<script src="<c:url value='/script/jSignature.min.js'/>"></script>
		<div id="signatureCustomerParent">
			<h1>Customer Signature</h1>
			<div id="signatureCustomer"></div>
		</div>
		<script>
		    $(document).ready(function() {
		        $("#signatureCustomer").jSignature({width:600,height:200});
		    });
		</script>			
		<sjm:a button="true" buttonIcon="gear" formIds="enumerationRecordForm" dataTheme="e">Save</sjm:a>
		<s:include value="/common/msg.jsp" />
	
		<script type="text/javascript">		
			$(document).on('pageinit', function(){
				
				$("#primaryApplicantSearchField").on("input", function() {
					$("#primaryApplicantSearchField").autocomplete("update", {
						source: '<s:property value="%{#primaryApplicantFilterUrl}" />?param=' + $('#primaryApplicantSearchField').val()
					});
				});

				
				$("#primaryApplicantSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#primaryApplicantListView'), // the listview to receive results
					source: '<s:property value="%{#primaryApplicantFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#primaryApplicantId').val( $a.data('autocomplete').value );
									$('#primaryApplicantSearchField').val( $a.data('autocomplete').label );
									$("#primaryApplicantSearchField").autocomplete('clear');
								}, // optional callback function fires upon result selection
					minLength: 3, // minimum length of search string
					transition: 'fade',// page transition, default is fade
					matchFromStart: false, // search from start, or anywhere in the string
					loadingHtml : '<li data-icon="none"><a href="#">Searching...</a></li>', // HTML to display when searching remotely
					interval: 0, // The minimum delay between server calls when using a remote "source"
					builder : null, // optional callback to build HTML for autocomplete
					klass: 'tinted', // optional class name for listview's <li> tag
					forceFirstChoiceOnEnterKey : true,
				});
			});		
		</script>	
		<script type="text/javascript">		
			$(document).on('pageinit', function(){
				
				$("#jointApplicantSearchField").on("input", function() {
					$("#jointApplicantSearchField").autocomplete("update", {
						source: '<s:property value="%{#jointApplicantFilterUrl}" />?param=' + $('#jointApplicantSearchField').val()
					});
				});

				
				$("#jointApplicantSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#jointApplicantListView'), // the listview to receive results
					source: '<s:property value="%{#jointApplicantFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#jointApplicantId').val( $a.data('autocomplete').value );
									$('#jointApplicantSearchField').val( $a.data('autocomplete').label );
									$("#jointApplicantSearchField").autocomplete('clear');
								}, // optional callback function fires upon result selection
					minLength: 3, // minimum length of search string
					transition: 'fade',// page transition, default is fade
					matchFromStart: false, // search from start, or anywhere in the string
					loadingHtml : '<li data-icon="none"><a href="#">Searching...</a></li>', // HTML to display when searching remotely
					interval: 0, // The minimum delay between server calls when using a remote "source"
					builder : null, // optional callback to build HTML for autocomplete
					klass: 'tinted', // optional class name for listview's <li> tag
					forceFirstChoiceOnEnterKey : true,
				});
			});		
		</script>
		<script type="text/javascript">		
			$(document).on('pageinit', function(){
				
				$("#thirdApplicantSearchField").on("input", function() {
					$("#thirdApplicantSearchField").autocomplete("update", {
						source: '<s:property value="%{#thirdApplicantFilterUrl}" />?param=' + $('#thirdApplicantSearchField').val()
					});
				});

				
				$("#thirdApplicantSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#thirdApplicantListView'), // the listview to receive results
					source: '<s:property value="%{#thirdApplicantFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#thirdApplicantId').val( $a.data('autocomplete').value );
									$('#thirdApplicantSearchField').val( $a.data('autocomplete').label );
									$("#thirdApplicantSearchField").autocomplete('clear');
								}, // optional callback function fires upon result selection
					minLength: 3, // minimum length of search string
					transition: 'fade',// page transition, default is fade
					matchFromStart: false, // search from start, or anywhere in the string
					loadingHtml : '<li data-icon="none"><a href="#">Searching...</a></li>', // HTML to display when searching remotely
					interval: 0, // The minimum delay between server calls when using a remote "source"
					builder : null, // optional callback to build HTML for autocomplete
					klass: 'tinted', // optional class name for listview's <li> tag
					forceFirstChoiceOnEnterKey : true,
				});
			});		
		</script>
		<script type="text/javascript">		
			$(document).on('pageinit', function(){
				
				$("#addressSearchField").on("input", function() {
					$("#addressSearchField").autocomplete("update", {
						source: '<s:property value="%{#addressFilterUrl}" />?param=' + $('#addressSearchField').val()
					});
				});

				
				$("#addressSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#addressListView'), // the listview to receive results
					source: '<s:property value="%{#addressFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#addressId').val( $a.data('autocomplete').value );
									$('#addressSearchField').val( $a.data('autocomplete').label );
									$("#addressSearchField").autocomplete('clear');
								}, // optional callback function fires upon result selection
					minLength: 3, // minimum length of search string
					transition: 'fade',// page transition, default is fade
					matchFromStart: false, // search from start, or anywhere in the string
					loadingHtml : '<li data-icon="none"><a href="#">Searching...</a></li>', // HTML to display when searching remotely
					interval: 0, // The minimum delay between server calls when using a remote "source"
					builder : null, // optional callback to build HTML for autocomplete
					klass: 'tinted', // optional class name for listview's <li> tag
					forceFirstChoiceOnEnterKey : true,
				});
			});		
		</script>														
	</body>
</html>