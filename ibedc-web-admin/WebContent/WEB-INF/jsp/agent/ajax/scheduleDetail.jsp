<%@ include file="/common/taglibs.jsp"%>

	<table>
		<tr>
			<s:url var="searchExportUrl" action="fileDownload" namespace="/download"><s:param name="filePath" value="%{exportFile}" /></s:url>
			<td class="windowHeader">Schedule Items <s:if test="searchExport2Excel"><s:a href="%{searchExportUrl}">Export</s:a></s:if></td>
		</tr>
		<tr>
			<td class="windowPanel">
			<div>
				<table>
					<tr>
						<td>
						<div id="scheduleItemInnerDiv" style="border: solid 1px #4f81bd; background: #ffffff; padding: 4px; height: 250px; overflow: auto;">
							<s:if test="searchItems == null || searchItems.isEmpty()">
								No schedule searchItems available.
							</s:if>
							<s:else>
							<table class="data-listing">

								<s:if test="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@STREET == searchCaptureType">
									<thead>
										<tr>
											<td>Street</td>
											<td>Agent</td>
											<td>Status</td>
											<td>Completion Time</td>
											<td>Verification Time</td>
											<td>Skipped Time</td>
											<td>Rejection Time</td>
											<td>Photos</td>
										</tr>
									</thead>
									<s:iterator value="searchItems" var="resultRow">
										<tr>
											<td><s:property value="geoStreet.description" /></td>
											<td><s:property value="scheduleAgent.displayName" /></td>
											<td><s:property value="captureStatus" /></td>
											<td><s:date name="completionDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="verificationDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="skippedDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="rejectionDate" format="dd/MM/yyyy HH:mm" /></td>
											<td>
												<s:url var="schedulePhotoUrl" action="schedulePhotos" namespace="/agent/ajax" escapeAmp="false">
													<s:param name="scheduleItemId" value="%{id}" />
												</s:url>
												<sj:a button="false" buttonIcon="ui-icon-gear" href="%{schedulePhotoUrl}" targets="schedulePhotoDialog">Photos</sj:a>
											</td>
										</tr>
									</s:iterator>
								</s:if>
								<s:if test="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@ADDRESS == searchCaptureType">
									<thead>
										<tr>
											<td>Street</td>
											<td>Building Number</td>
											<td>Agent</td>
											<td>Status</td>
											<td>Completion Time</td>
											<td>Verification Time</td>
											<td>Skipped Time</td>
											<td>Rejection Time</td>
											<td>Photos</td>
										</tr>
									</thead>
									<s:iterator value="searchItems" var="resultRow">
										<tr>
											<td><s:property value="geoStreet.description" /></td>
											<td><s:property value="buildingNumber" /></td>
											<td><s:property value="scheduleAgent.displayName" /></td>
											<td><s:property value="captureStatus" /></td>
											<td><s:date name="completionDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="verificationDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="skippedDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="rejectionDate" format="dd/MM/yyyy HH:mm" /></td>
											<td>
												<s:url var="schedulePhotoUrl" action="schedulePhotos" namespace="/agent/ajax" escapeAmp="false">
													<s:param name="scheduleItemId" value="%{id}" />
												</s:url>
												<sj:a button="false" buttonIcon="ui-icon-gear" href="%{schedulePhotoUrl}" targets="schedulePhotoDialog">Photos</sj:a>
											</td>
										</tr>
									</s:iterator>
								</s:if>
								<s:if test="@com.vasworks.ibedc.model.CaptureSchedule$CaptureType@CUSTOMER == searchCaptureType">
									<thead>
										<tr>
											<td>Address</td>
											<td>Agent</td>
											<td>Status</td>
											<td>Completion Time</td>
											<td>Verification Time</td>
											<td>Skipped Time</td>
											<td>Rejection Time</td>
											<td>Photos</td>
										</tr>
									</thead>
									<s:iterator value="searchItems" var="resultRow">
										<tr>
											<td><s:property value="geoAddress.id.toShortString()" /></td>
											<td><s:property value="scheduleAgent.displayName" /></td>
											<td><s:property value="captureStatus" /></td>
											<td><s:date name="completionDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="verificationDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="skippedDate" format="dd/MM/yyyy HH:mm" /></td>
											<td><s:date name="rejectionDate" format="dd/MM/yyyy HH:mm" /></td>
											<td>
												<s:url var="schedulePhotoUrl" action="schedulePhotos" namespace="/agent/ajax" escapeAmp="false">
													<s:param name="scheduleItemId" value="%{id}" />
												</s:url>
												<sj:a button="false" buttonIcon="ui-icon-gear" href="%{schedulePhotoUrl}" targets="schedulePhotoDialog">Photos</sj:a>
											</td>
										</tr>
									</s:iterator>
								</s:if>
								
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
