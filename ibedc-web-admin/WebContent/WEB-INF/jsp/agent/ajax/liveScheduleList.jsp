<%@ include file="/common/taglibs.jsp"%>

	<table>
		<tr>
			<td class="windowHeader">Schedule Real-time Update</td>
		</tr>
		<tr>
			<td class="windowPanel">
			<div>		
				<table>
					<tr>
						<td>
						<div id="itemInnerDiv" style="border: solid 1px #4f81bd; background: #ffffff; padding: 4px; height: 250px; overflow: auto;">
							<s:if test="schedules == null || schedules.isEmpty()">
								No schedule items available at this time.
							</s:if>
							<s:else>
							<table class="data-listing">
								<thead>
									<tr>
										<td>Type</td>
										<td>Description</td>
										<td>Start Date</td>
										<td>End Date</td>
										<td></td>
										<td></td>
									</tr>
								</thead>
								<s:iterator value="schedules" var="resultRow">
									<tr>
										<td><s:property value="captureType" /></td>
										<td><s:property value="description" /></td>
										<td><s:date name="startDate" format="dd/MM/yyyy HH:mm" /></td>
										<td><s:date name="endDate" format="dd/MM/yyyy HH:mm" /></td>
										<td>
											<s:url var="liveDetailUrl" action="liveScheduleDetail" namespace="/agent/ajax" escapeAmp="false">
												<s:param name="scheduleId" value="%{id}" />
												<s:param name="captureType" value="%{captureType}" />
											</s:url>
											<sj:a button="false" buttonIcon="ui-icon-gear" href="%{liveDetailUrl}" targets="liveScheduleTaskDiv">Details</sj:a>
										</td>
										<td>
											<s:url var="liveDetailVerifyUrl" action="liveScheduleDetail!verifyAll" namespace="/agent/ajax" escapeAmp="false">
												<s:param name="scheduleId" value="%{id}" />
												<s:param name="captureType" value="%{captureType}" />
											</s:url>
											<sj:a button="false" buttonIcon="ui-icon-gear" href="%{liveDetailVerifyUrl}" targets="liveScheduleTaskDiv">Verify All Completed</sj:a>
										</td>
									</tr>
								</s:iterator>
							</table>
							</s:else>
						</div>
						</td>
					</tr>
				</table>
				</div>
			</td>
		</tr>		
	</table>
