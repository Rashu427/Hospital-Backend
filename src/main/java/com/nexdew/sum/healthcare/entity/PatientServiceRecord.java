package com.nexdew.sum.healthcare.entity;
import com.nexdew.sum.healthcare.constants.PatientServiceMode;
import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.constants.ServiceStatus;
import com.nexdew.sum.healthcare.model.request.PatientServiceDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "patient_service", schema = "organisation")
public class PatientServiceRecord extends Auditable {

    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "start_date")
    private Date startDate;

    @Column(name = "end_date")
    private Date endDate;

    @ManyToOne
    @JoinColumn(name = "ipd_detail")
    private IpdDetail ipdDetail;

    @ManyToOne()
    @JoinColumn(name = "opd_detail")
    private Opd opd;

    @ManyToOne
    @JoinColumn(name = "patient_detail")
    private  Patient patient;

    private Integer frequency;

    public  Integer qty;

    private  double charges;

    private double amount;

    private double discount;

    private double netAmount;

    private Boolean defaultService;

    private Boolean status;

    private  String packageId;

    private String procedureName;

    @Column(name="patient_service_type")
    @Enumerated(EnumType.STRING)
    private PatientServiceType patientServiceType;

    @Column(name="patient_service_mode")
    @Enumerated(EnumType.STRING)
    private PatientServiceMode patientServiceMode;

    @ManyToOne
    private ControlUnit department;

    @ManyToOne
    @JoinColumn(name="discount_authority_type")
    private DiscountAuthority discountAuthority;

    @ManyToOne
    private Doctor doctor;
    @Column(name = "service_status")
    @Enumerated(EnumType.STRING)
    private ServiceStatus serviceStatus;

    @ManyToOne
    @JoinColumn(name="hospital_id")
    private Branch hospital;

    @ManyToOne
    @JoinColumn(name="organisation_id")
    private Organisation organisation;

    private String orderId;

    @Column(name = "recurring", columnDefinition = "boolean default false")
    private boolean recurring;

    public PatientServiceRecord(PatientServiceDetail patientServiceDetail) {
        this.id = patientServiceDetail.getId();
        this.entityId = patientServiceDetail.getEntityId();
        this.defaultService = patientServiceDetail.isDefaultService();
        this.amount = patientServiceDetail.getAmount();
        this.charges = patientServiceDetail.getCharges();
        this.discount = patientServiceDetail.getDiscount();
        this.netAmount = patientServiceDetail.getNetAmount();
        this.department = patientServiceDetail.getDepartmentId() != null ? new ControlUnit(patientServiceDetail.getDepartmentId()):null;
        this.discountAuthority = !ObjectUtils.isEmpty(patientServiceDetail.getDiscountAuthority()) ? new DiscountAuthority(patientServiceDetail.getDiscountAuthority()) : null;
        this.doctor = patientServiceDetail.getDoctorId() != null ? new Doctor(patientServiceDetail.getDoctorId()) :null;
        this.startDate = patientServiceDetail.getStartDate();
        this.endDate = patientServiceDetail.getEndDate();
        this.ipdDetail = patientServiceDetail.getIpdId() !=null ? new IpdDetail(patientServiceDetail.getIpdId()) : null;
        this.qty = patientServiceDetail.getQty();
        this.serviceStatus = ServiceStatus.ACTIVE;
        this.patientServiceMode = patientServiceDetail.getPatientServiceMode();
        this.patientServiceType = patientServiceDetail.getPatientServiceType();
        this.recurring = patientServiceDetail.isRecurring();
        this.frequency = patientServiceDetail.getFrequency();
        this.patient = patientServiceDetail.getPatientId()  !=null  ? new Patient(patientServiceDetail.getPatientId()) :null;
        this.status = patientServiceDetail.isStatus();
        this.packageId = ObjectUtils.isEmpty(patientServiceDetail.getPackageId()) ? null : patientServiceDetail.getPackageId();
        this.opd = !ObjectUtils.isEmpty(patientServiceDetail.getOpdId())  ? new Opd(patientServiceDetail.getOpdId()) :null;
        this.procedureName = patientServiceDetail.getProcedureName();
        this.organisation = new Organisation(patientServiceDetail.getOrganisationId());
        this.hospital = new Branch(patientServiceDetail.getHospitalId());
    }

}