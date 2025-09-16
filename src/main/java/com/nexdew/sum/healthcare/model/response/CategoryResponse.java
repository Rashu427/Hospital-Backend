package com.nexdew.sum.healthcare.model.response;


import com.nexdew.sum.healthcare.constants.CategoryTypeEnum;
import com.nexdew.sum.healthcare.model.request.FilterRequest;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse extends FilterRequest {
	private String categoryId;
    private CategoryTypeEnum type;
    private String desc;
    private String code;
    private String regCharges;
    private String opdDiscountPer;
    private String ipdDiscountPer;
    private String pathalogyDiscountPer;
    private String radioLogyDiscountPer;
    private String discountAuthority;
    private String discount;
}
