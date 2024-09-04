<%@ include file="/common/taglibs.jsp"%>
<html>
<head>
<title>Schedule Status Chart</title>
</head>
<body>
	<table>
		<tr>
			<td>
				<s:url var="scheduleStatusChartStreetUrl" action="scheduleStatusChart" namespace="/agent/ajax">
					<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@STREET" />
				</s:url>
				<sj:a button="true" href="%{scheduleStatusChartStreetUrl}" indicator="indicator" targets="scheduleStatusChartDiv">Street Survey</sj:a>
			</td>
			<td>
				<s:url var="scheduleStatusChartAddressUrl" action="scheduleStatusChart" namespace="/agent/ajax">
					<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@ADDRESS" />
				</s:url>
				<sj:a button="true" href="%{scheduleStatusChartAddressUrl}" indicator="indicator" targets="scheduleStatusChartDiv">Address Enumeration</sj:a>
			</td>
			<td>
				<s:url var="scheduleStatusChartPolygonUrl" action="scheduleStatusChart" namespace="/agent/ajax">
					<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@POLYGON" />
				</s:url>
				<sj:a button="true" href="%{scheduleStatusChartPolygonUrl}" indicator="indicator" targets="scheduleStatusChartDiv">Polygon Enumeration</sj:a>
			</td>
			<td>
				<s:url var="scheduleStatusChartCustomerUrl" action="scheduleStatusChart" namespace="/agent/ajax">
					<s:param name="captureType" value="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@CUSTOMER" />
				</s:url>
				<sj:a button="true" href="%{scheduleStatusChartCustomerUrl}" indicator="indicator" targets="scheduleStatusChartDiv">Customer Enumeration</sj:a>
			</td>
		</tr>
	</table>
	<table>
		<tr>
			<td>
				<sj:div id="scheduleStatusChartDiv" href="%{scheduleStatusChartStreetUrl}" />
			</td>
		</tr>
	</table>
</body>
</html>