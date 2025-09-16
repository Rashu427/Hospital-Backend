package com.nexdew.sum.healthcare.model.request;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateQualificationRequest {

	private  String id;

	@NotNull(message = "bachelor cannot be null")
	private String bachelor;
	
	private String masters;
	
	@NotNull(message = "completion Year cannot be null")
	private String completionYear;
	
	@NotNull(message = "University  cannot be null")
	private String university;
	
}
