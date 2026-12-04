package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class GeoCommunityId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 839766685489295334L;
	
	private Long communityId;
	
	private GeoLocalityId geoLocalityId;

	@Column(columnDefinition="NUMERIC(2,0)")
	public Long getCommunityId() {
		return communityId;
	}

	public void setCommunityId(Long communityId) {
		this.communityId = communityId;
	}

	public GeoLocalityId getGeoLocalityId() {
		return geoLocalityId;
	}

	public void setGeoLocalityId(GeoLocalityId geoLocalityId) {
		this.geoLocalityId = geoLocalityId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((communityId == null) ? 0 : communityId.hashCode());
		result = prime * result + ((geoLocalityId == null) ? 0 : geoLocalityId.hashCode());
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
		GeoCommunityId other = (GeoCommunityId) obj;
		if (communityId == null) {
			if (other.communityId != null)
				return false;
		} else if (!communityId.equals(other.communityId))
			return false;
		if (geoLocalityId == null) {
			if (other.geoLocalityId != null)
				return false;
		} else if (!geoLocalityId.equals(other.geoLocalityId))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return String.format("%02d %04d %02d %02d", 
				geoLocalityId.getGeoDistrictId().getStateId(), 
				geoLocalityId.getGeoDistrictId().getDistrictId(),
				geoLocalityId.getLocalityId(),
				communityId);
	}
}
