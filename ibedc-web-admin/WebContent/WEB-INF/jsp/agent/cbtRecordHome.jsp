<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>CBT Generation</title>
</head>
<body>
	<table>
		<tr>
			<td width="30%">
				<s:url var="cbtRecordFormUrl" action="cbtRecord" namespace="/agent/ajax" />
				<sj:div id="cbtRecordFormDiv" href="%{cbtRecordFormUrl}" />
			</td>
			<td>
				<s:url var="cbtListUrl" action="cbtList" namespace="/agent/ajax" />
				<sj:div id="cbtListDiv" href="%{cbtListUrl}" reloadTopics="reloadCbtListDiv" />
			</td>			
		</tr>
	</table>
<script type="text/javascript" >
	$.subscribe('refreshCbtListDiv', function(event,data) {
        $('#cbtListDiv').publish('reloadCbtListDiv');
	});
</script>	
</body>
</html>