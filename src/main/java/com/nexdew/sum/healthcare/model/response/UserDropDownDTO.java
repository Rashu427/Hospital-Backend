package com.nexdew.sum.healthcare.model.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDropDownDTO {

    private String userId;

    private String firstName;

    private String lastName;

    private String email;

    private String userPersonalDetailId;

    private String mobileNumber;

}
