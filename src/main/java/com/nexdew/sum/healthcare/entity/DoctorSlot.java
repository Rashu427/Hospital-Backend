package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.WeekDay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;


@Entity
@Data
@Builder
@Table(name = "doctor_slot", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class DoctorSlot  extends Auditable implements Serializable {

    @Id
    @Column(name = "id")
    private String id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private Integer slotDuration;

    private WeekDay weekDay;

    private String timingStart;

    private String timingEnd;

    private String breakStart;

    private String breakEnd;

    private Boolean status;

    private Boolean isOffDay;

    @ManyToOne
    @JoinColumn(name="hospital_id")
    private Branch hospital;


}
