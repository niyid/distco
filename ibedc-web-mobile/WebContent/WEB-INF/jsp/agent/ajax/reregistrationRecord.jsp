	<div>
			<s:hidden name="accountId" />
			<s:hidden id="addressId" name="addressId" />
		
			<fieldset form="customerSurveyForm" name="briefIntroduction" id="briefIntroduction">
				
				<legend><h1>Your Brief Introduction</h1></legend>
				
				<sjm:textfield name="addressRegistration.meterNumber" label="Customer Account Number" />
				
				<sjm:textfield name="personOnBillName" label="Name on Bill" required="true" />
				<sjm:textfield name="personOnBillId" label="Person on Bill ID" required="true" />
				<sjm:textfield name="occupierName" label="Name of Occupier" required="true" />
				<sjm:textfield name="occupierId" label="Occupier ID" required="true" />
				<sjm:textfield name="premiseOwnerName" label="Owner of Premise" required="true" />
				<sjm:textfield name="premiseOwnerId" label="Owner of Premise ID" required="true" />
										
				<sjm:textfield name="addressRegistration.averageDailyHourSupply" label="Average daily hours of supply" />
				
				<sjm:select
					name="mostRequiredTime"
					list="#{'SIX_AM_TO_TEN_AM':'06:00am - 10:00am','TEN_AM_TO_FIVE_PM':'10:00am - 05:00pm','FIVE_PM_TO_TEN_PM':'05:00pm - 10:00pm','TEN_PM_TO_SIX_AM':'10:00pm - 06:00am'}" 
					label="Most required time slots" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>
				
				<sjm:checkboxlist name="supplyUsage" 
					list="#{'RESIDENTIAL':'Residential','SHOP':'Shop','EATERY':'Eatery','BANK':'Bank','HOTEL':'Hotel','SCHOOL':'School','OFFICE':'Office','RELIGIOUS_EST':'Religious Establishment'}" 
					label="Electricity supply use">
				</sjm:checkboxlist>

				<sjm:textfield name="addressRegistration.electUseOther" label="Other uses" />
				
				<sjm:textfield name="addressRegistration.applianceCountBulbs" label="Number of Bulbs" />
				
				<sjm:textfield name="addressRegistration.applianceCountMixers" label="Number of Mixers/Grinders" />
				
				<sjm:textfield name="addressRegistration.applianceCountWaterHeaters" label="Number of Water Heaters" />
				
				<sjm:textfield name="addressRegistration.applianceCountFans" label="Number of Fans" />
				
				<sjm:textfield name="addressRegistration.applianceCountElectricCookers" label="Number of Electric Cookers" />
				
				<sjm:textfield name="addressRegistration.applianceCountAirConditioners" label="Number of Air Conditioners" />
				
				<sjm:textfield name="addressRegistration.applianceCountRefrigerators" label="Number of Refrigerators" />
				
				<sjm:textfield name="addressRegistration.applianceCountTelevisions" label="Number of Televisions" />
				
				<sjm:textfield name="addressRegistration.applianceCountPressingIrons" label="Number of Pressing Irons" />
				
				<sjm:textfield name="addressRegistration.applianceCountMicrowaveOvens" label="Number of Microwave Ovens" />
				
				<sjm:textfield name="addressRegistration.applianceCountOthers" label="Other Appliances" />
									
			</fieldset>
			
			<fieldset form="customerSurveyForm" name="serviceExpectations" id="serviceExpectations">
				
				<legend><h1>Your Service expectations</h1></legend>
						
				<sjm:checkboxlist name="billRecvOptions" list="#{'Delivery to House':'Delivery to House','Delivery by Mail':'Delivery by Mail','Delivery by SMS':'Delivery by SMS','Through Website':'Through Website'}" 
					label="Options for receiving bills">
				</sjm:checkboxlist>		
						
				<sjm:checkboxlist name="billPayOptions" list="#{'Cash at IBEDC office':'Cash at IBEDC office','Cash deposit at nearest bank':'Cash deposit at nearest bank','Cheque':'Cheque','Point of Sales Terminal (POS)':'Point of Sales Terminal (POS)','Debit card/ATM':'Debit card/ATM','Online Payment':'Online Payment'}" 
					label="Mode of bill payment">
				</sjm:checkboxlist>	
				
				<sjm:select 
					list="#{'GTBank':'GTBank','FCMB':'FCMB','Access Bank':'Access Bank','UBA':'UBA','Fidelity Bank':'Fidelity Bank','EcoBank':'EcoBank'}" 
					label="Nearest bank branch" 
					emptyOption="false" 			
					headerKey=""
					headerValue="----------Select-----------">
				</sjm:select>				
			</fieldset>
			
			<fieldset form="customerSurveyForm" name="misc" id="misc">
				<sjm:textarea name="addressRegistration.existingIssues" label="Existing issues/complaints" rows="5" cols="100"></sjm:textarea>
				
				<sjm:textarea name="addressRegistration.suggestions" label="Service improvement suggestions" rows="5" cols="100"></sjm:textarea>
				
				<label for="upload">Passport Photo:</label>
				<input name="upload" type="file" id="upload" />
			</fieldset>
	</div>	