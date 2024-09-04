<%@ include file="/common/taglibs.jsp"%>
<s:form id="dataImportForm" action="dataImport!uploadFile" namespace="/agent/ajax" theme="xhtml" method="post" enctype="multipart/form-data" data-ajax="false">
	<s:select
		name="recordType" 
		list="#{0:'Field Agents',1:'Street'}" 
		label="Import Data" 
		emptyOption="false" 			
		headerKey=""
		headerValue="----------Select-----------"
		onchange="$.publish('displayCommunityLovTopic')"
	/>
		
	<s:select
		name="communityId"
		label="Community" 
		headerKey=""
		headerValue="----------Select Community-----------"
		list="communityLov"
		listKey="id"
		listValue="geoLocality.geoDistrict.description + ' - ' + description"
		emptyOption="false"
	/>
	<s:file name="excelImport" label="Data File (.XLS)" required="true" />
	<sj:submit button="true" value="Import" buttonIcon="ui-icon-gear" listenTopics="displayCommunityLovTopic" targets="dataImportDiv" effect="highlight" effectDuration="1000" indicator="indicator" />
</s:form>
<s:include value="/common/msg.jsp" />	