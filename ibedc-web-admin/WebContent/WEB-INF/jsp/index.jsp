<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>IBEDC Customer Enumeration Dashboard</title>
</head>
<body>
<security:authorize access="hasAnyRole('ROLE_SUPERVISOR','ROLE_ADMIN')">
	<table>
		<tr>
			<td width="20%">
				<s:url var="selectDistrictUrl" action="selectDistrict" namespace="/agent/ajax" />
				<sj:div id="selectDistrictDiv" href="%{selectDistrictUrl}" />
			</td>		
			<td>
				<s:url var="liveScheduleListUrl" action="liveScheduleList" namespace="/agent/ajax" />
				<sj:div id="liveScheduleDiv" href="%{liveScheduleListUrl}" reloadTopics="reloadLiveScheduleDiv" />
			</td>
		</tr>
		<tr>
			<td></td>
			<td>
				<s:url var="liveScheduleTaskUrl" action="liveScheduleDetail" namespace="/agent/ajax" />
				<sj:div id="liveScheduleTaskDiv" href="%{liveScheduleTaskUrl}" reloadTopics="reloadLiveScheduleTaskDiv" />			
			</td>
		</tr>
	</table>

	<sj:dialog id="importDialog" autoOpen="false" modal="true" title="Data Import" width="1000" />
	<sj:dialog id="scheduleRecordDialog" autoOpen="false" modal="true" title="Create Schedule" width="1000" />
	<sj:dialog id="scheduleDetailDialog" autoOpen="false" modal="true" title="Schedule Details" width="1000" />
	<sj:dialog id="scheduleListDialog" autoOpen="false" modal="true" title="Schedule List" width="800" />
	<sj:dialog id="scheduleItemPhotoDialog" autoOpen="false" modal="true" title="Schedule Photos" width="800" onOpenTopics="openSchedulePhotos" onCloseTopics="closeSchedulePhotos" />
	<sj:dialog id="performanceChartDialog" autoOpen="false" modal="true" title="Performance Trends" width="800" />
	<sj:dialog id="scheduleStatusChartDialog" autoOpen="false" modal="true" title="Schedule Status Chart" width="800" />
	
	<img id="indicator" style="position: absolute; top: 50%; left: 50%; display:none;" src="/ibedc-admin/img/indicator.gif" alt="Processing..." />
	<script type="text/javascript">
	    var auto1 = setInterval(function() {
	          $('#liveScheduleDiv').publish('reloadLiveScheduleDiv');
	    }, 10000); // refresh every 10000 milliseconds
	
	    var auto2 = setInterval(function() {
	          $('#liveScheduleTaskDiv').publish('reloadLiveScheduleTaskDiv');
	    }, 5000); // refresh every 10000 milliseconds
	    
		$.subscribe('openSchedulePhotos', function(event,data) {
		   	clearInterval(auto2);
		});
	    
		   
		$.subscribe('closeSchedulePhotos', function(event,data) {
		  	auto2 = setInterval(function() {
	            $('#liveScheduleTaskDiv').publish('reloadLiveScheduleTaskDiv');
	      }, 5000); 
		});
	</script>
</security:authorize>
<security:authorize access="hasAnyRole('ROLE_TRAINER')">
	<table>
		<tr>
			<td>
				<s:url var="cbtRecordUrl" action="cbtRecordHome" namespace="/agent" />
				<sj:a button="true" href="%{cbtRecordUrl}" indicator="indicator" openDialog="cbtRecordDialog">CBT Setup</sj:a>
			</td>
		</tr>
	</table>
	<sj:dialog id="cbtRecordDialog" autoOpen="false" modal="true" title="Create CBT" width="1200" />
</security:authorize>
<security:authorize access="!hasAnyRole('ROLE_SUPERVISOR','ROLE_ADMIN','ROLE_TRAINER')">
	<sj:dialog id="permissionDialog" autoOpen="true" modal="true" title="Limited Permission" width="400" >Insufficient permissions. Contact your administrator if you should have access or Login.</sj:dialog>
</security:authorize>

</body>
</html>