package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "modules",schema = "master")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Module implements Serializable {
    @Id
    private String moduleId;

    private String name;

    private String description;

    private boolean status;

    @Enumerated(EnumType.STRING)
    private ModuleType type;

    private Double price;

    private String icon;
    public Module(String id) {
    	this.moduleId= id;
    }
}
