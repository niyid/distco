<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<h2><s:property value="#session.street_description" /> - [<s:property value="#session.survey_address_desc" />]</h2>
			<s:if test="statistics != null"><h3>Average Completion: <s:property value="statistics.averageCompletion" /> minutes</h3></s:if>
		</title>		
	</head>
	<body>
		<span style="text-align: center;"><s:if test="statistics != null"><h2>Average Completion: <s:property value="getText('{0,number,####.0000}',{statistics.averageCompletion})" /> minutes</h2></s:if></span>
	    <s:form id="customerSurveyForm" action="customerSurvey!save" namespace="/agent/ajax" theme="xhtml" method="post" enctype="multipart/form-data" data-ajax="false">
	    	<s:hidden id="itemId" name="itemId" />
        		<div class="ui-content" id="one">
			    	<%@include file="enumerationRecord.jsp" %>
					<a id='btnShowEnumerationSign1' data-role="button" data-theme="b" href='#' onclick="showEnumerationSignature();">Next</a>
			    </div>
        		<div class="ui-content" id="oneSignature" hidden="true">
					<div id="signatureDataEnumParent">
						<h1>Data Enumerator Signature</h1>
						<div id="signatureDataEnum"></div>
					</div>
					<div id="signatureTechEnumParent">
						<h1>Technical Enumerator Signature</h1>
						<div id="signatureTechEnum"></div>
					</div>
					<a id='btnShowEnumeration2' data-role="button" data-theme="b" href='#' onclick="showEnumeration();">Previous</a>
					<a id='btnShowReregistration2' data-role="button" data-theme="b" href='#' onclick="showReregistration();">Next</a>
				</div>
			    <div class="ui-content" id="two" hidden="true">
			    	<%@include file="reregistrationRecord.jsp" %>
			    	<a id='btnShowEnumerationSign3' data-role="button" data-theme="b" href='#' onclick="showEnumerationSignature();">Previous</a>
			    	<a id='btnShowReregistrationSign3' data-role="button" data-theme="b" href='#' onclick="showReregistrationSignature();">Next</a>
			    </div>							    
        		<div class="ui-content" id="twoSignature" hidden="true">
					<div id="signatureCustomerParent">
						<h1>Customer Signature</h1>
						<div id="signatureCustomer"></div>
					</div>
					<a id='btnShowReregistration4' data-role="button" data-theme="b" href='#' onclick="showReregistration();">Previous</a>
				</div>			
	    </s:form>
	    <sjm:a button="true" buttonIcon="gear" formIds="customerSurveyForm" dataTheme="a">Save</sjm:a>
	    <s:form id="customerSkipForm" action="addressSurvey!skip" namespace="/agent/ajax" theme="xhtml" method="post">
		</s:form>
	    <sjm:a button="true" buttonIcon="gear" formIds="customerSkipForm" dataTheme="a">Skip</sjm:a>
	    <s:form id="addressInvalidForm" action="addressSurvey!invalidAddress" namespace="/agent/ajax" theme="xhtml" method="post">
		</s:form>
	    <sjm:a button="true" buttonIcon="gear" formIds="addressInvalidForm" dataTheme="a">Invalid Address</sjm:a>
	    <s:include value="/common/msg.jsp" />
	    <script src="<c:url value='/script/jSignature.min.js'/>"></script>
		    
		 <script>
		    $(document).ready(function() {
		        $("#signatureDataEnum").jSignature({width:600,height:200});
		        $("#signatureTechEnum").jSignature({width:600,height:200});
		    });
		    
		    $(document).ready(function() {
		        $("#signatureCustomer").jSignature({width:600,height:200});
		    });
		    
		    function showEnumeration() {
		    	$("#twoSignature").hide();
		    	$("#oneSignature").hide();
		    	$("#two").hide();
		    	$("#one").show();
		    }
		    
		    function showEnumerationSignature() {
		    	$("#one").hide();
		    	$("#twoSignature").hide();
		    	$("#two").hide();
		    	$("#oneSignature").show();
		    }	
		    
		    function showReregistration() {
		    	$("#one").hide();
		    	$("#two").show();
		    	$("#twoSignature").hide();
		    	$("#oneSignature").hide();
		    }
		    
		    function showReregistrationSignature() {
		    	$("#one").hide();
		    	$("#two").hide();
		    	$("#twoSignature").show();
		    	$("#oneSignature").hide();
		    }	 
	   	</script>	
	</body>
</html>