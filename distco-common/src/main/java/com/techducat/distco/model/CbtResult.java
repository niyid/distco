package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class CbtResult implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5615372181676607527L;

	private CbtResultId id;
	
	private double testScore;
	
	private String questionIdSeries;
	
	private int currentQuestionIndex;
	
	private Date resultDate;
	
	private EnumerationAgent student;
	
	private Map<CbtQuestion, CbtResponse> questionAnswers;

	@EmbeddedId
	public CbtResultId getId() {
		return id;
	}

	public void setId(CbtResultId id) {
		this.id = id;
	}

	public double getTestScore() {
		return testScore;
	}

	public void setTestScore(double testScore) {
		this.testScore = testScore;
	}

	@Lob
	public String getQuestionIdSeries() {
		return questionIdSeries;
	}

	public void setQuestionIdSeries(String questionIdSeries) {
		this.questionIdSeries = questionIdSeries;
	}

	public int getCurrentQuestionIndex() {
		return currentQuestionIndex;
	}

	public void setCurrentQuestionIndex(int currentQuestionIndex) {
		this.currentQuestionIndex = currentQuestionIndex;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getResultDate() {
		return resultDate;
	}

	public void setResultDate(Date resultDate) {
		this.resultDate = resultDate;
	}

	@ManyToOne
	@JoinColumn(name = "enumerationAgentId", referencedColumnName = "id", insertable = false, updatable = false)
	public EnumerationAgent getStudent() {
		return student;
	}

	public void setStudent(EnumerationAgent student) {
		this.student = student;
	}

	@ManyToMany
	public Map<CbtQuestion, CbtResponse> getQuestionAnswers() {
		return questionAnswers;
	}

	public void setQuestionAnswers(Map<CbtQuestion, CbtResponse> questionAnswers) {
		this.questionAnswers = questionAnswers;
	}
	
}
