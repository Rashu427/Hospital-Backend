package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name="ipd_care_taker_details", schema="organisation")
public class IpdCareTakerDetail extends Auditable{

    @Id
    private String id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "relation")
    private ControlUnit relation;

    private String mobile;

    private String address;

    private boolean status;

    @ManyToOne
    private IpdDetail ipdDetail;

}
