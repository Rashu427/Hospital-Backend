package com.nexdew.sum.healthcare.entity;


import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name="roles_permission", schema="organisation")
public class RolesPermission {
	
	   @Id
	   private String id;
	   
	   @ManyToOne
	   @JoinColumn(name="role_id")
	   private Roles role;
	   
	   @ManyToOne
	   private OrganisationFeaturePermission organisationFeaturePermission;
	   
	   private boolean status;
}
