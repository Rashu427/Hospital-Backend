package com.nexdew.sum.healthcare.model.request;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateHospitalRequest {
	private  String id;

	@NotNull(message = "hospital name must not be null")
	@NotBlank(message = "hospital name must not be blank")
	private String hospitalName;

	private String hospitalDesc;

	@NotNull(message = "hospital email must not be null")
	@NotBlank(message = "hospital email must not be blank")
	private String hospitalEmail;

	private String userId;

	@NotNull(message = "organisationId Name must not be null")
	@NotBlank(message = "organisationId Name must not be blank")
	private String organisationId;

	@NotNull(message = "mobile Number must not be null")
	@NotBlank(message = "mobileNumber must not be blank")
	private String mobileNumber;

	private List<String> moduleList;

	private String logo;

	private CreateAddressRequest addressDto;
}
