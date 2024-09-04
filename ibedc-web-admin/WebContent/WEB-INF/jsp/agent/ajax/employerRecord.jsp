<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<s:if test="employerId == null">Add</s:if><s:else>Edit</s:else> Employer
		</title>
	</head>
	<body>
		<s:form id="employerRecordForm" action="employerRecord!save" namespace="/agent/ajax" theme="xhtml" method="post">
			<s:hidden name="employerId" />
			<s:hidden id="addressId" name="addressId" />
			<sjm:textfield name="entity.employerName" label="Name" required="true" />

			<s:url var="addressFilterUrl" action="listAddress" namespace="/json" />
			
			<sjm:searchfield id="addressSearchField" name="addressSearchField" placeholder="Search addresses..." label="Address" />
			<ul id="addressListView" data-role="listview" data-inset="true"></ul>			
					
		</s:form>
		<sjm:a button="true" buttonIcon="gear" formIds="employerRecordForm" dataTheme="a">Save</sjm:a>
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
	</body>
</html>
