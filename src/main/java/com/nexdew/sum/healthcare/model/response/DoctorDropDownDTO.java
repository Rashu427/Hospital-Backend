package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Doctor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorDropDownDTO {

    private String id;

    private String name;

    private String avatar;

    private ControlUnit department;

    private ControlUnit designation;

    private String email;

    public DoctorDropDownDTO(Doctor d) {
        this.id = d.getId();
        this.name = d.getPersonalDetail().getFirstName() + (ObjectUtils.isEmpty(d.getPersonalDetail().getLastName()) ? "" : " " + d.getPersonalDetail().getLastName());
        this.avatar = d.getPersonalDetail().getAvatar();
        this.department = d.getDepartment();
        this.designation = d.getDesignation();
        this.email = d.getPersonalDetail().getEmail();
    }

}
