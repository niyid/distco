package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CaptureScheduleRates implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 181548843991968301L;
	
	private Integer id;

	private double averageCmpltnMinsCustomer;
	
	private double averageCmpltnMinsAddress;
	
	private double averageCmpltnMinsPolygon;

	private double averageCmpltnMinsStreet;
	
	private double averageAddrPerKm;
	
	private int agentPerHundredAddr;

	private double estimatedCmpltnMinsCustomer;
	
	private double estimatedCmpltnMinsAddress;
	
	private double estimatedCmpltnMinsPolygon;
	
	private double estimatedCmpltnMinsStreet;

	@Id
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public double getAverageCmpltnMinsCustomer() {
		return averageCmpltnMinsCustomer;
	}

	public void setAverageCmpltnMinsCustomer(double averageCmpltnMinsCustomer) {
		this.averageCmpltnMinsCustomer = averageCmpltnMinsCustomer;
	}

	public double getAverageCmpltnMinsAddress() {
		return averageCmpltnMinsAddress;
	}

	public void setAverageCmpltnMinsAddress(double averageCmpltnMinsAddress) {
		this.averageCmpltnMinsAddress = averageCmpltnMinsAddress;
	}

	public double getAverageCmpltnMinsStreet() {
		return averageCmpltnMinsStreet;
	}

	public void setAverageCmpltnMinsStreet(double averageCmpltnMinsStreet) {
		this.averageCmpltnMinsStreet = averageCmpltnMinsStreet;
	}

	// 20m = 1 plot; 1 plot = average 5 addresses on both sides = 10 addresses. 1km = 500 addresses
	// Assume round figure of 500 addresses.
	public double getAverageAddrPerKm() {
		return averageAddrPerKm;
	}

	public void setAverageAddrPerKm(double averageAddrPerKm) {
		this.averageAddrPerKm = averageAddrPerKm;
	}

	//This figure should be 1 agent per 100 addresses. Any number of addresses less than 100 can be
	//handled by one agent. Over 100 but less than 200 is 2 et cetera.
	public int getAgentPerHundredAddr() {
		return agentPerHundredAddr;
	}

	public void setAgentPerHundredAddr(int agentPerHundredAddr) {
		this.agentPerHundredAddr = agentPerHundredAddr;
	}

	public double getEstimatedCmpltnMinsCustomer() {
		return estimatedCmpltnMinsCustomer;
	}

	public void setEstimatedCmpltnMinsCustomer(double estimatedCmpltnMinsCustomer) {
		this.estimatedCmpltnMinsCustomer = estimatedCmpltnMinsCustomer;
	}

	public double getEstimatedCmpltnMinsAddress() {
		return estimatedCmpltnMinsAddress;
	}

	public void setEstimatedCmpltnMinsAddress(double estimatedCmpltnMinsAddress) {
		this.estimatedCmpltnMinsAddress = estimatedCmpltnMinsAddress;
	}

	public double getEstimatedCmpltnMinsStreet() {
		return estimatedCmpltnMinsStreet;
	}

	public void setEstimatedCmpltnMinsStreet(double estimatedCmpltnMinsStreet) {
		this.estimatedCmpltnMinsStreet = estimatedCmpltnMinsStreet;
	}

	public double getAverageCmpltnMinsPolygon() {
		return averageCmpltnMinsPolygon;
	}

	public void setAverageCmpltnMinsPolygon(double averageCmpltnMinsPolygon) {
		this.averageCmpltnMinsPolygon = averageCmpltnMinsPolygon;
	}

	public double getEstimatedCmpltnMinsPolygon() {
		return estimatedCmpltnMinsPolygon;
	}

	public void setEstimatedCmpltnMinsPolygon(double estimatedCmpltnMinsPolygon) {
		this.estimatedCmpltnMinsPolygon = estimatedCmpltnMinsPolygon;
	}
}
