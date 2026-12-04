package com.techducat.distco.model;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

@Entity
public class CbtResponse implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4245231610162430415L;

	private Long id;
	
	private List<CbtOption> answers;

	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@ManyToMany
	public List<CbtOption> getAnswers() {
		return answers;
	}

	public void setAnswers(List<CbtOption> answers) {
		this.answers = answers;
	}
}
