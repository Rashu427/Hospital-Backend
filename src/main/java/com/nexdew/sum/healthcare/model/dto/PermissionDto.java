package com.nexdew.sum.healthcare.model.dto;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PermissionDto implements Serializable {
    private String id;
    private String name;
    private String featureId;
    private String type;
    private String description;
    private String identifier;
}
