package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@Table(name = "ipdOtherBillDetails", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IpdOtherBillDetails {
    @Id
    private String id;
    private String serialNo;

    private Date date;

    private String code;

    private String particulars;
}
