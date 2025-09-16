package com.nexdew.sum.healthcare.model.dto;


import com.nexdew.sum.healthcare.entity.UserProfile;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class OrganisationStaffDto {

    private String id;
    private UserProfile personalDetail;
    private AddressDto address;
    private List<RoleDto> roleIds;
}
