package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.DiscountAuthority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscountAuthorityDto {

    private String id ;
    private String authorityName;
    private String authorityId;
    private double limitPercentage;
    private double maxDiscount;

    public DiscountAuthorityDto(DiscountAuthority da){
        this.id = da.getId();
        if(da.getAuthority() != null){
            this.authorityName = da.getAuthority().getFirstName()+ " " + da.getAuthority().getLastName();
            this.authorityId = da.getAuthority().getId();
            this.limitPercentage = da.getLimitPercentage();
            this.maxDiscount = da.getMaximumAmount();
        }
    }


}
