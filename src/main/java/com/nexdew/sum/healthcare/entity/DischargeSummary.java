package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.DischargeSummaryType;
import com.nexdew.sum.healthcare.constants.OrderType;
import com.nexdew.sum.healthcare.model.request.DischargeSummaryRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;


@Entity
@Data
@Builder
@Table(name = "discharge_summary", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class DischargeSummary extends Auditable implements Serializable {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    private UUID id;

    @Column(name = "summary_type")
    @Enumerated(EnumType.STRING)
    private DischargeSummaryType summaryType;

    private String weightOnAdmission;
    private String weightOnDischarge;
    private String chiefComplaints;
    private String presentHistory;
    private String obstetricalHistory;
    private String familyHistory;
    private String drugHistory;
    private String allergy;
    private String medicalPastHistory;
    private String surgicalPastHistory;
    private String generalCondition;
    private String bloodPressure;
    private String pulse;
    private String respRate;
    private String temperature;
    private String cns;
    private String cvs;
    private String chest;
    private String operativeFindings;
    private String significantFindings;
    private String procedures;
    private String investigations;
    private String courseInHospital;
    private String conditionAtDischarge;
    private String adviceOnDischarge;
    private String diet;
    private String physicalActivity;
    private String followUp;
    private String emergencyContactNo;
    private String whenToObtainUrgentCare;
    private Date followUpDate;
    @ManyToOne
    private ControlUnit diagnosis;
    @ManyToOne
    private Doctor doctor;
    @OneToOne
    private IpdDetail ipdDetails;


    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    private boolean status;


    public DischargeSummary(DischargeSummaryRequest dischargeSummaryRequest) {

        this.summaryType = dischargeSummaryRequest.getSummaryType();
        this.weightOnAdmission = dischargeSummaryRequest.getWeightOnAdmission();
        this.weightOnDischarge = dischargeSummaryRequest.getWeightOnDischarge();
        this.chiefComplaints = dischargeSummaryRequest.getChiefComplaints();
        this.presentHistory = dischargeSummaryRequest.getPresentHistory();
        this.obstetricalHistory = dischargeSummaryRequest.getObstetricalHistory();
        this.familyHistory = dischargeSummaryRequest.getFamilyHistory();
        this.drugHistory = dischargeSummaryRequest.getDrugHistory();
        this.allergy = dischargeSummaryRequest.getAllergy();
        this.medicalPastHistory = dischargeSummaryRequest.getMedicalPastHistory();
        this.surgicalPastHistory = dischargeSummaryRequest.getSurgicalPastHistory();
        this.generalCondition = dischargeSummaryRequest.getGeneralCondition();
        this.bloodPressure = dischargeSummaryRequest.getBloodPressure();
        this.pulse = dischargeSummaryRequest.getPulse();
        this.respRate = dischargeSummaryRequest.getRespRate();
        this.temperature = dischargeSummaryRequest.getTemperature();
        this.cns = dischargeSummaryRequest.getCns();
        this.cvs = dischargeSummaryRequest.getCvs();
        this.chest = dischargeSummaryRequest.getChest();
        this.operativeFindings = dischargeSummaryRequest.getOperativeFindings();
        this.significantFindings = dischargeSummaryRequest.getSignificantFindings();
        this.procedures = dischargeSummaryRequest.getProcedures();
        this.investigations = dischargeSummaryRequest.getInvestigations();
        this.courseInHospital = dischargeSummaryRequest.getCourseInHospital();
        this.conditionAtDischarge = dischargeSummaryRequest.getConditionAtDischarge();
        this.adviceOnDischarge = dischargeSummaryRequest.getAdviceOnDischarge();
        this.diet = dischargeSummaryRequest.getDiet();
        this.physicalActivity = dischargeSummaryRequest.getPhysicalActivity();
        this.followUp = dischargeSummaryRequest.getFollowUp();
        this.emergencyContactNo = dischargeSummaryRequest.getEmergencyContactNo();
        this.whenToObtainUrgentCare = dischargeSummaryRequest.getWhenToObtainUrgentCare();
        this.followUpDate = dischargeSummaryRequest.getFollowUpDate();
        this.diagnosis = dischargeSummaryRequest.getDiagnosis();
        this.hospital = dischargeSummaryRequest.getHospitalId() != null ? new Branch(dischargeSummaryRequest.getHospitalId()) : null;
        this.doctor = dischargeSummaryRequest.getDoctorId() != null ? new Doctor(dischargeSummaryRequest.getDoctorId()) : null;
        this.ipdDetails = dischargeSummaryRequest.getIpdDetailId() != null ? new IpdDetail(dischargeSummaryRequest.getIpdDetailId()) : null;
        this.status=Boolean.TRUE;
    }


    public DischargeSummary(UUID id) {
        this.id = id;
    }
}
