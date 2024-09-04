<%@ include file="/common/taglibs.jsp"%>

	<s:url var="liveScheduleTaskUrl" action="liveScheduleDetail" namespace="/agent/ajax">
		<s:param name="scheduleId" value="%{scheduleId}" />
		<s:param name="captureType" value="%{captureType}" />
	</s:url>
	<sj:div id="liveScheduleTaskDiv" href="%{liveScheduleTaskUrl}" reloadTopics="reloadLiveScheduleTaskDiv" />
<script type="text/javascript">
     var auto = setInterval(function() {
          $('#liveScheduleTaskDiv').publish('reloadLiveScheduleTaskDiv');
     }, 20000); // refresh every 10000 milliseconds
</script>