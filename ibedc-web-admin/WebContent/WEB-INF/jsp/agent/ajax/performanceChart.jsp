   <%@ include file="/common/taglibs.jsp"%>
   <sjc:chart id="chartPoints" title="Performance Trend" cssStyle="width: 600px; height: 400px;">
 
        <sjc:chartData
                label="Street Capture - District Averages"
                list="chartDataStreet"
        />
        
        <sjc:chartData
                label="Address Capture - District Averages"
                list="chartDataAddress"
        />
        
        <sjc:chartData
                label="Polygon Survey - District Averages"
                list="chartDataPolygon"
        />
               
        <sjc:chartData
                label="Customer Capture - District Averages"
                list="chartDataCustomer"
        />

    </sjc:chart>