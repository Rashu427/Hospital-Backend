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
@Table(name = "organisation_feature",schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationFeature {
	
	@Id
	private String id;
	
	@ManyToOne
	private Organisation organisation;
	
	@ManyToOne
	private Features feature;

	@ManyToOne
	private Module module;
	
	private boolean status;
	
	@Column(name = "created_at")
	private Date createdAt;

	@Column(name = "updated_at")
	private Date updatedAt;
	
}
