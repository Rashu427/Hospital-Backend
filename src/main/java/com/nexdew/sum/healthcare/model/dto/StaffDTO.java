package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.entity.OrganisationStaff;
import com.nexdew.sum.healthcare.entity.ReferredUser;
import com.nexdew.sum.healthcare.entity.UserProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffDTO {

    private String id;
    private String name;

    public StaffDTO(OrganisationStaff organisationStaff) {
        this.id = organisationStaff.getId();
        this.name = organisationStaff.getPersonalDetails().getFirstName() + " " +  organisationStaff.getPersonalDetails().getLastName();
    }

    public StaffDTO(ReferredUser referredUser) {
        this.id = referredUser.getId();
        this.name = referredUser.getName();
    }

    public StaffDTO(UserProfile userProfile) {
        this.id = userProfile.getId();
        this.name = userProfile.getFirstName() + " " +  userProfile.getLastName();
    }
}
