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
@Builder
@Table(name = "work_experience", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class WorkExperience {

	@Id
	@Column(name = "experience_id")
	private String id;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	private String experience;
	
	@Column(name="prev_org")
	private String previousOrganisation;

	private boolean status;

	@Column(name = "created_at")
	private Date createdAt;

	@Column(name = "updated_at")
	private Date updatedAt;

}
