package com.nexdew.sum.healthcare.entity;

import java.io.Serializable;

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
@Table(name="roles",schema="organisation")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Roles implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	private String id;
		
	@ManyToOne
	@JoinColumn(name="organisation_id")
	private Organisation organisation;
	
	@ManyToOne
	@JoinColumn(name="branch_id")
	private Branch branch;
	
	private String name;
	
	@Column(name="description")
	private String desc;
	
	private boolean status;
}
