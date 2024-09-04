<%@ include file="/common/taglibs.jsp"%>

	<table>
		<tr>
			<td>
				
			</td>
		</tr>
		<tr>
			<td class="windowPanel">
			<s:form id="cbtRecordForm" action="cbtRecord!save" namespace="/agent/ajax" theme="xhtml">
			<div>
				<table>
					<tr>
						<td>
							<s:select 
								name="captureType" 
								headerKey=""
								headerValue="----------Select-----------"
								list="captureTypeLov"
								listKey="name()"
								listValue="name()"
								emptyOption="false"
								label="Capture Type" 
								labelSeparator=":"
								required="true"
							/>						
						</td>
					</tr>
					<tr>
						<td>
							<s:textfield name="description" label="Description" labelSeparator=":" cssStyle="width: 200px;" required="true" />
						</td>
					</tr>
					<tr>
						<td>
							<sj:datepicker name="testDate" label="Test Date" labelSeparator=":" displayFormat="dd/mm/yy" required="true" minDate="%{new java.util.Date()}" timepicker="true" />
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
					</tr>										
				</table>		
				<table>
					<tr><td height="20"></td></tr>
					<tr>
						<td>
							<table>
								<tr>
									<td>
										<sj:submit button="true" value="Save" buttonIcon="ui-icon-gear" targets="cbtRecordFormDiv" onCompleteTopics="refreshCbtListDiv" effect="highlight" effectDuration="500" indicator="indicator" />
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
<s:include value="/common/msg.jsp" />	