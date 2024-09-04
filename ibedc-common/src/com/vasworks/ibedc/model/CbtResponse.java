package com.vasworks.ibedc.model;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;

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
