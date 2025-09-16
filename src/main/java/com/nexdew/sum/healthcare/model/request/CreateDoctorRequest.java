package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateDoctorRequest {

	@NotNull(message = "Name cannot be null")
	@NotBlank
	private String firstName;

	private String lastName;
	@Pattern(message="Aadhar no. should have 12 digit", regexp="^(\\s*|\\d{12})$")
	private String aadharCard;

	private String salutation;

	@NotNull(message = "Marital Status cannot be null")
	private MaritalStatus maritalStatus;

	@NotNull(message = "Father/Spouse name cannot be null")
	private String fatherOrSpouseName;

	@NotNull(message = "DateOfBirth cannot be null")
	private Date dob;

	@NotNull(message = "Phone number cannot be null")
	private String mobileNumber;
	
	private CreateAddressRequest address;

	private List<CreateQualificationRequest> qualification;

	private List<CreateWorkExperienceRequest> workExperience;

	@NotNull(message = "Department cannot be null")
	private String department;

	@NotNull(message = "Designation cannot be null")
	private String designation;

	@NotNull(message = "OPD number cannot be null")
	private String opdNumber;

	@NotNull()
	private Integer opdDuration;

	@NotNull(message = "email cannot be null")
	@Pattern(regexp = "^[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+$", message = "your email is not valid")
	private String email;

	@NotNull(message = "Department list cannot be null")
	private List<String> departmentList;

	@NotNull(message = "Gender cannot be null")
	private Gender gender;

	private String organisationId;
	
	private String hospitalId;

	private String avatar;
	
}
