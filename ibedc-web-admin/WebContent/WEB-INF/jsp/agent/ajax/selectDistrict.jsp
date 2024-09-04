	<%@ include file="/common/taglibs.jsp"%>

	<table>
		<s:if test="#session.districtId != null">
			<tr>		
				<td>
					<s:url var="importUrl" action="dataImportHome" namespace="/agent" />
					<sj:a button="true" href="%{importUrl}" indicator="indicator" openDialog="importDialog">Import Records</sj:a>
				</td>		
			</tr>
			<tr>		
				<td>
					<s:url var="scheduleRecordUrl" action="scheduleRecordHome" namespace="/agent" />
					<sj:a button="true" href="%{scheduleRecordUrl}" indicator="indicator" openDialog="scheduleRecordDialog">Schedule Setup</sj:a>
				</td>		
			</tr>
			<tr>		
				<td>
					<s:url var="scheduleListUrl" action="scheduleSearch" namespace="/agent/ajax" />
					<sj:a button="true" href="%{scheduleListUrl}" indicator="indicator" openDialog="scheduleListDialog">Schedule List</sj:a>
				</td>		
			</tr>
			<tr>		
				<td>
					<s:url var="performanceChartUrl" action="performanceChart" namespace="/agent/ajax" />
					<sj:a button="true" href="%{performanceChartUrl}" indicator="indicator" openDialog="performanceChartDialog">Performance Line Chart</sj:a>
				</td>		
			</tr>
			<tr>		
				<td>
					<s:url var="scheduleStatusChartUrl" action="scheduleStatusChartHome" namespace="/agent" />
					<sj:a button="true" href="%{scheduleStatusChartUrl}" indicator="indicator" openDialog="scheduleStatusChartDialog">Schedule Status Pie Chart</sj:a>
				</td>		
			</tr>
		</s:if>
		<s:else>
			<tr>		
				<td>
				<s:form id="selectedDistrictForm" action="selectDistrict" namespace="/agent/ajax" theme="xhtml">
							<s:select 
								name="districtId" 
								headerKey=""
								headerValue="----------Select District-----------"
								list="districtLov"
								listKey="id"
								listValue="geoState.stateName + ' - ' + description"
								emptyOption="false"
							/>
					<sj:submit button="true" value="Switch" buttonIcon="ui-icon-gear" effect="highlight" effectDuration="500" indicator="indicator" />
				</s:form>
				</td>		
			</tr>		
		</s:else>
	</table>				
