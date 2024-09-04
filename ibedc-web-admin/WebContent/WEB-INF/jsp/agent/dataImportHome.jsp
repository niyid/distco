<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>Data Import</title>
</head>
<body>
	<table>
		<tr>
			<td>
				<s:url var="dataImportUrl" action="dataImport" namespace="/agent/ajax" />
				<sj:div id="dataImportDiv" href="%{dataImportUrl}" />
			</td>
		</tr>
	</table>
</body>
</html>