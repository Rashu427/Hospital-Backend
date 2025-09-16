package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.MedicineMaster;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineResponse {

    private String Id;
    private String medicineName;
    private String composition;
    private boolean status;

    public MedicineResponse(MedicineMaster medicineMaster)
    {
        this.Id= String.valueOf(medicineMaster.getId());
        this.medicineName=medicineMaster.getMedicineName();
        this.composition=medicineMaster.getComposition();
        this.status=medicineMaster.isStatus();
    }


}
