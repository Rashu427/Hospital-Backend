package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Patient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientDropdownResponse {

    private String id;

    private String firstName;

    private String avatar;

    private String lastName;

    private String userProfileId;

    private String uhid;

    public PatientDropdownResponse(Patient p){
        this.id=p.getId();
        if(p.getPersonalDetails()!=null){
            this.firstName=p.getPersonalDetails().getFirstName();
            this.lastName=p.getPersonalDetails().getLastName();
            this.userProfileId=p.getPersonalDetails().getId();
            this.avatar=p.getPersonalDetails().getAvatar();
        }
        this.uhid=p.getUhid();
    }


}
