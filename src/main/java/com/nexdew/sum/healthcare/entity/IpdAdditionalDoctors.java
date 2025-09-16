package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name="ipd_additional_doctors",schema = "organisation")
public class IpdAdditionalDoctors extends  Auditable {


    @Id
    private  String id;
    private  String docId;
    private  boolean status;

    @ManyToOne
    @JoinColumn(name = "ipd_detail")
    private IpdDetail ipdDetail;


}
