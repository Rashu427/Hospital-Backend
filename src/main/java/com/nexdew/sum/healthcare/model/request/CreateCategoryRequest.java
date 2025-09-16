package com.nexdew.sum.healthcare.model.request;


import com.nexdew.sum.healthcare.constants.CategoryTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {

    private String catId;

    @NotNull(message = "Type cannot be null")
    private CategoryTypeEnum type;

    private String desc;

    @NotNull(message = "Code cannot be null")
    @NotBlank
    private String code;

}
