package com.nexdew.sum.healthcare.entity;

import java.util.Date;

import javax.persistence.*;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "organisation_module", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationModule {

	@Id
	private String id;

	@ManyToOne
	private Organisation organisation;

	@ManyToOne
	private Module module;

	private boolean status;

	@Column(name = "created_at")
	private Date createdAt;

	@Column(name = "updated_at")
	private Date updatedAt;

}
