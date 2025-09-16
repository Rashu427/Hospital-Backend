package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.ControlUnitEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateControlUnitRequest
{
	@NotNull(message = "Type cannot be null")
	private ControlUnitEnum type;
	@NotNull(message = "Value cannot be null")
	private String value;
	@NotNull(message = "Description  cannot be null")
	private String description;
	@NotNull(message = "Hospital id can not be null")
	private String hospitalId;
}
