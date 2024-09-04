<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>Schedule Generation</title>
</head>
<body>
	<table>
		<tr>
			<td>
				<s:url var="scheduleRecordFormUrl" action="scheduleRecord" namespace="/agent/ajax" />
				<sj:div id="scheduleRecordFormDiv" href="%{scheduleRecordFormUrl}" />
			</td>
		</tr>
	</table>
</body>
</html>