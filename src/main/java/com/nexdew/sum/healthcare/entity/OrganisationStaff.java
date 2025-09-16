package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;


@Entity
@Data
@Table(name = "organisation_staff", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganisationStaff extends Auditable implements Serializable {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @OneToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile personalDetails;

    @OneToOne
    private Branch hospital;

    @OneToOne
    private Organisation organisation;

    private Boolean status;

}
