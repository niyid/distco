package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class GeoStreetAddressId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 839766685489295334L;
	
	
	private Integer addressNumber;
	
	private Character addressDuplicator;
	
	private Integer addressWing;
	
	private Integer addressFloor;
	
	private Character addressStair;
	
	private GeoStreetId geoStreetId;

	@Column(columnDefinition="NUMERIC(4,0)")
	public Integer getAddressNumber() {
		return addressNumber;
	}

	public void setAddressNumber(Integer addressNumber) {
		this.addressNumber = addressNumber;
	}

	@Column(columnDefinition="CHAR(2)")
	public Character getAddressDuplicator() {
		return addressDuplicator;
	}

	public void setAddressDuplicator(Character addressDuplicator) {
		this.addressDuplicator = addressDuplicator;
	}

	@Column(columnDefinition="NUMERIC(2,0)")
	public Integer getAddressWing() {
		return addressWing;
	}

	public void setAddressWing(Integer addressStairs) {
		this.addressWing = addressStairs;
	}

	@Column(columnDefinition="NUMERIC(2,0)")
	public Integer getAddressFloor() {
		return addressFloor;
	}

	public void setAddressFloor(Integer addressFloor) {
		this.addressFloor = addressFloor;
	}

	@Column(columnDefinition="CHAR(2)")
	public Character getAddressStair() {
		return addressStair;
	}

	public void setAddressStair(Character addressWing) {
		this.addressStair = addressWing;
	}

	public GeoStreetId getGeoStreetId() {
		return geoStreetId;
	}

	public void setGeoStreetId(GeoStreetId geoStreetId) {
		this.geoStreetId = geoStreetId;
	}

	@Override
	public String toString() {
		return String.format("%s %04d %2c %02d %2c %02d", 
				geoStreetId.toString(), 
				addressNumber,
				addressDuplicator,
				addressFloor,
				addressStair,
				addressWing) + geoStreetId.toString();
	}

	public String toShortString() {
		return String.format("%04d %2c %02d %2c %02d", 
				addressNumber,
				addressDuplicator,
				addressFloor,
				addressStair,
				addressWing);
	}
	
	public String toLongString() {
		StringBuilder s = new StringBuilder("Number ");
		s.append(addressNumber);
		if(addressDuplicator != '\0') {
			s.append(addressDuplicator);
		}
		if(addressStair != '\0') {
			s.append(", Stair ");
			s.append(addressStair);
		}
		if(addressFloor != 0) {
			s.append(", Floor ");
			s.append(addressFloor);
		}
		if(addressWing != 0) {
			s.append(", Wing ");
			s.append(addressWing);
		}
		
		return s.toString();
	}
}
