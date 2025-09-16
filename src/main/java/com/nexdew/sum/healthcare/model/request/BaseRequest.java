package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseRequest extends FilterRequest {

	private String hospitalId;
	private String doctorId;
	private String organisationId;
	private boolean status;
	private String userId;
	private List<String> roleIds;
	private String mobileNumber;
	private String searchString;
	private String uhidNo;
}
