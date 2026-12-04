package com.techducat.distco.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import com.techducat.util.CompositeId;

@Embeddable
public class CaptureId implements Serializable, CompositeId {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6505138225064945890L;
	
	private Date regDate;
	
	private Long regUserId;
	
	@Temporal(TemporalType.TIMESTAMP)
	public Date getRegDate() {
		return regDate;
	}

	public void setRegDate(Date regDate) {
		this.regDate = regDate;
	}

	public Long getRegUserId() {
		return regUserId;
	}

	public void setRegUserId(Long regUserId) {
		this.regUserId = regUserId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((regDate == null) ? 0 : regDate.hashCode());
		result = prime * result + ((regUserId == null) ? 0 : regUserId.hashCode());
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
		CaptureId other = (CaptureId) obj;
		if (regDate == null) {
			if (other.regDate != null)
				return false;
		} else if (!regDate.equals(other.regDate))
			return false;
		if (regUserId == null) {
			if (other.regUserId != null)
				return false;
		} else if (!regUserId.equals(other.regUserId))
			return false;
		return true;
	}
	
	@Override
	public String toString() {
		StringBuilder b = new StringBuilder();
		b.append(getClass().getName());
		b.append("__regDate;");
		b.append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(regDate));
		b.append("__regUserId;");
		b.append(regUserId);
		
		return b.toString();
	}	
}
