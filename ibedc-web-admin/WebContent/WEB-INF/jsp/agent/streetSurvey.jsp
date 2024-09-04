<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>Street Survey Monitor</title>
</head>
<body>
	<s:url var="streetSurveyListUrl" action="streetSurveyList" namespace="/agent/ajax" />
	<sj:div id="streetSurveyDiv" href="%{streetSurveyListUrl}" reloadTopics="reloadStreetSurveyDiv" />
	
<script type="text/javascript">
     var auto = setInterval(function() {
          $('#streetSurveyDiv').publish('reloadStreetSurveyDiv');
     }, 10000); // refresh every 10000 milliseconds
</script>
</body>
</html>