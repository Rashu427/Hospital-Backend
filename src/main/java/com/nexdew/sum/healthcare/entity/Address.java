package com.nexdew.sum.healthcare.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@Table(name = "address", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Address extends Auditable {

	@Id
	private String id;

	@ManyToOne
	private UserProfile userProfile;

	@Column(name = "add_line")
	private String addressLine;

	private String landmark;


	@ManyToOne
	private  City city;

	private String zipcode;

	@ManyToOne
	private State state;

	@ManyToOne
	private Country country;

	private boolean status;

	private boolean foremost = false;

}
