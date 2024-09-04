package com.vasworks.ibedc.model;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.Transient;

import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;

@Entity
public class CbtQuestion implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8806269839599993241L;

	private Long id;
	
	private CaptureType captureType;
	
	private String testQuestion;
	
	private byte[] imageData;
	
	private List<CbtOption> options;
	
	private int questionIndex;

	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	@Lob
	public String getTestQuestion() {
		return testQuestion;
	}

	public void setTestQuestion(String testQuestion) {
		this.testQuestion = testQuestion;
	}
	
	@Lob
	@Column(length = 15000)
	@Basic(fetch = FetchType.LAZY)	
	public byte[] getImageData() {
		return imageData;
	}

	public void setImageData(byte[] imageData) {
		this.imageData = imageData;
	}

	@OneToMany(mappedBy = "testQuestion")
	public List<CbtOption> getOptions() {
		return options;
	}

	public void setOptions(List<CbtOption> options) {
		this.options = options;
	}

	@Transient
	public int getQuestionIndex() {
		return questionIndex;
	}

	public void setQuestionIndex(int questionIndex) {
		this.questionIndex = questionIndex;
	}
}
