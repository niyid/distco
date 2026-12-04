package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

@Embeddable
public class CbtOptionId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8806269839599993241L;

	private Character testOption;
	
	private Long questionId;

	public Character getTestOption() {
		return testOption;
	}

	public void setTestOption(Character testOption) {
		this.testOption = testOption;
	}

	public Long getQuestionId() {
		return questionId;
	}

	public void setQuestionId(Long questionId) {
		this.questionId = questionId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((questionId == null) ? 0 : questionId.hashCode());
		result = prime * result + ((testOption == null) ? 0 : testOption.hashCode());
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
		CbtOptionId other = (CbtOptionId) obj;
		if (questionId == null) {
			if (other.questionId != null)
				return false;
		} else if (!questionId.equals(other.questionId))
			return false;
		if (testOption == null) {
			if (other.testOption != null)
				return false;
		} else if (!testOption.equals(other.testOption))
			return false;
		return true;
	}
}
