package com.nexdew.sum.healthcare.model.request;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NomalUserRequest {

    @NotNull(message = "Username cannot be null")
    @NotBlank
    private String username;

    @NotNull(message = "Fullname cannot be null")
    @NotBlank
    private String fullName;

    @NotNull(message = "Email cannot be null")
    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+$", message = "your email is not valid")
    private String email;

    @NotNull(message = "About cannot be null")
    @NotBlank
    private String about;

    @NotNull(message = "Country cannot be null")
    @NotBlank
    private String country;

    @NotNull(message = "Language cannot be null")
    @NotBlank
    private String lang;

    private String hospitalId;

    private String organisationId;

    private String mobileNumber;

    @NotBlank
    private List<String> rolesId;

}
