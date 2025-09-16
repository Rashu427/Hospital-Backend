package com.nexdew.sum.healthcare.service.impl;

import com.lowagie.text.Font;
import com.lowagie.text.*;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.nexdew.sum.healthcare.constants.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IOpdService;
import com.nexdew.sum.healthcare.service.IOrderService;
import com.nexdew.sum.healthcare.service.IPatientService;
import com.nexdew.sum.healthcare.service.UserService;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.util.List;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpdServiceImpl implements IOpdService {

    private final OpdRepository opdRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PatientServiceRepository patientServiceRepository;
    private final UserProfileRepository userPersonalDetailRepository;
    private final OrganisationRepository organisationRepository;
    private final BranchRepository hospitalRepository;
    private final DoctorRepository doctorRepository;
    private final IOrderService orderInvoiceService;
    private final DoctorAppointmentRepository doctorAppointmentRepository;
    private final ControlUnitRepository controlUnitRepository;
    private final AddressService addressService;
    private final AddressRepository addressRepository;
    private final IPatientService patientService;
    private final ServiceRepository serviceRepository;
    private final DateService dateService;
    private  final UserService userService;

    @Transactional
    @Override
    public OpdCreateResponse addOpd(OpdRequest opdRequest) throws NoSuchAlgorithmException {
        // check for valid ids

        if (!organisationRepository.existsById(opdRequest.getOrganisationId())) {
            log.info("No organisation found for id: " + opdRequest.getOrganisationId());
            throw new ResourceNotFoundExeception(Message.NO_ORGANISATION_EXIST);
        }

        if (!hospitalRepository.existsById(opdRequest.getHospitalId())) {
            log.info("No hospital found for id: " + opdRequest.getHospitalId());
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        if (!doctorRepository.existsById(opdRequest.getDoctor())) {
            log.info("No doctor found for id: " + opdRequest.getDoctor());
            throw new ResourceNotFoundExeception("No doctor found.");
        }

        if (!controlUnitRepository.existsById(opdRequest.getCategory())) {
            log.info("No category found for id: " + opdRequest.getCategory());
            throw new ResourceNotFoundExeception("No category found.");
        }
        if (opdRequest.getAppointmentId() != null && !doctorAppointmentRepository.existsById(opdRequest.getAppointmentId())) {
            throw new ResourceNotFoundExeception("Appointment does not exists");
        }

        if (opdRequest.getAppointmentId() != null && opdRepository.existsByAppointmentId(opdRequest.getAppointmentId())) {
            throw new ResourceNotFoundExeception("OPD already exists");
        }

        Optional<User> optionalUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(opdRequest.getMobileNumber());
        User user;
        Optional<Patient> optionalPatient;
        Patient patient;
        if (opdRequest.getHospitalId().isEmpty()) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        Optional<Branch> optionalBranch = hospitalRepository.findById(opdRequest.getHospitalId());
        if (!optionalBranch.isPresent()) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        Branch hospital = optionalBranch.get();
        if (opdRequest.getOrganisationId().isEmpty()) {
            throw new ResourceNotFoundExeception(Message.NO_ORGANISATION_EXIST);
        }
        Optional<Organisation> optionalOrganisation = organisationRepository.findById(opdRequest.getOrganisationId());
        if (!optionalOrganisation.isPresent()) {
            throw new ResourceNotFoundExeception(Message.NO_ORGANISATION_EXIST);
        }

        Organisation organisation = optionalOrganisation.get();
        Order order = null;
        if (!optionalUser.isPresent()) {
            UserRequest userRequest=new UserRequest();
            userRequest.setOrganisation(organisation.getId());
            userRequest.setMobileNumber(opdRequest.getMobileNumber());
            userRequest.setUsername(opdRequest.getFirstName());
            user = userService.saveUser(userRequest);
            patient = savePatient(opdRequest, hospital, user);
            Opd opd = saveOPD(opdRequest, hospital, organisation, patient);
            log.info("opd saved with id: " + opd.getId());
            order = createOrderForOpd(opd, opdRequest);
            opd.setOrderId(order.getId());
            opdRepository.save(opd);
            return OpdCreateResponse.builder()
                    .opdId(opd.getId())
                    .orderId(order.getId())
                    .build();
        } else {
            user = optionalUser.get();
        }

        if (opdRequest.getPatientId() != null && !opdRequest.getPatientId().isEmpty()) {
            log.info("check if patientId is correct or not for id: " + opdRequest.getPatientId());
            optionalPatient = patientRepository.findById(opdRequest.getPatientId());
        } else {
            log.info("try to find user on the basis of firstname, fatherName and mobileNumber");
            optionalPatient = patientRepository.getExistingPatient(
                    opdRequest.getHospitalId(),
                    true,
                    opdRequest.getFirstName(),
                    opdRequest.getMobileNumber()
            );
        }

        if (!optionalPatient.isPresent()) {
            patient = savePatient(opdRequest, hospital, user);
            Opd opd = saveOPD(opdRequest, hospital, organisation, patient);
            log.info("opd saved  after patient saved with id: " + opd.getId());

            order = createOrderForOpd(opd, opdRequest);
            opd.setOrderId(order.getId());
            opdRepository.save(opd);

            return OpdCreateResponse.builder()
                    .opdId(opd.getId())
                    .orderId(order.getId())
                    .build();
        }

        // Check For Existing OPD for an existing Patients
        patient = optionalPatient.get();
        int duration = getOpdDuration(opdRequest.getDoctor());
        Date currentDate = dateService.getCurrentDateNew();
        Date opdDate = dateService.substractDays(currentDate, duration);
        Optional<Opd> existingOptionOpd = opdRepository.getExistingOpdDetail(opdRequest.getHospitalId(), patient.getId(), opdRequest.getDoctor(), opdDate, currentDate);
        if (existingOptionOpd.isPresent()) {
            throw new EntityAlreadyExistsException(Message.OPD_EXISTS);
        }


        Opd opd = saveOPD(opdRequest, hospital, organisation, patient);
        log.info("Create OPD order nad service entry " + opd.getId());
        order = createOrderForOpd(opd, opdRequest);
        log.info("opd saved final with id: " + opd.getId());
        opd.setOrderId(order.getId());
        opdRepository.save(opd);

        return OpdCreateResponse.builder()
                .opdId(opd.getId())
                .orderId(order.getId())
                .build();
    }

    @Override
    public Integer getSequenceNumber(String hospitalId, String doctorId) {
        Date startDate = dateService.getTodaysDate();
        Date endOfDay = dateService.atEndOfDay(startDate);
        Integer existingRecordCount = opdRepository.getDoctorSequence(hospitalId, doctorId, startDate, endOfDay);
        return existingRecordCount + 1;
    }

    @Override
    public String getOpdDoctorByPatient(String hospitalId, String patientId) {
        String doctorId = "";
        Optional<PatientServiceRecord> optionalPatientServiceRecord = patientServiceRepository.findByPatientIdAndServiceStatusAndPatientServiceType(patientId, ServiceStatus.ACTIVE, PatientServiceType.OPD);
        if (optionalPatientServiceRecord.isPresent()) {
            PatientServiceRecord patientServiceRecord = optionalPatientServiceRecord.get();
            doctorId = patientServiceRecord.getDoctor().getId();
            return doctorId;
        }
        Doctor doctor = doctorRepository.findByStatusAndIsDefault(Boolean.TRUE, Boolean.TRUE);
        if (!ObjectUtils.isEmpty(doctor)) {
            doctorId = doctor.getId();
            return doctorId;
        }

        PageRequest pagination = PageRequest.of(Integer.valueOf(0), Integer.valueOf(1));
        pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.ASC, "createdDate")));
        Page<DoctorResponse> doctors = doctorRepository.findDoctor(hospitalId, null, "", pagination);
        if (doctors.getContent() == null || doctors.getContent().size() <= 0) {
            throw new ResourceNotFoundExeception("Please add a doctor to continue");
        }
        doctorId = doctors.getContent().get(Integer.valueOf(0)).getId();

        return doctorId;
    }

    public Integer getOpdDuration(String doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId).get();
        int duration = doctor.getOpdDuration();
        return duration;
    }

    @Override
    public Page<OPDListResponse> getAllOpdList(BaseRequest baseRequest) {

        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if (baseRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(baseRequest.getSortDirection().toUpperCase()), baseRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if (ObjectUtils.isEmpty(baseRequest.getUhidNo())) {
            baseRequest.setUhidNo(null);
        }

        if (ObjectUtils.isEmpty(baseRequest.getMobileNumber())) {
            baseRequest.setMobileNumber(null);
        }

        if (!ObjectUtils.isEmpty(baseRequest.getSearchString())) {
            baseRequest.setSearchString(baseRequest.getSearchString().toLowerCase());
        }

        if (ObjectUtils.isEmpty(baseRequest.getStartDate()) || ObjectUtils.isEmpty(baseRequest.getEndDate())) {
            baseRequest.setStartDate(null);
            baseRequest.setEndDate(null);
        }


        return opdRepository.findOpd(
                baseRequest.getHospitalId(),
                baseRequest.getMobileNumber(),
                baseRequest.getSearchString(),
                baseRequest.getUhidNo(),
                baseRequest.getStartDate(),
                baseRequest.getEndDate(),
                pagination);
    }


    @Override
    public OpdDetailsResponse getOpdDetailById(String opdId) throws ResourceNotFoundExeception {
        Optional<Opd> optOpt = this.opdRepository.findById(opdId);
        if (!optOpt.isPresent()) {
            throw new ResourceNotFoundExeception("opd id is not found " + opdId);
        }
        Opd opd = optOpt.get();
        String patientId = opd.getPatient().getId();
        Optional<Patient> patientOptional = patientRepository.findById(patientId);
        if (patientOptional.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST);
        }
        PatientResponse patientResponse = new PatientResponse(patientOptional.get());
        patientResponse.setAddress(addressRepository.findByUserProfile(patientResponse.getUserProfileId()));
        return OpdDetailsResponse.builder()
                .patientDetails(patientResponse)
                .transactionDto(orderInvoiceService.getAllTransactionOfEntity(opd.getId()))
                .orderDto(orderInvoiceService.getOrderDetailsForEntity(opd.getId()))
                .opd(this.getByOpdId(opd.getId()))
                .build();
    }

    @Override
    public OpdResponse getByOpdId(String opdId) {
        Optional<Opd> optOpt = this.opdRepository.findById(opdId);
        if (!optOpt.isPresent()) {
            throw new ResourceNotFoundExeception(Message.INVALID_OPD);
        }
        Opd opd = optOpt.get();
        return OpdResponse.builder()
                .id(opd.getId())
                .bankCash(opd.getBankCash())
                .doctor(DoctorDropDownDTO.builder()
                        .id(opd.getDoctor().getId())
                        .avatar(opd.getDoctor().getPersonalDetail().getAvatar())
                        .name(opd.getDoctor().getPersonalDetail().getFirstName())
                        .designation(opd.getDoctor().getDesignation())
                        .department(opd.getDoctor().getDepartment())
                        .email(opd.getDoctor().getPersonalDetail().getEmail())
                        .build())
                .opdType(opd.getOpdType().getId())
                .paymentRefNo(opd.getPaymentRefNo())
                .registrationAmount(opd.getRegistrationAmount())
                .registrationDateAndTime(opd.getRegistrationDateAndTime())
                .weight(opd.getWeight())
                .weightUnit(opd.getWeightUnit())
                .expiredAt(opd.getExpiredAt())
                .referredBy(opd.getReferredBy() != null ? new StaffDTO(opd.getReferredBy()) : null)
                .build();
    }

    @Override
    @Transactional
    public String deleteOpdById(String opdId) {
        Optional<Opd> deleteOpd = this.opdRepository.findById(opdId);
        if (deleteOpd.isPresent()) {
            this.opdRepository.deleteOpdById(opdId);
        } else {
            throw new ResourceNotFoundExeception("id is not found");
        }
        return opdId;
    }

    @Override
    public ByteArrayInputStream createOPDReceiptPdf(String opdId) throws IOException, ParseException {
        Optional<Opd> opd = opdRepository.findById(opdId);
        if (opd.isEmpty()) throw new ResourceNotFoundExeception("Opd does not exists");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        PdfWriter.getInstance(document, out);
        LineSeparator line = new LineSeparator(1f, 100f, Color.BLACK, Element.ALIGN_CENTER, -1);

        document.open();
        createHeaderWithBarcode(opd.get(), document);
        document.add(new Chunk(line));

        createReceiptData(opd.get(), document);

        document.close();
        return new ByteArrayInputStream(out.toByteArray());
    }


    public void createHeaderWithBarcode(Opd opd, Document document) throws IOException {
        Branch branch = opd.getHospital();
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{4f, 12f});
        Font font = FontFactory.getFont(FontFactory.TIMES, 18);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        Image img = Image.getInstance(Base64.getDecoder().decode(HealthCareUtils.getQrCode(opd.getPatient(), 150, 150)));
        cell.setImage(img);
        table.addCell(cell);

        Paragraph paragraphTitle = new Paragraph(branch.getName(), font);
        Paragraph address = new Paragraph(branch.getContactNo(), font);
        Paragraph email = new Paragraph(branch.getEmail(), font);
        PdfPCell cell1 = new PdfPCell();
        cell1.setBorder(Rectangle.NO_BORDER);
        cell1.addElement(paragraphTitle);
        cell1.addElement(address);
        cell1.addElement(email);
        cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell1.setVerticalAlignment(Element.ALIGN_CENTER);

        table.addCell(cell1);

        document.add(table);
    }

    public void createReceiptData(Opd opd, Document document) {
        AddressResponseDTO byUserProfile = addressRepository.findByUserProfile(opd.getPatient().getPersonalDetails().getId());
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{10f, 10f});

        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5f);
        cell.setPhrase(new Phrase("UHID : " + opd.getPatient().getUhid(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Date/Time : " + opd.getCreatedDate().toString(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Name : " + opd.getPatient().getPersonalDetails().getFullName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Fees : Rs." + opd.getRegistrationAmount(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Age/Sex : " + "" + opd.getPatient().getPersonalDetails().getGender(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Mobile number : " + opd.getPatient().getPersonalDetails().getUser().getMobileNumber(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Address : " + byUserProfile.getAddress(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("", font));
        table.addCell(cell);
        document.add(table);
    }

    private Patient savePatient(OpdRequest opdRequest, Branch hospital, User user) {
        UserProfile personalDetail = savePersonalDetails(opdRequest, user);

        Patient patient = Patient.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .personalDetails(personalDetail)
                .uhid(patientService.getNewUhid(hospital.getId()))
                .branch(hospital)
                .status(true)
                .build();

        return patientRepository.save(patient);
    }

    /**
     * @param opdRequest
     * @param user
     * @return
     * @apiNote Create Patient Personal Information
     */
    private UserProfile savePersonalDetails(OpdRequest opdRequest, User user) {
        String id = HealthCareUtils
                .createUniqueId(opdRequest.getMobileNumber() + new Date() + UUID.randomUUID());

        ControlUnit opdCategory = new ControlUnit();
        opdCategory.setId(opdRequest.getCategory());

        UserProfile personalDetails = UserProfile.builder()
                .id(id)
                .aadharNumber(opdRequest.getAadharCard())
                .userType(UserType.PATIENT)
                .category(opdCategory)
                .email(opdRequest.getEmail())
                .dob(opdRequest.getDob())
                .gender(opdRequest.getGender())
                .salutation(opdRequest.getSalutation())
                .aadharNumber(opdRequest.getAadharCard())
                .status(true)
                .user(user)
                .fatherOrSpouseName(opdRequest.getFatherOrSpouseName())
                .firstName(opdRequest.getFirstName())
                .lastName(opdRequest.getLastName())
                .avatar(opdRequest.getAvatar())
                .maritalStatus(opdRequest.getMaritalStatus())
                .build();

        UserProfile userProfile = userPersonalDetailRepository.save(personalDetails);
        addressService.saveOrUpdateAddress(opdRequest.getAddress(), userProfile);
        return userProfile;
    }

    /**
     * @param opdRequest
     * @param hospital
     * @param organisation
     * @return Saved OPD with id
     * @apiNote Save the OPD
     */
    private Opd saveOPD(OpdRequest opdRequest, Branch hospital, Organisation organisation, Patient patient) throws NoSuchAlgorithmException {

        Optional<Doctor> optDoctor = this.doctorRepository.findById(opdRequest.getDoctor());
        if (!optDoctor.isPresent()) {
            throw new ResourceNotFoundExeception(Message.INVALID_OPD);
        }
        Doctor opdDoctor = optDoctor.get();

        ReferredUser referredUser = null;
        if (opdRequest.getReferredBy() != null && !opdRequest.getReferredBy().isEmpty()) {
            referredUser = ReferredUser.builder().id(opdRequest.getReferredBy()).build();
        }

        String opdId = HealthCareUtils
                .createUniqueId(opdRequest.getFirstName() + new Date() + UUID.randomUUID());

        log.info("opd id is: " + opdId);

        double totalReceivedAmount = 0;
        //TODO: DEBIT OR CREDIT
        if (opdRequest.getPaymentInfo() != null && !opdRequest.getPaymentInfo().isEmpty()) {
            totalReceivedAmount = opdRequest.getPaymentInfo().stream().filter(obj -> obj.getTransactionType().equals(TransactionType.DEBIT.name())).mapToDouble(PaymentDto::getAmount).sum();
        }

        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, opdDoctor.getOpdDuration());
        Date expiredDate = c.getTime();
        Integer sequenceNumber = getSequenceNumber(opdRequest.getHospitalId(), opdDoctor.getId());
        opdRequest.setSequenceNumber(sequenceNumber.toString());
        // create OPD
        Opd opd = Opd.builder()
                .id(opdId)
                .patient(patient)
                .opdType(ControlUnit.builder().id(opdRequest.getOpdType()).build())
                .registrationAmount(opdRequest.getRegistrationAmount())
                .receivedAmount(totalReceivedAmount)
                .doctor(opdDoctor)
                .bankCash(opdRequest.getBankCash())
                .organisation(organisation)
                .hospital(hospital)
                .status(true)
                .referredBy(referredUser)
                .registrationDateAndTime(opdRequest.getRegistrationDateAndTime())
                .receiptMode(opdRequest.getReceiptMode())
                .weight(opdRequest.getWeight())
                .weightUnit(opdRequest.getWeightUnit())
                .paymentRefNo(null)
                .expiredAt(expiredDate)
                .sequenceNumber(opdRequest.getSequenceNumber())
                .appointmentId(opdRequest.getAppointmentId())
                .build();

        opd = opdRepository.save(opd);
        if (opdRequest.getAppointmentId() != null) {
            Optional<DoctorAppointment> optionalDoctorAppointment = doctorAppointmentRepository.findById(opdRequest.getAppointmentId());
            if (optionalDoctorAppointment.isPresent()) {
                DoctorAppointment doctorAppointment = optionalDoctorAppointment.get();
                doctorAppointment.setAppointmentStatus(SlotBookingEnum.BOOKED);
                doctorAppointmentRepository.save(doctorAppointment);
            }
        }

        return opd;
    }

    @Transactional
    private Order createOrderForOpd(Opd opd, OpdRequest opdRequest) {
        List<ServiceMasterResponse> serviceMasterList = serviceRepository.findByServiceTypeAndStatusTrue(opd.getHospital().getId(), PatientServiceType.OPD);
        if (serviceMasterList.size() <= 0) {
            throw new ResourceNotFoundExeception("No master data is there to create a opd.");
        }
        ServiceMasterResponse serviceMaster = serviceMasterList.get(Integer.valueOf(0));
        List<PatientServiceDetail> patientServiceDetailList = new ArrayList<>();
        patientServiceDetailList.add(PatientServiceDetail.builder()
                .opdId(opd.getId())
                .patientServiceType(PatientServiceType.OPD)
                .qty(Integer.valueOf(1))
                .doctorId(opd.getDoctor().getId())
                .entityId(serviceMaster.getId())
                .charges(opdRequest.getFinalAmount())
                .defaultService(false)
                .departmentId(opd.getDoctor().getDepartment().getId())
                .endDate(new Date())
                .procedureName("OPD Consultancy")
                .discountAuthority(!ObjectUtils.isEmpty(opdRequest.getDiscountAuthorityId()) ? opdRequest.getDiscountAuthorityId() : null)
                .discount(ObjectUtils.isEmpty(opdRequest.getDiscount()) ? opdRequest.getDiscount() : Double.valueOf(0))
                .build());
        PatientService patientServiceRequest = PatientService.builder()
                .patientServiceMode(PatientServiceMode.OPD)
                .opdId(opd.getId())
                .patientId(opd.getPatient().getId())
                .hospitalId(opd.getHospital().getId())
                .organisationId(opd.getOrganisation().getId())
                .patientServiceDetailList(patientServiceDetailList)
                .paymentInfo(opdRequest.getPaymentInfo())
                .build();
        return patientService.addPatientService(patientServiceRequest);
    }


}



