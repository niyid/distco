package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class BillRecvOption implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 188419145604564951L;

	private Long id;
	
	private String description;
	
	private AddressRegistration addressRegistration;

	
	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@ManyToOne
	public AddressRegistration getAddressRegistration() {
		return addressRegistration;
	}

	public void setAddressRegistration(AddressRegistration addressRegistration) {
		this.addressRegistration = addressRegistration;
	}
}
