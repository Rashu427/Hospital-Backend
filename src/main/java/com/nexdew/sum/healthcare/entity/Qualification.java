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
@Table(name = "qualification", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Qualification {

	@Id
	@Column(name = "qualification_id")
	private String id;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	private String bachelor;
	
	private String masters;
	
	private String completionYear;
	
	private String university;

	private boolean status;

	@Column(name = "created_at")
	private Date createdAt;

	@Column(name = "updated_at")
	private Date updatedAt;

}
