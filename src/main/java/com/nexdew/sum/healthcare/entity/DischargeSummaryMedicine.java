package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.model.request.DischargeSummaryMedicinesRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.hql.spi.id.cte.CteValuesListDeleteHandlerImpl;
import org.springframework.util.ObjectUtils;

import javax.persistence.*;
import java.util.UUID;

@Entity
@Data
@Builder
@Table(name = "discharge_summary_medicine", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class DischargeSummaryMedicine {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    private UUID id;


    @ManyToOne
    @JoinColumn(name = "discharge_summary_id")
    private DischargeSummary dischargeSummary;
    private String medicineId;

    @ManyToOne
    private ControlUnit dosage;

    @ManyToOne
    private ControlUnit when_;

    @ManyToOne
    private ControlUnit frequency;

    private String notes;

    private int days;
    private boolean status;

    public DischargeSummaryMedicine(DischargeSummaryMedicinesRequest dischargeSummaryMedicinesRequest) {

        this.days = dischargeSummaryMedicinesRequest.getDays();
        this.medicineId = dischargeSummaryMedicinesRequest.getMedicineId();
        this.status = Boolean.TRUE;
        this.dosage = !ObjectUtils.isEmpty(dischargeSummaryMedicinesRequest.getDosageId()) ? new ControlUnit(dischargeSummaryMedicinesRequest.getDosageId()) : null;
        this.when_ = !ObjectUtils.isEmpty(dischargeSummaryMedicinesRequest.getWhenId()) ? new ControlUnit(dischargeSummaryMedicinesRequest.getWhenId()) : null;
        this.frequency = !ObjectUtils.isEmpty(dischargeSummaryMedicinesRequest.getFrequencyId()) ? new ControlUnit(dischargeSummaryMedicinesRequest.getFrequencyId()) : null;
        this.notes = dischargeSummaryMedicinesRequest.getNotes();


    }


}
