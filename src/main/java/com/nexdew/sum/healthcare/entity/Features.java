package com.nexdew.sum.healthcare.entity;

import com.launchdarkly.shaded.org.checkerframework.common.aliasing.qual.Unique;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "features",schema = "master")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Features implements Serializable {

    @Id
    private String featureId;

    @Unique
    private String name;

    private String description;

    @ManyToOne
    @JoinColumn(name = "module_id")
    private Module module;

    private boolean status;

    private String logo;
    
    public Features(String id) {
    	this.featureId = id;
    }
}
