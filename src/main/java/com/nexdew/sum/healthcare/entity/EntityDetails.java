package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.EntityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "entity_details",schema = "master")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id ;

    private String name;

    private String description;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    @Column(name = "created_by")
    private String createdBY;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "entity_type")
    private EntityType entityType;
    
    private Boolean status;

}
