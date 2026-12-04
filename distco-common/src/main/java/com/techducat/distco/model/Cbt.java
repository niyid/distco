package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import com.techducat.distco.model.CaptureSchedule.CaptureType;

@Entity
public class Cbt implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5299482965378696436L;

	private Long id;
	
	private Date validityDateStart;
	
	private Date validityDateEnd;
	
	private String description;
	
	private CaptureType captureType;

	private double maxScore = 0;
	
	private EnumerationAgent creator;
	
	private List<EnumerationAgent> students;

	private List<CbtQuestion> questions;
	
	private List<CbtResult> results;
	
	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getValidityDateStart() {
		return validityDateStart;
	}

	public void setValidityDateStart(Date validityDateStart) {
		this.validityDateStart = validityDateStart;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getValidityDateEnd() {
		return validityDateEnd;
	}

	public void setValidityDateEnd(Date validityDateEnd) {
		this.validityDateEnd = validityDateEnd;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public double getMaxScore() {
		return maxScore;
	}

	public void setMaxScore(double maxScore) {
		this.maxScore = maxScore;
	}
	
	@ManyToOne
	public EnumerationAgent getCreator() {
		return creator;
	}

	public void setCreator(EnumerationAgent creator) {
		this.creator = creator;
	}

	@ManyToMany
	public List<EnumerationAgent> getStudents() {
		return students;
	}

	public void setStudents(List<EnumerationAgent> students) {
		this.students = students;
	}

	@ManyToMany
	public List<CbtQuestion> getQuestions() {
		return questions;
	}

	public void setQuestions(List<CbtQuestion> questions) {
		this.questions = questions;
	}

	@ManyToMany
	@JoinColumn(name = "testId", referencedColumnName = "id")
	public List<CbtResult> getResults() {
		return results;
	}

	public void setResults(List<CbtResult> results) {
		this.results = results;
	}
}
