package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "organisation_feature_permission", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Slf4j
public class OrganisationFeaturePermission extends Auditable implements Serializable {

    private static final long serialVersionUID = 5688075108831917438L;

    @Id
    private String id;

    @ManyToOne
    private Features features;

    @ManyToOne
    private Permission permission;

    @ManyToOne
    private Organisation organisation;

    private String identifier;


}
