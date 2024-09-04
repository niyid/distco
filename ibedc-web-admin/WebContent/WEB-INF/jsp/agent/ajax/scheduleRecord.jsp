<%@ include file="/common/taglibs.jsp"%>

<s:form id="scheduleRecordForm" action="scheduleRecord!process" namespace="/agent/ajax" theme="xhtml">
	<s:checkbox name="addSkipped" label="Roll Over Skipped Items" />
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
	<sj:submit button="true" value="Next" buttonIcon="ui-icon-gear" targets="scheduleRecordFormDiv" effect="highlight" effectDuration="500" indicator="indicator" />
</s:form>

<s:include value="/common/msg.jsp" />	