<%@ include file="/common/taglibs.jsp"%>

<table>
	<tr>
		<td class="windowHeader"><div>Computer-Based Tests</div></td>
	</tr>
	<tr>
		<td class="windowPanel">
			<div id="cbtListInnerDiv" style="border: solid 1px #4f81bd; background: #ffffff; padding: 4px; height: 200px; overflow: auto;">
				<table class="data-listing">
					<thead>
						<tr>
							<td width="10%">Type</td>
							<td width="20%" align="right">Start</td>
							<td width="20%" align="right">End</td>
							<td width="55%" align="right">Description</td>
							<td width="5%"></td>
						</tr>
					</thead>
					<s:iterator value="cbts">
						<tr>
							<td><s:property value="captureType" /></td>
							<td align="right"><s:date name="validityDateStart" format="dd/MM/yyyy hh:mm a" /></td>
							<td align="right"><s:date name="validityDateEnd" format="dd/MM/yyyy hh:mm a" /></td>
							<td align="right"><s:property value="description" /></td>
						</tr>
					</s:iterator>
				</table>
			</div>
		</td>
	</tr>
</table>