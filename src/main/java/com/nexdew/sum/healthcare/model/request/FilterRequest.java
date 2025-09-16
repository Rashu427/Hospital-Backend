package com.nexdew.sum.healthcare.model.request;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilterRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
	private String startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
	private String endDate;

    private String sortField;

    private String sortDirection;

    private Integer pageNumber;

    private Integer pageSize;
    
    private String searchString;

}
