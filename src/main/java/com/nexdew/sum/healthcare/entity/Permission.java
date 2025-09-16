package com.nexdew.sum.healthcare.entity;

import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@Table(name = "permissions", schema = "master")
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Permission implements Serializable {

	@Id
	@Column(name = "permission_id")
	private String id;

	private String name;

	private String description;

	private boolean status;

	@ManyToOne
	@JoinColumn(name="feature_id")
	private Features feature;

	private String identifier;

	
	public Permission(String id) {
		this.id = id;
	}
}
