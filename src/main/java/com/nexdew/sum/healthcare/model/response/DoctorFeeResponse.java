package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.DoctorFee;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorFeeResponse {

    private String id;
    private String opdTypeId;
    private String categoryId;
    private String doctorId;
    private Double fee;

    public DoctorFeeResponse(DoctorFee doctorFee) {
        this.id = doctorFee.getId();
        this.opdTypeId = doctorFee.getOpdType().getId();
        this.categoryId = doctorFee.getCategory().getId();
        this.doctorId = doctorFee.getDoctor().getId();
        this.fee = doctorFee.getFees();
    }
}
