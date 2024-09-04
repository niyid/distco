<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<s:if test="accountId == null">Add</s:if><s:else>Edit</s:else> Customer Enumeration/Validation
		</title>
	</head>
	<body>	
		<s:form id="enumerationRecordForm" action="enumerationRecord!save" namespace="/agent/ajax" theme="xhtml" method="post">
			<s:hidden name="accountId" />
			<s:hidden name="primaryApplicantId" id="primaryApplicantId" />
			<s:hidden name="jointApplicantId" id="jointApplicantId" />					
		
			<s:url var="primaryApplicantFilterUrl" action="listPersonalDetail" namespace="/json" />
			
			<sjm:searchfield id="primaryApplicantSearchField" name="primaryApplicantSearchField" placeholder="Search persons..." label="Name of Customer" />
			<ul id="primaryApplicantListView" data-role="listview" data-inset="true"></ul>					
					
			<s:url var="jointApplicantFilterUrl" action="listPersonalDetail" namespace="/json" />
			
			<sjm:searchfield id="jointApplicantSearchField" name="jointApplicantSearchField" placeholder="Search persons..." label="Name on Bill" />
			<ul id="jointApplicantListView" data-role="listview" data-inset="true"></ul>
			
			<fieldset form="enumerationRecordForm" name="locationInformation" id="locationInformation">
				
				<legend><h1>Location Information</h1></legend>
		
				<sjm:select 
					list="#{'BU-0001':'BU-0001','BU-0002':'BU-0002','BU-0003':'BU-0003','BU-0004':'BU-0004','BU-0005':'BU-0005'}" 
					label="Business unit" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>					


				<sjm:select 
					list="electricPoleLov"
					label="Previous pole" 
					emptyOption="false" 			
					name="previousPoleId" 
					headerKey=""
					headerValue="----------Select Pole-----------"
					list="electricPoleLov"
					listKey="id"
					listValue="id"
				/>
										
				<sjm:select 
					list="electricPoleLov"
					label="Current pole" 
					emptyOption="false" 			
					name="currentPoleId" 
					headerKey=""
					headerValue="----------Select Pole-----------"
					listKey="id"
					listValue="id"
				/>

				<sjm:textfield name="entity.averageDailyHourSupply" label="Average daily hours of supply" />
							
			</fieldset>
			
			<fieldset form="enumerationRecordForm" name="meteringData" id="meteringData">
				
				<legend><h1>Metering Data</h1></legend>
				
				<sjm:textfield name="entity.meterNumber" label="Meter Number" />
				
				<sjm:textfield name="entity.meterReading" label="Meter Reading" />
				
				<sjm:checkbox name="entity.serviceLineHasJoints" label="Does service line have joints near the meter up to 2 meters?" />
				
				<sjm:checkbox name="entity.serviceLineVisible" label="Service line visible up to meter?" />
				
				<sjm:checkbox name="entity.meterAccessible" label="Meter accessible for reading?" />
				
				<sjm:textarea name="entity.inaccessibleReason" label="Reason for non-accessibility" rows="5" cols="100" />
				
				<sjm:checkbox name="entity.customerType" label="MD (check)/Non MD (uncheck)" />
				
				<sjm:select list="#{'LT single phase':'LT single phase','LT three phase':'LT three phase','11 KV supply':'11 KV supply','33 KV supply':'33 KV supply'}" 
					label="Supply Type" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
							
				<sjm:select 
					list="#{'Pre Paid Meter':'Pre Paid Meter','Credit Meter':'Credit Meter','Direct Connection':'Direct Connection'}" 
					label="Metering Type" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
				
				<sjm:select 
					list="#{'Faulty':'Faulty','Working':'Working'}" 
					label="Meter Status (MD Only)" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
				
				<sjm:checkbox name="entity.meterProperlySealed" label="Meter properly sealed (terminal cover)?" />
				
				<sjm:textarea name="entity.remarks" label="Remarks" rows="5" cols="100" />
				
				<sjm:textfield name="entity.techEnumName" label="Name of Technical Enumerator" />
														
			</fieldset>			
			
			<s:hidden id="lat" name="lat" />
			<s:hidden id="lon" name="lon" />
			<s:hidden id="locn" name="locn" />
			<!--[if lt IE 9]>
			<script type="text/javascript" src="<c:url value='/script/flashcanvas.js'/>"></script>
			<![endif]-->
			<script src="<c:url value='/script/jSignature.min.js'/>"></script>
		</s:form>
			<div id="signatureDataEnumParent">
				<h1>Data Enumerator Signature</h1>
				<div id="signatureDataEnum"></div>
			</div>
			<div id="signatureTechEnumParent">
				<h1>Technical Enumerator Signature</h1>
				<div id="signatureTechEnum"></div>
			</div>
			<script>
			    $(document).ready(function() {
			        $("#signatureDataEnum").jSignature({width:600,height:200});
			        $("#signatureTechEnum").jSignature({width:600,height:200});
			    });
			</script>					
		<sjm:a button="true" buttonIcon="gear" formIds="enumerationRecordForm" dataTheme="a">Save</sjm:a>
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
		<s:include value="geolocator.jsp" />							
	</body>
</html>