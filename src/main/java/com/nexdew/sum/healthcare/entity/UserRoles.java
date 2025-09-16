package com.nexdew.sum.healthcare.entity;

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
@Table(name="user_roles",schema="organisation")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserRoles {

	@Id
	@Column(name="id")
	private String id;
	
	@ManyToOne
	@JoinColumn(name="user_id")
	private User user;
	
	@ManyToOne
	@JoinColumn(name="role_id")
	private Roles role;
	
	
	private boolean status;
	
}
