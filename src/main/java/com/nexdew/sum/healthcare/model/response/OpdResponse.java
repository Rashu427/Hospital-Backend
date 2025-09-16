package com.nexdew.sum.healthcare.model.response;


import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpdResponse {

 private String id;

 private String bankCash;

 private String category;

 private DoctorDropDownDTO doctor;

 private String opdType;

 private String paymentRefNo;

 private String preExistingDisease;

 private Double registrationAmount;

 private Date registrationDateAndTime;

 private Double weight;

 private String weightUnit;

 private StaffDTO referredBy;

 private Date expiredAt;

}
