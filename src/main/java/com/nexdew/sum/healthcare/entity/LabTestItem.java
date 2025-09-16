package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "lab_test_items", schema = "organisation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabTestItem extends Auditable {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "lab_item_id")
    private LabItem labItem;

    @ManyToOne
    @JoinColumn(name = "lab_test_id")
    private LabTest labTest;

    @Column(name = "display_order")
    private Integer order;

    private boolean status;
}
