<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>Street Selection</title>
	</head>
	<body>
	
		<s:url var="streetSelectionSelUrl" action="streetSelection!pick" namespace="/agent/ajax" />
		<sjm:list
		    id="streetSelectionListView"
		    inset="true"
		    list="searchResult"
		    listKey="top[0]"
		    listValue="top[1]"
		    listHref="%{streetSelectionSelUrl}"
		    listParam="pickedId"
		/>	
	</body>
</html>
