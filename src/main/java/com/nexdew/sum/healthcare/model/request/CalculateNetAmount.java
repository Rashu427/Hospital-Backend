package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.entity.DiscountAuthority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalculateNetAmount {

    private  int qty;
    private  double charges;
    private  double amount;
    private  double netAmount;
    private  double discount;

    private DiscountAuthority discountAuthority;

    public CalculateNetAmount(Integer quantity, Double charges, Double discount, DiscountAuthority discountAuthority) {
        this.qty = quantity;
        this.charges = charges;
        this.discount = discount;
        this.discountAuthority = discountAuthority;

        this.calculate();
    }

    public void  calculate() {
        this.amount = qty * charges;

        if (this.discountAuthority != null && this.discount > this.discountAuthority.getMaximumAmount()) {
            this.discount = this.discountAuthority.getMaximumAmount();
        } else {
            this.discount = this.discountAuthority != null ? this.discount : Double.valueOf(0);
        }

        if(this.discount > this.amount) {
            this.discount = this.netAmount;
            this.netAmount = 0;
        } else {
            this.netAmount = this.amount - this.discount;
        }
    }

}
