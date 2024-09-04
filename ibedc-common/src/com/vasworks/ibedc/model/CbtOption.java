package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;

@Entity
public class CbtOption implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8806269839599993241L;

	private CbtOptionId id;
	
	private String optionMessage;
	
	private boolean correctOption;
	
	private CbtQuestion testQuestion;

	@EmbeddedId
	public CbtOptionId getId() {
		return id;
	}

	public void setId(CbtOptionId id) {
		this.id = id;
	}

	@Lob
	public String getOptionMessage() {
		return optionMessage;
	}

	public void setOptionMessage(String optionMessage) {
		this.optionMessage = optionMessage;
	}

	public boolean isCorrectOption() {
		return correctOption;
	}

	public void setCorrectOption(boolean correctOption) {
		this.correctOption = correctOption;
	}

	@ManyToOne
	@JoinColumn(name = "questionId", referencedColumnName = "id", insertable = false, updatable = false)
	public CbtQuestion getTestQuestion() {
		return testQuestion;
	}

	public void setTestQuestion(CbtQuestion testQuestion) {
		this.testQuestion = testQuestion;
	}
	
}
