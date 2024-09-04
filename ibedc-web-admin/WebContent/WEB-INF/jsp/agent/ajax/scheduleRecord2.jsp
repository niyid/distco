<%@ include file="/common/taglibs.jsp"%>

	<table>
		<tr>
			<td>
				
			</td>
		</tr>
		<tr>
			<td class="windowPanel">
			<s:form id="scheduleRecordForm" action="scheduleRecord!save" namespace="/agent/ajax" theme="xhtml">
				<s:hidden name="addSkipped" />
				<s:hidden name="captureType" />
			<div>
				<table>
					<tr>
						<td>
							<s:textfield name="description" label="Description" labelSeparator=":" cssStyle="width: 200px;" required="true" />
						</td>
					</tr>
					<tr>
						<td>
							<sj:datepicker name="startDate" label="Start Date" labelSeparator=":" displayFormat="dd/mm/yy" required="true" minDate="%{new java.util.Date()}" />
						</td>
					</tr>
					<tr>
						<td>
							<span>Available Agents</span>
							<br />
							<s:checkboxlist 
								name="assignedAgentIds" 
								list="agentLov"
								listKey="top[0]"
								listValue="top[1]"
								labelSeparator=":"
								required="true"
								cssStyle="vertical"
								theme="simple"
							/>
						</td>
						<td>
							<span>Available Supervisors</span>
							<br />
							<s:checkboxlist 
								name="supervisorIds" 
								list="supervisorLov"
								listKey="top[0]"
								listValue="top[1]"
								labelSeparator=":"
								required="true"
								cssStyle="vertical"
								theme="simple"
							/>
						</td>
					</tr>										
				</table>		
				<table>
					<tr><td height="20"></td></tr>
					<tr>
						<td>
							<table>
								<tr>
									<td>
										<sj:submit button="true" value="Save" buttonIcon="ui-icon-gear" targets="scheduleRecordFormDiv" effect="highlight" effectDuration="500" indicator="indicator" />
									</td>
								</tr>
							</table>
						</td>
					</tr>					
				</table>
				</div>
				</s:form>
			</td>
		</tr>		
	</table>
	<s:if test="targets != null && !targets.isEmpty()">
		<h1>Schedule generated for items below</h1>
		<table class="data-listing">
			<thead>
				<tr>
					<td>Description</td>
				</tr>
			</thead>
			<s:iterator value="targets" status="idxStatus">
								<s:if test="top instanceof com.vasworks.ibedc.model.CaptureScheduleItemStreet">
									<s:if test="#status.index == 0">
										<thead>
											<tr>
												<td>Street</td>
											</tr>
										</thead>
									</s:if>
									<tr>
										<td><s:property value="geoStreet.description" /></td>
									</tr>
								</s:if>
								<s:if test="top instanceof com.vasworks.ibedc.model.CaptureScheduleItemPolygon">
									<s:if test="#status.index == 0">
										<thead>
											<tr>
												<td>Polygon ID</td>
											</tr>
										</thead>
									</s:if>
									<tr>
										<td><s:property value="geoPolygon.id" /></td>
									</tr>
								</s:if>
								<s:if test="top instanceof com.vasworks.ibedc.model.CaptureScheduleItemAddress">
									<s:if test="#status.index == 0">
									<thead>
										<tr>
											<td>Street</td>
											<td>Building Number</td>
										</tr>
									</thead>
									</s:if>
										<tr>
											<td><s:property value="geoStreet.description" /></td>
											<td><s:property value="buildingNumber" /></td>
										</tr>
								</s:if>
								<s:if test="top instanceof com.vasworks.ibedc.model.CaptureScheduleItemCustomer">
									<s:if test="#status.index == 0">
									<thead>
										<tr>
											<td>Street</td>
											<td>Address</td>
										</tr>
									</thead>
									</s:if>
										<tr>
											<td><s:property value="findStreet(geoAddress.id.geoStreetId).description" /></td>
											<td><s:property value="geoAddress.id.toShortString()" /></td>
										</tr>
								</s:if>			
			</s:iterator>
		</table>	
	</s:if>
<s:include value="/common/msg.jsp" />	