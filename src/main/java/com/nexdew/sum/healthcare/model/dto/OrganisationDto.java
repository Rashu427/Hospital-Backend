package com.nexdew.sum.healthcare.model.dto;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrganisationDto implements Serializable {
    private String id;
    private String name;
    private String email;
    private String logo;
}
