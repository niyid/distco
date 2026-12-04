package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

@Embeddable
public class CbtResultId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8806269839599993241L;

	private Long enumerationAgentId;
	
	private Long testId;

	public Long getEnumerationAgentId() {
		return enumerationAgentId;
	}

	public void setEnumerationAgentId(Long enumerationAgentId) {
		this.enumerationAgentId = enumerationAgentId;
	}

	public Long getTestId() {
		return testId;
	}

	public void setTestId(Long testId) {
		this.testId = testId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((enumerationAgentId == null) ? 0 : enumerationAgentId.hashCode());
		result = prime * result + ((testId == null) ? 0 : testId.hashCode());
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
		CbtResultId other = (CbtResultId) obj;
		if (enumerationAgentId == null) {
			if (other.enumerationAgentId != null)
				return false;
		} else if (!enumerationAgentId.equals(other.enumerationAgentId))
			return false;
		if (testId == null) {
			if (other.testId != null)
				return false;
		} else if (!testId.equals(other.testId))
			return false;
		return true;
	}
}
