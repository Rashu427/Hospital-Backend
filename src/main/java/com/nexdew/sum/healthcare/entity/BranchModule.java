package com.nexdew.sum.healthcare.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "branch_module", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchModule {

	@Id
	private String id;

	@ManyToOne
	@JoinColumn(name="branch_id")
	private Branch branch;

	@ManyToOne
	private OrganisationModule module;

	private boolean status;

	@Column(name = "created_at")
	private Date createdAt;

	@Column(name = "updated_at")
	private Date updatedAt;

}
