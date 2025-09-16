package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "control_unit", schema = "organisation", uniqueConstraints = {@UniqueConstraint(columnNames = { "type", "value", "branch_branch_id", "status" }) })
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ControlUnit implements Serializable {

	@Id
	@Column(name = "control_unit_id")
	private String id;

	private String type;

	private String value;

	private String description;

	private boolean status;

	@Column(name = "created_at")
	private Date createdAt;

	@Column(name = "updated_at")
	private Date updatedAt;

	@ManyToOne
	private Branch branch;

	public ControlUnit(String id){
		this.id=id;
	}
}
