<%@ include file="/common/taglibs.jsp"%>

<html>
	<head>
		<title>
			<h2>Polygon #<s:property value="#session.polygon_id" /></h2>
		</title>
	</head>
	<body>
		<span style="text-align: center;"><s:if test="statistics != null"><h2>Average Completion: <s:property value="getText('{0,number,####.0000}',{statistics.averageCompletion})" /> minutes</h2></s:if></span>
		<div>
			<s:url var="poleUrl" action="poleRecord" namespace="/agent/ajax" />
			<s:url var="tranUrl" action="transformerRecord" namespace="/agent/ajax" />
			<sjm:a id="poleButton" href="%{poleUrl}" button="true" data-inline="true" buttonIcon="gear" dataTheme="b" data-ajax="false" onclick="return confirm('Any unsaved data will be lost; Continue?')">Capture Pole</sjm:a>
			<sjm:a id="tranButton" href="%{tranUrl}" button="true" data-inline="true" buttonIcon="gear" dataTheme="b" data-ajax="false" onclick="return confirm('Any unsaved data will be lost; Continue?')">Capture Transformer</sjm:a>
		</div>
		<h1>Street: <span id="streetNameText"></span></h1>		
		<table>
			<tr>
				<td>
					<div id="polygonDiv" style="width:600px;">
						<s:form id="polygonSurveyForm" action="polygonSurvey!save" namespace="/agent/ajax" theme="xhtml" method="post" enctype="multipart/form-data" data-ajax="false">
							<s:hidden id="streetName" name="streetName" />
							<s:hidden id="itemId" name="itemId" />
							<s:hidden name="addressId" />
							<s:hidden id="lat" name="lat" />
							<s:hidden id="lon" name="lon" />
							<s:hidden id="locn" name="locn" />
							
							<sjm:checkbox name="asymmetric" label="Asymmetric" />
							
							<sjm:textfield name="houseNumber" label="House Number" required="true" />
						
							<sjm:textfield name="duplicators" label="Duplicators" required="true" />
							
							<sjm:textfield name="stairs" label="Stairs" required="true" />
					
							<sjm:textfield name="floors" label="Floors" required="true" />
					
							<sjm:textfield name="wings" label="Wings" required="true" />
							
							<s:file name="upload" label="Elevation View" required="true" />
							
							<s:file name="upload" label="Axonometric View" required="true" />
							
						</s:form>
						<s:form id="polygonSkipForm" action="polygonSurvey!skip" namespace="/agent/ajax" theme="xhtml" method="post">
						</s:form>
						
						<sjm:a button="true" buttonIcon="gear" formIds="polygonSurveyForm" dataTheme="a">Save</sjm:a>
						<sjm:a button="true" buttonIcon="gear" formIds="polygonSkipForm" dataTheme="a">Skip</sjm:a>
						<s:include value="/common/msg.jsp" />
					</div>
				</td>
				<td>
					<div id="mapCanvas" class="item rounded" style="width:600px; height:400px;"></div>
				</td>
			</tr>
		</table>
		<script type="text/javascript">
			$(function() {
				$('#mapCanvas').gmap().bind('init', function(evt, map) {
					$('#mapCanvas').gmap('getCurrentPosition', function(position, status) {
						if ( status === 'OK' ) {
							//var clientPosition = new google.maps.LatLng(position.coords.latitude, position.coords.longitude);
							var clientPosition = new google.maps.LatLng(7.435604782283255, 3.9171644300222397);
							$('#mapCanvas').gmap('addMarker', {'position': clientPosition, 'bounds': true, 'draggable' : true}, function(map, marker) {								
								findLocation(marker.getPosition(), marker);
							}).dragend( function(event) {
								findLocation(event.latLng, this);
							});														
							
							$('#mapCanvas').gmap('option', 'zoom', 20);
							drawAllPolygons(clientPosition);
						}
					});   
				});
			});
			
			function findLocation(location, marker) {
				$('#mapCanvas').gmap('search', {'location': location}, function(results, status) {
					if ( status === 'OK' ) {
						var locnStr = '';
						$.each(results[0].address_components, function(i,v) {
							if ( v.types[0] == "sublocality") {
								locnStr += (v.long_name);
							} else if ( v.types[0] == "administrative_area_level_1" || 
								 v.types[0] == "administrative_area_level_2" ) {
								locnStr += (', ' + v.long_name);
							} else if ( v.types[0] == "country") {
								locnStr += (', ' + v.long_name);
							}
							
							if ( v.types[0] == "route") {
								$('#streetName').val(v.long_name);
								$('#streetNameText').html(v.long_name);
							}
						});
						$('#locn').val(locnStr);
						$('#lat').val(location.lat());
						$('#lon').val(location.lng());
						marker.setTitle(locnStr);
					}
				});
			}
			
			<s:property value='polygonScript' />
		</script>
		<s:include value="geolocator.jsp" />	
	</body>
</html>