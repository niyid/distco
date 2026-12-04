package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class GeoLocalityId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 839766685489295334L;
	
	private Long localityId;
	
	private GeoDistrictId geoDistrictId;

	@Column(columnDefinition="NUMERIC(2,0)")
	public Long getLocalityId() {
		return localityId;
	}

	public void setLocalityId(Long localityId) {
		this.localityId = localityId;
	}

	public GeoDistrictId getGeoDistrictId() {
		return geoDistrictId;
	}

	public void setGeoDistrictId(GeoDistrictId geoDistrictId) {
		this.geoDistrictId = geoDistrictId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((localityId == null) ? 0 : localityId.hashCode());
		result = prime * result + ((geoDistrictId == null) ? 0 : geoDistrictId.hashCode());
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
		GeoLocalityId other = (GeoLocalityId) obj;
		if (localityId == null) {
			if (other.localityId != null)
				return false;
		} else if (!localityId.equals(other.localityId))
			return false;
		if (geoDistrictId == null) {
			if (other.geoDistrictId != null)
				return false;
		} else if (!geoDistrictId.equals(other.geoDistrictId))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return String.format("%02d %04d %02d", 
				geoDistrictId.getStateId(), 
				geoDistrictId.getDistrictId(),
				localityId);
	}
}
