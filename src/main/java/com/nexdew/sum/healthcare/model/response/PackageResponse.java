package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Package;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class PackageResponse {

    private String id;

    private String name;
    private boolean chargesEditable;
    private boolean discountAvailable;
    private double amount;
    private Date createdDate;

    private List<PackageServiceResponse> packageServices;

    public PackageResponse(Package p) {
       this.id = p.getId();
       this.name = p.getName();
       this.chargesEditable = p.isChargesEditable();
       this.discountAvailable = p.isDiscountAvailable();
       this.amount = p.getAmount();
       this.createdDate = p.getCreatedDate();
    }
}
