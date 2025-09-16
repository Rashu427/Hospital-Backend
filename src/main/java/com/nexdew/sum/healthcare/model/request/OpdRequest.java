package com.nexdew.sum.healthcare.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OpdRequest {

    private String id;

    private String patientId;

    @Pattern(message="Aadhar no. should have 12 digit", regexp="^(\\s*|\\d{12})$")
    private String aadharCard;

    @NotNull(message = "Enter a Salutation/Title")
    private String salutation;

    @NotNull(message = "First Name shouldn't be null")
    private String firstName;

    private String lastName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Enter a valid Date of Birth.")
    private Date dob;

    @NotNull(message = "Enter a valid Gender.")
    private Gender gender;

    @NotNull(message = "Marital Status shouldn't be null.")
    private MaritalStatus maritalStatus;

    @NotNull(message = "Enter the Father/Spouse Name.")
    private String fatherOrSpouseName;

    private String avatar;

    @Pattern(regexp = "^$|^[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+$", message = "Your email is not valid.")
    private String email;

    @NotNull(message = "Enter a valid mobile number")
    private String mobileNumber;

    private Double weight;

    private String weightUnit;

    private String preExistingDisease;

    private String addressLine1;

    private String landmark;

    private String city;

    private String state;

    private String country;

    private String zipCode;

    @NotNull(message = "Enter a valid Registration Date Time.")
    private Date registrationDateAndTime;

    @NotNull(message = "Choose a valid Category.")
    private String category;

    private String bankCash;

    private String paymentRefNo;

    @NotNull(message = "Doctor shouldn't be null")
    private String doctor;

    private String referredBy;

    @NotNull(message = "Enter a valid Hospital Id.")
    @NotBlank(message = "Enter a valid hospital id")
    private String hospitalId;

    @NotNull(message = "Enter a valid Organisation Id.")
    private String organisationId;

    @NotNull(message = "Receipt Mode shouldn't be null")
    private String receiptMode;

    private boolean status = true;

    private String image;

    @NotNull(message = "Select a valid OPD type.")
    private String opdType;

    @NotNull(message = "Enter a valid total amount.")
    private double registrationAmount;
    @NotNull(message = "Enter a valid final  amount.")
    private double finalAmount;

    @NotNull(message = "Enter a valid total amount")
    private List<PaymentDto> paymentInfo;

    private String sequenceNumber;

    private String userId;

    private String discountAuthorityId;

    private double discount;

    private String appointmentId;

    private CreateAddressRequest address;

}
