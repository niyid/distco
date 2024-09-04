<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<s:if test="personalDetailId == null">Add</s:if><s:else>Edit</s:else> Personal Detail
		</title>
	</head>
	<body>
		<table>
			<tr>
				<s:if test="photoId != null">
					<td><h2>Photo</h2></td>
				</s:if>
				<s:if test="signatureId != null">
					<td><h2>Signature</h2></td>
				</s:if>
			</tr>
			<tr>
				<s:if test="photoId != null">
					<td>
						<img style='border: solid 1px #4f81bd;' src='<s:url action="imageDisplay" namespace="/download"><s:param name="fileId" value="%{photoId}" /></s:url>' />
					</td>
				</s:if>
				<s:if test="signatureId != null">
					<td>
						<img style='border: solid 1px #4f81bd;' src='<s:url action="imageDisplay" namespace="/download"><s:param name="fileId" value="%{signatureId}" /></s:url>' />
					</td>
				</s:if>
			</tr>
		</table>	

		<s:url var="addressFilterUrl" action="listAddress" namespace="/json" />
		<s:url var="employerFilterUrl" action="listEmployer" namespace="/json" />
		<s:url var="relativeFilterUrl" action="listRelative" namespace="/json" />
		<s:url var="occupationFilterUrl" action="listOccupation" namespace="/json" />
		<s:url var="nationalityFilterUrl" action="listNationality" namespace="/json" />
	
		<s:form id="personalDetailRecordForm" action="personalDetailRecord!save" namespace="/agent/ajax" theme="xhtml" method="post" enctype="multipart/form-data" data-ajax="false">
			<s:if test="personalDetailId != null">
				<s:hidden name="photoId" />
				<s:hidden name="signatureId" />
			</s:if>
			<s:hidden name="personalDetailId" />
			<s:hidden name="addressId" id="addressId" />
						
			<sjm:select 
				name="titleId" 
				headerKey=""
				headerValue="----------Select-----------"
				list="titleLov"
				listKey="id"
				listValue="description"
				emptyOption="false"
				label="Title" 
				required="true" 
			/>	
			
			<sjm:textfield name="entity.firstName" label="First Name" required="true" />
			<sjm:textfield name="entity.middleName" label="Middle Name" required="false" />
			<sjm:textfield name="entity.lastName" label="Last Name" required="true" />
			<sjm:textfield name="entity.preferredName" label="Preferred Name" required="false" />
			<sjm:textfield name="entity.taxCode" label="Tax Code" required="true" />
			
					
			<sjm:searchfield id="addressSearchField" name="addressSearchField" placeholder="Search addresses..." label="Address" />
			<ul id="addressListView" data-role="listview" data-inset="true"></ul>
						
			<sjm:searchfield id="nationalitySearchField" name="nationalitySearchField" placeholder="Search nationalities..." label="Nationality" />
			<ul id="nationalityListView" data-role="listview" data-inset="true"></ul>
			
			<label for="entity.birthDate">Date of Birth</label>
			<input name="entity.birthDate" title="Date of Birth" id="entity.birthDate" type="date" data-role="datebox" value="<s:date name='entity.birthDate' format='dd/MM/yyyy' />" data-options='{"mode": "flipbox", "overrideDateFormat": "%d/%m/%Y"}' />
			
			<sjm:textfield name="entity.birthPlace" label="Place of Birth" required="true" />
					
			<sjm:searchfield id="occupationSearchField" name="occupationSearchField" placeholder="Search occupations..." label="Occupation" />
			<ul id="occupationListView" data-role="listview" data-inset="true"></ul>			

			<sjm:textfield name="entity.motherMaidenName" label="Mother Maiden Name" required="true" />
				
			<sjm:select 
				name="identityTypeId" 
				headerKey=""
				headerValue="----------Select-----------"
				list="identityTypeLov"
				listKey="id"
				listValue="description"
				emptyOption="false"
				label="Identity Type" 
				required="true" 
			/>
			
			<sjm:textfield name="entity.otherIdentityType" label="Other Identity Type" required="false" />	
			
			<sjm:searchfield id="guardianSearchField" name="guardianSearchField" placeholder="Search relatives..." label="Parent/Guardian" />
			<ul id="guardianListView" data-role="listview" data-inset="true"></ul>			
			
			<sjm:searchfield id="employerSearchField" name="employerSearchField" placeholder="Search employers..." label="Employer" />
			<ul id="employerListView" data-role="listview" data-inset="true"></ul>			
				
			<sjm:select 
				name="employmentTypeId" 
				headerKey=""
				headerValue="----------Select-----------"
				list="employmentTypeLov"
				listKey="id"
				listValue="description"
				emptyOption="false"
				label="Employment Type" 
				required="true" 
			/>	
			
			<sjm:textfield name="entity.emailAddress" label="Email Address" required="false" />
			<sjm:textfield name="entity.mobilePhone" label="Mobile Phone" required="true" />
			<sjm:textfield name="entity.homePhone" label="Home Phone" required="false" />
			<sjm:textfield name="entity.officePhone" label="Office Phone" required="false" />
			
			<sjm:textfield name="entity.nameOfSpouse" label="Spouse Name" required="false" />
				
			<sjm:select 
				name="religionId" 
				headerKey=""
				headerValue="----------Select-----------"
				list="religionLov"
				listKey="id"
				listValue="description"
				emptyOption="false"
				label="Religion" 
				required="false" 
			/>	
				
			<sjm:select 
				name="nextOfKinRelId" 
				headerKey=""
				headerValue="----------Select-----------"
				list="relationshipTypeLov"
				listKey="id"
				listValue="description"
				emptyOption="false"
				label="Next-of-Kin Relationship" 
				required="true" 
			/>	
																											
			<sjm:select 
				name="entity.gender" 
				headerKey=""
				headerValue="----------Select-----------"
				list="genderLov"
				listKey="name()"
				listValue="name()"
				emptyOption="false"
				label="Gender" 
				required="true" 
			/>						
		
			<sjm:select 
				name="entity.maritalStatus" 
				headerKey=""
				headerValue="----------Select-----------"
				list="maritalStatusLov"
				listKey="name()"
				listValue="name()"
				emptyOption="false"
				label="Marital Status" 
				required="false" 
			/>	
			
			<sjm:searchfield id="nextOfKinSearchField" name="nextOfKinSearchField" placeholder="Search relatives..." label="Next-of-Kin" />
			<ul id="nextOfKinListView" data-role="listview" data-inset="true"></ul>			
						
			<sjm:searchfield id="spouseOccupationSearchField" name="spouseOccupationSearchField" placeholder="Search occupations..." label="Spouse Occupation" />
			<ul id="spouseOccupationListView" data-role="listview" data-inset="true"></ul>
						
			<label for="entity.spouseDob">Spouse's Date of Birth</label>
			<input name="entity.spouseDob" title="Spouse's Date of Birth" id="entity.spouseDob" type="date" data-role="datebox" value="<s:date name='entity.spouseDob' format='dd/MM/yyyy' />" data-options='{"mode": "flipbox", "overrideDateFormat": "%d/%m/%Y"}' />
						
			<label for="entity.weddingAnniversary">Wedding Anniversary</label>
			<input name="entity.weddingAnniversary" title="Wedding Anniversary" id="entity.weddingAnniversary" type="date" data-role="datebox" value="<s:date name='entity.weddingAnniversary' format='dd/MM/yyyy' />" data-options='{"mode": "flipbox", "overrideDateFormat": "%d/%m/%Y"}' />
					
			<s:file name="photo" label="Photo" accept="image/*" required="false" />
			<s:file name="signature" label="Signature" accept="image/*" required="false" />
						
		</s:form>
		<sjm:a button="true" buttonIcon="gear" formIds="personalDetailRecordForm" dataTheme="a">Save</sjm:a>
		<s:include value="/common/msg.jsp" />
		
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
		<script type="text/javascript">		
			$(document).on('pageinit', function(){
				
				$("#employerSearchField").on("input", function() {
					$("#employerSearchField").autocomplete("update", {
						source: '<s:property value="%{#employerFilterUrl}" />?param=' + $('#employerSearchField').val()
					});
				});

				
				$("#employerSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#employerListView'), // the listview to receive results
					source: '<s:property value="%{#employerFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#employerId').val( $a.data('autocomplete').value );
									$('#employerSearchField').val( $a.data('autocomplete').label );
									$("#employerSearchField").autocomplete('clear');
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
				
				$("#guardianSearchField").on("input", function() {
					$("#guardianSearchField").autocomplete("update", {
						source: '<s:property value="%{#relativeFilterUrl}" />?param=' + $('#guardianSearchField').val()
					});
				});

				
				$("#guardianSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#guardianListView'), // the listview to receive results
					source: '<s:property value="%{#relativeFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#guardianId').val( $a.data('autocomplete').value );
									$('#guardianSearchField').val( $a.data('autocomplete').label );
									$("#guardianSearchField").autocomplete('clear');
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
				
				$("#nextOfKinSearchField").on("input", function() {
					$("#nextOfKinSearchField").autocomplete("update", {
						source: '<s:property value="%{#relativeFilterUrl}" />?param=' + $('#nextOfKinSearchField').val()
					});
				});

				
				$("#nextOfKinSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#nextOfKinListView'), // the listview to receive results
					source: '<s:property value="%{#relativeFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#nextOfKinId').val( $a.data('autocomplete').value );
									$('#nextOfKinSearchField').val( $a.data('autocomplete').label );
									$("#nextOfKinSearchField").autocomplete('clear');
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
				
				$("#occupationSearchField").on("input", function() {
					$("#occupationSearchField").autocomplete("update", {
						source: '<s:property value="%{#occupationFilterUrl}" />?param=' + $('#occupationSearchField').val()
					});
				});

				
				$("#occupationSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#occupationListView'), // the listview to receive results
					source: '<s:property value="%{#occupationFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#occupationId').val( $a.data('autocomplete').value );
									$('#occupationSearchField').val( $a.data('autocomplete').label );
									$("#occupationSearchField").autocomplete('clear');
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
				
				$("#nationalitySearchField").on("input", function() {
					$("#nationalitySearchField").autocomplete("update", {
						source: '<s:property value="%{#nationalityFilterUrl}" />?param=' + $('#nationalitySearchField').val()
					});
				});

				
				$("#nationalitySearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#nationalityListView'), // the listview to receive results
					source: '<s:property value="%{#nationalityFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#nationalityId').val( $a.data('autocomplete').value );
									$('#nationalitySearchField').val( $a.data('autocomplete').label );
									$("#nationalitySearchField").autocomplete('clear');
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
				
				$("#spouseOccupationSearchField").on("input", function() {
					$("#spouseOccupationSearchField").autocomplete("update", {
						source: '<s:property value="%{#occupationFilterUrl}" />?param=' + $('#spouseOccupationSearchField').val()
					});
				});

				
				$("#spouseOccupationSearchField").autocomplete({
					method: 'GET', // allows POST as well
					icon: 'arrow-r', // option to specify icon
					target: $('#spouseOccupationListView'), // the listview to receive results
					source: '<s:property value="%{#occupationFilterUrl}" />?param=', // URL return JSON data
					callback: function(e) {
									var $a = $(e.currentTarget);
									$('#spouseOccupationId').val( $a.data('autocomplete').value );
									$('#spouseOccupationSearchField').val( $a.data('autocomplete').label );
									$("#spouseOccupationSearchField").autocomplete('clear');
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