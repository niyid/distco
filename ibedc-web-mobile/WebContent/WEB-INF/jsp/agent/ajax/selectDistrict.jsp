<%@ include file="/common/taglibs.jsp"%>
				<s:form id="selectedDistrictForm" action="selectDistrict" namespace="/agent/ajax" theme="xhtml">
							<sjm:select 
								name="districtId" 
								headerKey=""
								headerValue="----------Select District-----------"
								list="districtLov"
								listKey="id"
								listValue="description"
								emptyOption="false"
							/>
				</s:form>
				<sjm:a button="true" buttonIcon="gear" formIds="selectedDistrictForm" dataTheme="a">Save</sjm:a>
				<s:include value="/common/msg.jsp" />