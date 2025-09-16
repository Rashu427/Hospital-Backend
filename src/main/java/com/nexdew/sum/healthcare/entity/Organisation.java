package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "organisation_details", schema = "organisation", uniqueConstraints = {
		@UniqueConstraint(columnNames = "owner_email") })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organisation extends Auditable implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5688075108831917438L;

	@Id
	@Column(name = "id")
	private String id;

	private String name;

	@Column(name = "description")
	private String desc;

	@Column(name = "owner_email")
	private String email;

	private String logo;

	private String prefix;

	private boolean status;

	public Organisation(String id) {
		super();
		this.id = id;
	}

}
