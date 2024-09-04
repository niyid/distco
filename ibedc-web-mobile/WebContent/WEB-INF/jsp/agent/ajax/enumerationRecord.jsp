	<div>
			<sjm:textfield name="customerEnumeration.customerName" label="Name of Customer" />
			<sjm:textfield name="customerEnumeration.customerNameId" label="Customer Identification" />
			<sjm:textfield name="customerEnumeration.nameOnBill" label="Name on Bill" />
			<sjm:textfield name="customerEnumeration.nameOnBillId" label="Bill Person Identification" />
	
				<sjm:select 
					list="electricPoleLov"
					label="Previous pole" 
					emptyOption="false" 			
					name="previousPoleId" 
					headerKey=""
					headerValue="----------Select Pole-----------"
					listKey="id"
					listValue="id"
				/>
										
				<sjm:select 
					list="electricPoleLov"
					label="Current pole" 
					emptyOption="false" 			
					name="currentPoleId" 
					headerKey=""
					headerValue="----------Select Pole-----------"
					listKey="id"
					listValue="id"
				/>

				<sjm:textfield name="customerEnumeration.averageDailyHourSupply" label="Average daily hours of supply" />
							
			</fieldset>
			
			<fieldset form="customerSurveyForm" name="meteringData" id="meteringData">
				
				<legend><h1>Metering Data</h1></legend>
				
				<sjm:textfield name="customerEnumeration.meterNumber" label="Meter Number" />
				
				<sjm:textfield name="customerEnumeration.meterReading" label="Meter Reading" />
				
				<sjm:checkbox name="serviceLineHasJoints" label="Does service line have joints near the meter up to 2 meters?" />
				
				<sjm:checkbox name="serviceLineVisible" label="Service line visible up to meter?" />
				
				<sjm:checkbox name="meterAccessible" label="Meter accessible for reading?" />
				
				<sjm:textarea name="customerEnumeration.inaccessibleReason" label="Reason for non-accessibility" rows="5" cols="100" />
				
				<sjm:select
					name="customerEnumeration.customerType" 
					list="#{'MD':'MD','NMD':'Non MD'}" 
					label="Meter Status (MD Only)" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
								
				<sjm:select list="#{'LT_SINGLE_PHASE':'LT single phase','LT_THREE_PHASE':'LT three phase','11_KV_SUPPLY':'11 KV supply','33_KV_SPPLY':'33 KV supply'}"
					name="customerEnumeration.supplyType" 
					label="Supply Type" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
							
				<sjm:select 
					name="customerEnumeration.meteringType"
					list="#{'PREPAID':'Pre Paid Meter','CREDIT':'Credit Meter','DIRECT':'Direct Connection'}" 
					label="Metering Type" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
				
				<sjm:select 
					name="customerEnumeration.meterStatus"
					list="#{'FAULTY':'Faulty','WORKING':'Working'}" 
					label="Meter Status (MD Only)" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
				
				<sjm:checkbox name="meterProperlySealed" label="Meter properly sealed (terminal cover)?" />
				
				<sjm:textarea name="customerEnumeration.remarks" label="Remarks" rows="5" cols="100" />
				
				<sjm:textfield name="techEnumName" label="Name of Technical Enumerator" />
														
			</fieldset>			
			
			<s:hidden id="lat" name="lat" />
			<s:hidden id="lon" name="lon" />
			<s:hidden id="locn" name="locn" />
		<s:include value="geolocator.jsp" />							
	</div>
		