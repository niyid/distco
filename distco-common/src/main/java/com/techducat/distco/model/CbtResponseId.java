package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

@Embeddable
public class CbtResponseId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8806269839599993241L;

	private Long enumerationAgentId;
	
	private Long questionId;
	
	private Long testId;
	
	public Long getEnumerationAgentId() {
		return enumerationAgentId;
	}

	public void setEnumerationAgentId(Long enumerationAgentId) {
		this.enumerationAgentId = enumerationAgentId;
	}

	public Long getQuestionId() {
		return questionId;
	}

	public void setQuestionId(Long testId) {
		this.questionId = testId;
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
		result = prime * result + ((questionId == null) ? 0 : questionId.hashCode());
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
		CbtResponseId other = (CbtResponseId) obj;
		if (enumerationAgentId == null) {
			if (other.enumerationAgentId != null)
				return false;
		} else if (!enumerationAgentId.equals(other.enumerationAgentId))
			return false;
		if (questionId == null) {
			if (other.questionId != null)
				return false;
		} else if (!questionId.equals(other.questionId))
			return false;
		if (testId == null) {
			if (other.testId != null)
				return false;
		} else if (!testId.equals(other.testId))
			return false;
		return true;
	}
}
