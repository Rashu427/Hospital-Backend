package com.nexdew.sum.healthcare.constants;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ErrorMessage {
   
	private Integer statusCode;
	private Date timeStamp;
	private String message;
	private String description;
}
