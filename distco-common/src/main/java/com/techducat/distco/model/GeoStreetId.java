package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class GeoStreetId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 839766685489295334L;
	
	private Long streetId;
	
	private GeoCommunityId geoCommunityId;

	@Column(columnDefinition="NUMERIC(4,0)")
	public Long getStreetId() {
		return streetId;
	}

	public void setStreetId(Long streetId) {
		this.streetId = streetId;
	}

	public GeoCommunityId getGeoCommunityId() {
		return geoCommunityId;
	}

	public void setGeoCommunityId(GeoCommunityId geoCommunityId) {
		this.geoCommunityId = geoCommunityId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((streetId == null) ? 0 : streetId.hashCode());
		result = prime * result + ((geoCommunityId == null) ? 0 : geoCommunityId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		GeoStreetId other = (GeoStreetId) obj;
		if (streetId == null) {
			if (other.streetId != null)
				return false;
		} else if (!streetId.equals(other.streetId))
			return false;
		if (geoCommunityId == null) {
			if (other.geoCommunityId != null)
				return false;
		} else if (!geoCommunityId.equals(other.geoCommunityId))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return String.format("%02d %04d %02d %02d %04d", 
				geoCommunityId.getGeoLocalityId().getGeoDistrictId().getStateId(), 
				geoCommunityId.getGeoLocalityId().getGeoDistrictId().getDistrictId(),
				geoCommunityId.getGeoLocalityId().getLocalityId(),
				geoCommunityId.getCommunityId(),
				streetId);
	}
}
