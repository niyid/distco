package com.vasworks.ibedc.struts.agent;

import java.util.Map;

import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

public class PerformanceChartAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4163566923583446611L;
	
	private Map<Integer, Double> chartDataStreet;
	
	private Map<Integer, Double> chartDataAddress;
	
	private Map<Integer, Double> chartDataCustomer;
	
	private Map<Integer, Double> chartDataPolygon;

	@Override
	public void prepare() {
		if(districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {
		chartDataStreet = agentService.fetchGraphData(districtId, CaptureType.STREET);
		
		chartDataAddress = agentService.fetchGraphData(districtId, CaptureType.ADDRESS);
		
		chartDataCustomer = agentService.fetchGraphData(districtId, CaptureType.CUSTOMER);
		
		chartDataPolygon = agentService.fetchGraphData(districtId, CaptureType.POLYGON);
		
		return SUCCESS;
	}

	public Map<Integer, Double> getChartDataStreet() {
		return chartDataStreet;
	}

	public Map<Integer, Double> getChartDataAddress() {
		return chartDataAddress;
	}

	public Map<Integer, Double> getChartDataCustomer() {
		return chartDataCustomer;
	}

	public Map<Integer, Double> getChartDataPolygon() {
		return chartDataPolygon;
	}
}
