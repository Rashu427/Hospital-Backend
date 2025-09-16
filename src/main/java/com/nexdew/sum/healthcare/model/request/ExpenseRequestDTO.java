package com.nexdew.sum.healthcare.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class ExpenseRequestDTO {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String endDate;


    @NotBlank
    private String hospitalId;

    private String approvedBy;

    private Integer pageNumber;

    private Integer pageSize;

    private String sortField;

    private String sortDirection;

}
