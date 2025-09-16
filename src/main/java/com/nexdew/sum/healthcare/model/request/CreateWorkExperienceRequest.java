package com.nexdew.sum.healthcare.model.request;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateWorkExperienceRequest {
	private String id;

	@NotNull(message = "experince cannot be null")
	private String experience;
	
	@NotNull(message = "Previous Organisation cannot be null")
	private String previousOrganisation;
	
}
