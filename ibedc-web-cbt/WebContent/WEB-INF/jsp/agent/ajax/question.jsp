<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<h2>Question #<s:property value="question.questionIndex + 1" /></h2>
		</title>
	</head>
	<body>
		<table>
			<tr>
				<td colspan="2">
					<div id="countdown"></div>
				</td>
			</tr>
			<tr>
				<td colspan="2" align="center">
					<span><h1><s:property value="question.testQuestion" /></h1></span>
				</td>
			</tr>
			<tr>
				<td width="50%">
					<span style="color: red;"><h2>Choose ALL correct answers.</h2></span>
					<div id="questionDiv">
						<s:form id="questionForm" action="nextq!save" namespace="/agent/ajax" theme="xhtml" method="post">
							<sjm:checkboxlist 
								name="chosenOptions" 
								list="question.options"
								listKey="id.testOption"
								listValue="id.testOption.toString() + '. ' + optionMessage"
								labelSeparator=":"
								required="false"
								cssStyle="vertical"
								theme="simple"
							/>				
						</s:form>
					</div>
				</td>
				<td width="50%">
					<div>
						<s:if test="question.imageData != null">
							<img style='border: solid 1px #4f81bd;' src='<s:url action="imageDisplay" namespace="/download"><s:param name="fileId" value="%{question.id}" /></s:url>' />
						</s:if>				
					</div>
				</td>
			</tr>
			<tr>
				<td colspan="2">
					<sjm:a button="true" buttonIcon="gear" formIds="questionForm" dataTheme="a">Done</sjm:a>
				</td>			
			</tr>
		</table>
		<script type="text/javascript">
		$(function(){
			
			ts = (new Date()).getTime() + 30*1000;
			newYear = false;
				
			$('#countdown').countdown({
				timestamp	: ts,
				callback	: function(minutes, seconds) {
					if(minutes == 0 && seconds == 0) {
						window.location.href = 'nextq!save.jspx';
					}
				}
			});
		});		
		</script>		
	</body>
</html>