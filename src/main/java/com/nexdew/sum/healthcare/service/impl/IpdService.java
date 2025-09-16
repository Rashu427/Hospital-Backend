package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.nexdew.sum.healthcare.constants.BedStatus;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.InvalidStateException;
import com.nexdew.sum.healthcare.exception.PatientExistWithMobileNumberAndNameException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.*;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IIpdService;
import com.nexdew.sum.healthcare.service.IOrderService;
import com.nexdew.sum.healthcare.service.IPatientService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import com.nexdew.sum.healthcare.util.DateService;

import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.util.ObjectUtils;

@org.springframework.stereotype.Service
@AllArgsConstructor
@Slf4j
public class IpdService implements IIpdService {
    private final PatientServiceRepository patientServiceRepository;

    // Repository Injections
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final PatientRepository patientRepository;
    private final IpdDetailRepository ipdDetailRepository;
    private final CareTakerRepository careTakerRepository;
    private final ServiceRepository serviceRepository;
    private final IpdDoctorVisitRepository ipdDoctorVisitRepository;
    private final IpdInsuranceDetailRepository ipdInsuranceDetailRepository;
    private final IpdBedRepository ipdBedRepository;
    private final OrganisationRepository organisationRepository;
    private final AddressRepository addressRepository;
    private final HospitalFormRepository hospitalFormRepository;
    private final DateService dateService;
    private final BedRepository bedRepository;
    private final BranchRepository branchRepository;
    private final OrderRepository orderRepository;
    private final DoctorRepository doctorRepository;
    private final IpdServiceRepository ipdServiceRepository;
    private final IpdAdditonalDoctorRepository ipdAdditonalDoctorRepository;
    private final TransactionRepository transactionRepository;
    private final OrderItemRepository orderItemRepository;
    private final IpdAdvanceRepository ipdAdvanceRepository;

    // Service Injections
    private final IPatientService patientService;
    private final IOrderService orderService;
    private final TPARepository tpaRepository;

    private static final String DATEFORMAT = "yyyy-MM-dd";
    private static final String NAME = "Name:";
    private static final String WARDDETAIL = "Ward Detail:";
    private static final String AGESEX = "Age/Sex :";
    private static final String ADDRESS = "Address :";
    private static final String BLANKAREA = "      ";

    @Transactional
    @Override
    public String createOrUpdateIpd(IpdRequest ipdRequest, String ipdId) {

        boolean isEdit = !ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getIpdId());
        IpdDetail ipd = null;

        if ((!organisationRepository.existsByIdAndStatus(ipdRequest.getOrganisationId(), true))) {
            throw new ResourceNotFoundExeception(Message.NO_ORGANISATION_EXIST);
        }

        if ((!branchRepository.existsByIdAndStatus(ipdRequest.getHospitalId(), true))) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        if (!isEdit && !bedRepository.existsByIdAndBedStatus(ipdRequest.getBedDetail().getBedId(), BedStatus.AVAILABLE)) {
            throw new ResourceNotFoundExeception(Message.BED_DOES_NOT_EXIST);
        }

        if (!doctorRepository.existsByIdAndStatus(ipdRequest.getRegistrationDetails().getDoctorId(), Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST);
        }


        // Save or Update IPD
        ipd = getUpdatedIPD(ipdRequest);

        // Save default services
        if (ipdRequest.getServiceDetails().getServices().size() > 0)
            saveOrUpdateDefaultServices(ipdRequest, ipd);

        // Save Additional Doctor Visits
        if (ipdRequest.getServiceDetails().getAdditionalDoctors().size() > 0)
            saveOrUpdateAdditionalDoctors(ipdRequest, ipd);


        // TO-DO: Prepare Services data for defaultService and additional Doctors to be added in patient Service table
        if (!isEdit)
            this.addServiceToIpd(ipdRequest, ipd.getId());

        return ipd.getId();
    }

    @Transactional
    private void saveOrUpdateInsuranceDetails(IpdDetail ipdDetail, IpdRequest ipdRequest) {

        if (ObjectUtils.isEmpty(ipdRequest.getTpaDetails())) {
            return;
        }

        boolean isEdit = !ObjectUtils.isEmpty(ipdRequest.getTpaDetails().getId());
        if (isEdit) {
            if (!ipdDetail.getPaymentType().equals(PaymentType.TPA) || !ipdRequest.getTpaDetails().isInsurance()) {
                IpdInsuranceDetail insuranceDetail = ipdInsuranceDetailRepository.findByIpdDetailIdAndStatus(ipdDetail.getId(), Boolean.TRUE).get();
                insuranceDetail.setStatus(false);
                ipdInsuranceDetailRepository.save(insuranceDetail);

                return;
            }
        } else {
            if (!ipdRequest.getTpaDetails().isInsurance() || !ipdDetail.getPaymentType().equals(PaymentType.TPA)) {
                return;
            }
        }


        IpdInsuranceDetail ipdInsuranceDetail = new IpdInsuranceDetail();
        IpdInsuranceDetailDto ipdInsuranceDetailDto = ipdRequest.getTpaDetails();
        Optional<TPA> optionalTPA = tpaRepository.findById(ipdInsuranceDetailDto.getTpa());
        if (!optionalTPA.isPresent()) {
            throw new ResourceNotFoundExeception(Message.INVALID_TPA_ID);
        }
        ipdInsuranceDetail.setId(isEdit ? ipdRequest.getTpaDetails().getId() : String.valueOf(UUID.randomUUID()));
        ipdInsuranceDetail.setInsurance(ipdInsuranceDetailDto.isInsurance());
        ipdInsuranceDetail.setInsuranceNumber(ipdInsuranceDetailDto.getInsuranceNumber());
        ipdInsuranceDetail.setTpa(new TPA(ipdInsuranceDetailDto.getTpa()));
        ipdInsuranceDetail.setAadharCardNumber(ipdInsuranceDetailDto.getAadharCardNumber());
        ipdInsuranceDetail.setPolicyNumber(ipdInsuranceDetailDto.getPolicyNumber());
        ipdInsuranceDetail.setAuthorizationOrCcnaNumber(ipdInsuranceDetailDto.getAuthorizationOrCcnaNumber());
        ipdInsuranceDetail.setBasicSalary(ipdInsuranceDetailDto.getBasicSalary());
        ipdInsuranceDetail.setCardNumber(ipdInsuranceDetailDto.getCardNumber());
        ipdInsuranceDetail.setInsuranceNumber(ipdInsuranceDetailDto.getInsuranceNumber());
        ipdInsuranceDetail.setEmployeeName(ipdInsuranceDetailDto.getEmployeeName());
        ipdInsuranceDetail.setPanCardNumber(ipdInsuranceDetailDto.getPanCardNumber());
        ipdInsuranceDetail.setTpaNumber(ipdInsuranceDetailDto.getTpaNumber());
        ipdInsuranceDetail.setIpdDetail(ipdDetail);
        ipdInsuranceDetail.setStatus(Boolean.TRUE);
        ipdInsuranceDetailRepository.save(ipdInsuranceDetail);

    }


    @Transactional
    private IpdBed getIpdBed(IpdBedDto bedDto) {
        String id = UUID.randomUUID().toString();
        IpdBed ipdBed = null;
        ipdBed = IpdBed.builder()
                .bed(bedDto.getBedId() != null ? new Bed(bedDto.getBedId()) : null)
                .bookDate(bedDto.getBookDate())
                .room(bedDto.getRoomId() != null ? new Room(bedDto.getRoomId()) : null)
                .ward(bedDto.getWardId() != null ? new ControlUnit(bedDto.getWardId()) : null)
                .id(id)
                .status(Boolean.TRUE)
                .dayCharge(bedDto.getDayCharge())
                .ipdDetail(IpdDetail.builder().id(bedDto.getIpdDetailId()).build())
                .organisation(Organisation.builder().id(bedDto.getOrganisationId()).build())
                .hospital(Branch.builder().id(bedDto.getHospitalId()).build())
                .patient(Patient.builder().id(bedDto.getPatientId()).build())
                .build();

        return ipdBedRepository.save(ipdBed);
    }

    @Transactional
    private String getIpdBedDetails(String ipdDetailsId, IpdBedDto bedDto) {
        Optional<IpdBed> optionalIpdBed = ipdBedRepository.findByIpdDetailIdAndExitDateNullAndStatusTrue(ipdDetailsId);

        IpdBed ipdBed = optionalIpdBed.get();
        Bed oldBed = ipdBed.getBed();
        if (ipdBed.getBed().getId().equals(bedDto.getBedId())) {
            return null;
        } else {
            Bed newBed = bedRepository.findById(bedDto.getBedId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.BED_NOT_EXISTS));
            ipdBed.setBed(bedDto.getBedId() != null ? new Bed(bedDto.getBedId()) : null);
            ipdBed.setWard(bedDto.getWardId() != null ? new ControlUnit(bedDto.getWardId()) : null);
            ipdBed.setRoom(bedDto.getRoomId() != null ? new Room(bedDto.getRoomId()) : null);
            ipdBed.setDayCharge(newBed.getRoom().getCharges());

            bedRepository.updateBedStatus(BedStatus.BOOKED, newBed.getId());
            bedRepository.updateBedStatus(BedStatus.AVAILABLE, oldBed.getId());

            ipdBedRepository.save(ipdBed);

            // Update patientService Room Detail
            patientService.updatePatientRoomDetails(ipdBed);

            return newBed.getRoom().getWard().getValue() + "," + newBed.getRoom().getRoomNumber() + "," + newBed.getBedNumber();
        }
    }


    @Transactional
    private Patient getPatient(UserProfile userProfile, IpdRequest ipdRequest) {
        Patient patient = null;
        Boolean isEdit = !ObjectUtils.isEmpty(ipdRequest.getPersonalDetails().getId());
        if (isEdit) {
            Patient p = patientRepository.findByIdAndStatus(ipdRequest.getPersonalDetails().getId(), Boolean.TRUE);
            if (p != null) {
                patient = p;
            }
        } else {
            String patientId = HealthCareUtils.createUniqueId(UUID.randomUUID().toString());
            patient = new Patient();
            patient.setId(patientId);
            patient.setStatus(true);
            patient.setUhid((patientService.getNewUhid(ipdRequest.getHospitalId())));
            patient.setBranch(new Branch(ipdRequest.getHospitalId()));
            patient.setPersonalDetails(userProfile);
        }
        patientRepository.save(patient);

        return patient;
    }

    @Transactional
    private UserProfile getUserProfile(CreatePersonalDetailRequest ipdRequest, User user) {
        Boolean isEdit = !ObjectUtils.isEmpty(ipdRequest.getId());
        UserProfile userProfile = null;
        if (isEdit) {
            Optional<UserProfile> optionalUserProfile = userProfileRepository.findById(ipdRequest.getId());
            if (optionalUserProfile.isPresent()) {
                userProfile = optionalUserProfile.get();
            } else {
                // throw error
            }
        } else {
            String profileId = HealthCareUtils.createUniqueId(user.getId() + new Date() + UUID.randomUUID());
            userProfile = new UserProfile();
            userProfile.setId(profileId);
            userProfile.setUserType(UserType.PATIENT);
            userProfile.setUser(user);
            userProfile.setStatus(true);
        }

        userProfile.setAadharNumber((ipdRequest.getAadharCard()));
        userProfile.setCategory(ipdRequest.getCategoryId() != null ? new ControlUnit(ipdRequest.getCategoryId()) : null);
        userProfile.setEmail(ipdRequest.getEmail());
        userProfile.setDob(ipdRequest.getDob());
        userProfile.setGender(ipdRequest.getGender());
        userProfile.setSalutation(ipdRequest.getSalutation());
        userProfile.setFatherOrSpouseName(ipdRequest.getFatherOrSpouseName());
        userProfile.setFirstName(ipdRequest.getFirstName());
        userProfile.setLastName(ipdRequest.getLastName());
        userProfile.setAvatar(ipdRequest.getAvatar());
        userProfile.setMaritalStatus(ipdRequest.getMaritalStatus());

        userProfileRepository.save(userProfile);

        return userProfile;
    }


    @Transactional
    private IpdDetail getUpdateIpdDetails(IpdRequest ipdRequest, Patient patient) {
        Boolean isEdit = !ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getIpdId());
        IpdDetail ipdDetail = null;
        if (isEdit) {
            Optional<IpdDetail> optionalIpdDetail = ipdDetailRepository.findById(ipdRequest.getRegistrationDetails().getIpdId());
            if (optionalIpdDetail.isPresent()) {

                ipdDetail = optionalIpdDetail.get();
            }
        } else {
            int existingIpd = getExistingIpd(ipdRequest.getHospitalId());
            Organisation organisation = organisationRepository.findById(ipdRequest.getOrganisationId()).get();

            String prefix = HealthCareUtils.getPrefix(organisation);
            String suffix = HealthCareUtils.getSuffix(existingIpd);

            String newIpdNumber = prefix + suffix;

            while (ipdDetailRepository.existsByIpdNumberAndStatus(newIpdNumber, Boolean.TRUE)) {
                existingIpd++;
                newIpdNumber = prefix + HealthCareUtils.getSuffix(existingIpd);
            }

            String profileId = HealthCareUtils.createUniqueId(patient.getId() + new Date() + UUID.randomUUID());
            ipdDetail = new IpdDetail();
            ipdDetail.setId(profileId);
            ipdDetail.setIpdNumber(newIpdNumber);
            ipdDetail.setRegDateTime(ipdRequest.getRegistrationDetails().getRegDateTime());
            ipdDetail.setHospital(new Branch(ipdRequest.getHospitalId()));
            ipdDetail.setPatient(patient);
            ipdDetail.setStatus(true);
            ipdDetail.setIpdStatus(IpdStatus.ACTIVE);
            ipdDetail.setMode(ipdRequest.getRegistrationDetails().getMode());
        }
        ipdDetail.setRegDateTime(ipdRequest.getRegistrationDetails().getRegDateTime());
        ipdDetail.setMlc(ipdRequest.getRegistrationDetails().getIsMlc());
        ipdDetail.setCareOf(ipdRequest.getRegistrationDetails().getCareOf());
        ipdDetail.setInsurance(ipdRequest.getRegistrationDetails().getIsInsurance());
        ipdDetail.setPaymentType(ipdRequest.getRegistrationDetails().getPaymentType());
        ipdDetail.setReferredBy(!ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getReferredBy()) ? new ReferredUser(ipdRequest.getRegistrationDetails().getReferredBy()) : null);
        ipdDetail.setDoctor(new Doctor(ipdRequest.getRegistrationDetails().getDoctorId()));
        ipdDetail.setDepartment(ControlUnit.builder().id(ipdRequest.getRegistrationDetails().getDepartment()).build());
        return ipdDetailRepository.save(ipdDetail);
    }


    @Transactional
    private void saveOrUpdateCareTakers(IpdRequest ipdRequest, IpdDetail ipdDetail) {
        addCareTakers(ipdRequest, ipdDetail);
    }

    private void addCareTakers(IpdRequest ipdRequest, IpdDetail ipdDetail) {
        ipdRequest.getCareTakers().forEach(careTakerDto -> {
            String cId = ObjectUtils.isEmpty(careTakerDto.getId()) ? UUID.randomUUID().toString() : careTakerDto.getId();
            IpdCareTakerDetail careTaker = IpdCareTakerDetail.builder()
                    .id(cId)
                    .address(careTakerDto.getAddress())
                    .ipdDetail(ipdDetail)
                    .mobile(careTakerDto.getMobileNumber())
                    .relation(careTakerDto.getRelation() != null ? new ControlUnit(careTakerDto.getRelation()) : null)
                    .status(Boolean.TRUE)
                    .name(careTakerDto.getName())
                    .build();
            careTakerRepository.save(careTaker);
        });
    }

    @Transactional
    private void saveOrUpdateDefaultServices(IpdRequest ipdRequest, IpdDetail ipdDetail) {
        if (!ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getIpdId())) {
            List<IpdServiceRecord> ipdServiceRecordList = ipdServiceRepository.findAllByIpdDetailIdAndDefaultServiceTrue(ipdDetail.getId());
            if (!ipdServiceRecordList.isEmpty()) {
                ipdServiceRecordList.forEach(servicesList -> {
                    ipdServiceRepository.updateIpdServiceStatus(servicesList.getId());
                });
            }
        }
        addDefServices(ipdRequest, ipdDetail);
    }

    @Transactional
    private void addDefServices(IpdRequest ipdRequest, IpdDetail ipdDetail) {
        List<IpdServiceRecord> ipdServiceRecord = ipdRequest.getServiceDetails().getServices()
                .stream()
                .map(ipdDefServices -> {
                    Optional<Service> optionalServiceMaster = serviceRepository.findById(ipdDefServices);
                    if (!optionalServiceMaster.isPresent()) {
                        throw new ResourceNotFoundExeception(Message.INVALID_SERVICE_ID);
                    }
                    Service service = optionalServiceMaster.get();
                    return IpdServiceRecord.builder().
                            id(UUID.randomUUID().toString())
                            .entityId(ipdDefServices)
                            .startDate(ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getRegDateTime()) ? new Date() : ipdRequest.getRegistrationDetails().getRegDateTime())
                            .frequency(1).defaultService(true)
                            .status(true)
                            .charges(service.getIpdCharges())
                            .department(service.getDepartmentId() != null ? new ControlUnit(service.getDepartmentId()) : null)
                            .ipdServiceType(IpdServiceType.DEFAULTSERVICES)
                            .endDate(new Date())
                            .ipdDetail(ipdDetail).build();
                })
                .collect(Collectors.toList());

        if (ipdServiceRecord.isEmpty()) {
            return;
        }

        ipdServiceRepository.saveAll(ipdServiceRecord);

    }


    @Transactional
    private String saveOrUpdateAdditionalDoctors(IpdRequest ipdRequest, IpdDetail ipdDetail) {
        if (!ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getIpdId())) {
            List<IpdAdditionalDoctors> ipdAdditionalDoctorsList = ipdAdditonalDoctorRepository.findAllByIpdDetailId(ipdDetail.getId());
            if (!ipdAdditionalDoctorsList.isEmpty()) {
                ipdAdditionalDoctorsList.forEach(additionalDoctors -> {
                    ipdAdditonalDoctorRepository.updateAdditionalDoctorStatus(additionalDoctors.getId());
                });

            }
        }

        saveAdditionalDoctors(ipdDetail, ipdRequest);

        return "";
    }

    @Transactional
    private void saveAdditionalDoctors(IpdDetail ipdDetail, IpdRequest ipdRequest) {
        List<IpdAdditionalDoctors> additionalDoctors = ipdRequest.getServiceDetails().getAdditionalDoctors()
                .stream()
                .map(ipdAdditionalDocs -> IpdAdditionalDoctors.builder()
                        .id(UUID.randomUUID().toString())
                        .status(true)
                        .docId(ipdAdditionalDocs)
                        .ipdDetail(ipdDetail).build())
                .collect(Collectors.toList());

        ipdAdditonalDoctorRepository.saveAll(additionalDoctors);
    }


    @Override
    public ByteArrayInputStream createIPDReceiptPdf(String ipdId) throws IOException, ParseException {
        Optional<IpdDetail> ipdDetail = ipdDetailRepository.findById(ipdId);
        if (ipdDetail.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.INVALID_IPD_DETAILS);
        }
        Address address = addressRepository.findByUserProfileIdAndForemost(ipdDetail.get().getPatient().getPersonalDetails().getId(), Boolean.TRUE);
        OrderDto orderDto = orderRepository.findByEntity(ipdId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        PdfWriter.getInstance(document, out);
        LineSeparator line = new LineSeparator(1f, 100f, Color.BLACK, Element.ALIGN_CENTER, -1);

        document.open();

        document.add(new Paragraph("                                                            " + ipdDetail.get().getHospital().getName()));
        document.add(new Paragraph("                                                           " + ipdDetail.get().getHospital().getDesc()));
        document.add(new Paragraph("                                                    Contact No:" + ipdDetail.get().getHospital().getContactNo()));
        document.add(new Paragraph("                                                   Email Id:" + ipdDetail.get().getHospital().getEmail()));


        document.add(new Chunk(line));
        document.add(new Paragraph("                                                                 Against Bill Receipt"));
        document.add(new Chunk(line));


        createReceiptData(ipdDetail.get(), orderDto, address, document);

        document.add(new Chunk(line));

        document.close();
        return new ByteArrayInputStream(out.toByteArray());
    }


    public void createReceiptData(IpdDetail ipdDetail, OrderDto orderDto, Address address, Document document) {


        com.lowagie.text.Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        table.setWidths(new float[]{10f, 10f});


        PdfPCell cell = new PdfPCell();
        cell.setBorder(com.lowagie.text.Rectangle.NO_BORDER);
        cell.setPadding(5f);

        cell.setPhrase(new Phrase("UHID  :" + ipdDetail.getPatient().getUhid(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Date : " + orderDto.getOrderDate(), font));
        table.addCell(cell);

        cell.setPhrase(new Phrase(NAME + ipdDetail.getPatient().getPersonalDetails().getFirstName() + " S/o " + ipdDetail.getPatient().getPersonalDetails().getFatherOrSpouseName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Paid Amount : Rs." + orderDto.getPaidAmount(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Total Amount : Rs." + orderDto.getTotalAmount(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("gender: " + "" + ipdDetail.getPatient().getPersonalDetails().getGender(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Address line: " + (!ObjectUtils.isEmpty(address) ? address.getAddressLine() : "-"), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("City  : " + (!ObjectUtils.isEmpty(address) ? address.getCity() : "-"), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("ReceiptNo: " + 40, font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("Category :" + ipdDetail.getPatient().getPersonalDetails().getCategory().getValue(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("receipt mode: " + "cash", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(BLANKAREA, font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(BLANKAREA, font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(BLANKAREA, font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(BLANKAREA, font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Received with thanks from   :" + ipdDetail.getPatient().getPersonalDetails().getFirstName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Admin    :", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(BLANKAREA, font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Authorized signatory   :", font));
        table.addCell(cell);


        cell.setPhrase(new Phrase("", font));
        table.addCell(cell);

        document.add(table);
    }

    @Override
    public ByteArrayInputStream createIpdConsentPdf(String ipdId) throws IOException, ParseException {
        Optional<IpdDetail> optionalIpdDetail = ipdDetailRepository.findById(ipdId);
        if (optionalIpdDetail.isEmpty()) throw new ResourceNotFoundExeception("Ipd does not exists");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        PdfWriter.getInstance(document, outputStream);
        LineSeparator lineSeparator = new LineSeparator(1F, 100F, Color.BLACK, Element.ALIGN_CENTER, -1);
        document.open();
        createHeader(document);
        document.add(new Chunk(lineSeparator));
        createReceiptDataDynamic(optionalIpdDetail.get(), document);
        document.close();
        return new ByteArrayInputStream(outputStream.toByteArray());

    }

    @Override
    public Page<IpdDetailResponse> getIpdDetails(IpdFindRequest baseRequest) {

        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if (baseRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(baseRequest.getSortDirection().toUpperCase()), baseRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if (baseRequest.getHospitalId() == null) {
            throw new ResourceNotFoundExeception("Please add a valid hospital id.");
        }

//        setStartAndEndDateIfNotAvailable(baseRequest);
        if (ObjectUtils.isEmpty(baseRequest.getUhid())) {
            baseRequest.setUhid(null);
        }

        if (ObjectUtils.isEmpty(baseRequest.getPatientName())) {
            baseRequest.setPatientName(null);
        }

        if (ObjectUtils.isEmpty(baseRequest.getPatientName())) {
            baseRequest.setPatientName("");
        } else {
            baseRequest.setPatientName(baseRequest.getPatientName().toLowerCase());
        }
        if (ObjectUtils.isEmpty(baseRequest.getStartDate())) {
            baseRequest.setStartDate(null);
            baseRequest.setEndDate(null);
        }

        if (ObjectUtils.isEmpty(baseRequest.getUhid())) {
            baseRequest.setUhid(null);
        }

        return ipdDetailRepository.findIpd(
                baseRequest.getHospitalId(),
                baseRequest.getUhid(),
                baseRequest.getPatientName(),
                baseRequest.getStartDate(),
                baseRequest.getEndDate(),
                pagination
        );
    }

    @Override
    public String getMaxIpdNumber(String hospitalId) {
        branchRepository.findById(hospitalId).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));
        Calendar cal = Calendar.getInstance();
        log.info(String.valueOf(Year.now().getValue()));
        cal.set(Calendar.YEAR, Year.now().getValue());
        cal.set(Calendar.DAY_OF_YEAR, 1);
        Date start = cal.getTime();
        cal.set(Calendar.YEAR, Year.now().getValue());
        cal.set(Calendar.MONTH, 11); // 11 = december
        cal.set(Calendar.DAY_OF_MONTH, 31);
        Date end = cal.getTime();
        String year = "" + Year.now().getValue();
        return "" + (ipdDetailRepository.getIpdNumberBetweenDates(hospitalId, start, end) + 1) + "-" + year.substring(2) + "-" + String.valueOf(Integer.parseInt(year) + 1).substring(2);
    }

    @Override
    public Double calculateTotalBillForIpd(String ipdDetailId) {
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdDetailId).orElseThrow(() -> new ResourceNotFoundExeception("Ipd Detail does not exists"));
        //Ward/Room fees
        Double sum = 0D;
        sum += getRoomFeesByIpdDetail(ipdDetail);

        //Default service
        sum += getAllServicesAmountByIpdDetail(ipdDetail);

        //Doctor visit
        sum += getAllDoctorVisitAmountByIpdDetail(ipdDetail);

        log.info("Total Amount = " + sum);

        return sum;
    }

    private Double getAllDoctorVisitAmountByIpdDetail(IpdDetail ipdDetail) {
        Double sum = 0d;
        List<IpdDoctorVisitResponse> doctorVisits = ipdDoctorVisitRepository.findByIpdDetailId(ipdDetail.getId());

        for (IpdDoctorVisitResponse ipdDoctorVisit : doctorVisits) {
            sum += ipdDoctorVisit.getNoOfVisit() * ipdDoctorVisit.getChargesPerVisit();
        }
        return sum;
    }

    private Double getAllServicesAmountByIpdDetail(IpdDetail ipdDetail) {
        Double sum = 0d;
        List<OrderDto> orderDto = orderRepository.findAllOrderByEntityId(ipdDetail.getId());
        List<OrderItemDto> orderItems = orderItemRepository.findByOrderIdIn(orderDto.stream().map(OrderDto::getId).collect(Collectors.toList()));
        for (OrderItemDto orderItem : orderItems) {
            sum += orderItem.getFinalAmount() - orderItem.getDiscount();
        }
        return sum;
    }

    private Double getRoomFeesByIpdDetail(IpdDetail ipdDetail) {
        Double sum = 0d;
        List<IpdBed> bedList = ipdBedRepository.getByIpdDetailIdAndHospitalId(ipdDetail.getId(), ipdDetail.getHospital().getId());
        for (IpdBed bedHistoryResponse : bedList) {
            long difference = ((bedHistoryResponse.getExitDate() != null ? bedHistoryResponse.getExitDate().getTime() : new Date().getTime()) - bedHistoryResponse.getBookDate().getTime()) / (1000 * 3600);
            log.info(String.valueOf(difference));

            long days = (difference / 24);
            long hours = difference % 24;
            log.info("days " + days);
            log.info("hours " + difference % 24);
            Double bedCharges = (ObjectUtils.isEmpty(bedHistoryResponse.getDayCharge()) ? bedHistoryResponse.getBed().getRoom().getCharges() : bedHistoryResponse.getDayCharge());
            sum += days * bedCharges;

            if (hours > 0 && hours < 6) {
                sum += bedCharges / 4;
            } else if (hours > 6 && hours < 12) {
                sum += bedCharges / 3;
            } else if (hours > 12 && hours < 18) {
                sum += bedCharges / 2;
            } else if (hours > 18) {
                sum += bedCharges;
            }
        }
        return sum;
    }

    private void createHeader(Document document) {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{4f, 12f});
        Font font = FontFactory.getFont(FontFactory.TIMES, 20);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        LineSeparator lineSeparator = new LineSeparator(1F, 100F, Color.BLACK, Element.ALIGN_CENTER, -1);
        Paragraph paragraphTitle = new Paragraph("Consent Form", font);
        paragraphTitle.setAlignment(Element.ALIGN_CENTER);
        Paragraph address = new Paragraph("Patient Agreement to Investigation or Treatment", font);
        address.setAlignment(Element.ALIGN_CENTER);
        Paragraph email = new Paragraph("Patient Details", font);
        email.setAlignment(Element.ALIGN_CENTER);

        PdfPCell cell1 = new PdfPCell();
        cell1.setBorder(Rectangle.NO_BORDER);
        cell1.addElement(paragraphTitle);
        cell1.addElement(address);
        cell1.addElement(email);
        cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell1.setVerticalAlignment(Element.ALIGN_CENTER);

        table.addCell(cell1);
        document.add(paragraphTitle);

        document.add(address);
        document.add(new Chunk(lineSeparator));
        document.add(email);

        document.add(table);
    }

    private void createReceiptDataDynamic(IpdDetail ipdDetail, Document document) {
        HospitalForm hospitalForm = null;
        AddressResponseDTO byUserProfile = addressRepository.findByUserProfile(ipdDetail.getPatient().getPersonalDetails().getId());
        Optional<HospitalForm> optionalHospitalForm = hospitalFormRepository.findByHospitalId(ipdDetail.getHospital().getId());
        if (optionalHospitalForm.isEmpty()) throw new ResourceNotFoundExeception("Hospital Data does not exists");
        hospitalForm = optionalHospitalForm.get();

        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{10f, 10f});
        PdfPCell cell = new PdfPCell();

        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5f);
        cell.setPhrase(new Phrase("UHID : " + ipdDetail.getPatient().getUhid(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Date/Time : " + ipdDetail.getCreatedDate().toString(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(NAME + ipdDetail.getPatient().getPersonalDetails().getFullName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(WARDDETAIL + ipdDetail.getBedDetails(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(AGESEX + ipdDetail.getPatient().getPersonalDetails().getGender(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Mobile number : " + ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(ADDRESS + byUserProfile.getAddress(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("ConsultantDoctor : " + ipdDetail.getDoctor().getPersonalDetail().getFirstName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("PaymentType : " + ipdDetail.getPaymentType(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(ADDRESS + byUserProfile.getAddress(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Bill Date : " + LocalDate.now(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Admission Date : " + ipdDetail.getCreatedDate(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Bill Date : " + LocalDate.now(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("", font));
        table.addCell(cell);


        Paragraph paragraph3 = new Paragraph(hospitalForm.getDescription1(), font);

        document.add(table);
        document.add(paragraph3);

    }

    @Override
    public ByteArrayInputStream createIpdBillDetailPdf(String ipdId) throws IOException, ParseException {
        Optional<IpdDetail> optionalIpdDetail = ipdDetailRepository.findById(ipdId);
        if (optionalIpdDetail.isEmpty()) throw new ResourceNotFoundExeception("Ipd does not exists");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        PdfWriter.getInstance(document, outputStream);
        LineSeparator lineSeparator = new LineSeparator(1F, 100F, Color.BLACK, Element.ALIGN_CENTER, -1);
        document.open();
        createHeaderForBillDetail(optionalIpdDetail.get(), document);
        document.add(new Chunk(lineSeparator));
        createDynamicIpdBillDetail(optionalIpdDetail.get(), document);
        document.close();
        return new ByteArrayInputStream(outputStream.toByteArray());
    }

    private void createDynamicIpdBillDetail(IpdDetail ipdDetail, Document document) {
        HospitalForm hospitalForm = null;
        AddressResponseDTO byUserProfile = addressRepository.findByUserProfile(ipdDetail.getPatient().getPersonalDetails().getId());
        Optional<HospitalForm> optionalHospitalForm = hospitalFormRepository.findByHospitalId(ipdDetail.getHospital().getId());


        if (optionalHospitalForm.isPresent()) {
            hospitalForm = optionalHospitalForm.get();
        }
        if (hospitalForm == null) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{10f, 10f});
        PdfPCell cell = new PdfPCell();


        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5f);
        cell.setPhrase(new Phrase("uhid" + ipdDetail.getPatient().getUhid(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(" Adhar Number : " + ipdDetail.getPatient().getPersonalDetails().getAadharNumber(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Ward Name : " + ipdDetail.getBedDetails(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Admission date: " + ipdDetail.getCreatedDate().toString(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Name : " + ipdDetail.getPatient().getPersonalDetails().getFirstName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(" Father Name : " + ipdDetail.getPatient().getPersonalDetails().getFatherOrSpouseName(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(WARDDETAIL + ipdDetail.getBedDetails(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(AGESEX + ipdDetail.getPatient().getPersonalDetails().getGender(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Mobile number : " + ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase(ADDRESS + byUserProfile.getAddress(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Discharge Date" + LocalDate.now(), font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Discharge Type" + "Discharge to Home", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Bill number" + "78", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Bill Date" + LocalDate.now(), font));
        table.addCell(cell);


        Paragraph paragraph3 = new Paragraph(hospitalForm.getDescription1(), font);

        document.add(table);
        document.add(paragraph3);

    }

    private void createHeaderForBillDetail(IpdDetail ipdDetail, Document document) {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{4f, 12f});
        Font font = FontFactory.getFont(FontFactory.TIMES, 20);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        LineSeparator lineSeparator = new LineSeparator(1F, 100F, Color.BLACK, Element.ALIGN_CENTER, -1);

        Paragraph paragraphTitle = new Paragraph(ipdDetail.getHospital().getName(), font);
        paragraphTitle.setAlignment(Element.ALIGN_CENTER);

        Paragraph address = new Paragraph(ipdDetail.getHospital().getDesc(), font);
        address.setAlignment(Element.ALIGN_CENTER);

        Paragraph email = new Paragraph(ipdDetail.getHospital().getEmail(), font);
        email.setAlignment(Element.ALIGN_CENTER);

        Paragraph contactNo = new Paragraph(ipdDetail.getHospital().getContactNo(), font);
        contactNo.setAlignment(Element.ALIGN_CENTER);

        PdfPCell cell1 = new PdfPCell();
        cell1.setBorder(Rectangle.NO_BORDER);
        cell1.addElement(paragraphTitle);
        cell1.addElement(address);
        cell1.addElement(email);
        cell1.addElement(contactNo);
        cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell1.setVerticalAlignment(Element.ALIGN_CENTER);

        table.addCell(cell1);
        document.add(paragraphTitle);

        document.add(address);
        document.add(new Chunk(lineSeparator));
        document.add(email);

        document.add(table);
    }

    private void setStartAndEndDateIfNotAvailable(IpdFindRequest baseRequest) {
        if (ObjectUtils.isEmpty(baseRequest.getStartDate())) {
            Date startDate = dateService.atStartOfDay(new Date());
            baseRequest.setStartDate(dateService.formatDate(startDate, DATEFORMAT));
        } else {
            baseRequest.setStartDate(dateService.convertStringToAnotherFormat(baseRequest.getStartDate(), DATEFORMAT));
        }
        if (ObjectUtils.isEmpty(baseRequest.getEndDate())) {
            Date endDate = dateService.addDays(dateService.atStartOfDay(new Date()), 1);
            baseRequest.setEndDate(dateService.formatDate(endDate, DATEFORMAT));
        } else {
            baseRequest.setEndDate(dateService.convertStringToAnotherFormatEndOfDate(baseRequest.getEndDate(), DATEFORMAT));
        }
    }

    @Override
    public IpdResponseDetails getAllByIpdId(String ipdId) {

        Optional<IpdDetail> optionalIpdDetail = ipdDetailRepository.findById(ipdId);
        if (!optionalIpdDetail.isPresent()) {
            throw new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST);
        }
        IpdDetail ipdDetail = optionalIpdDetail.get();
        Optional<Patient> optionalPatient = patientRepository.findById(ipdDetail.getPatient().getId());
        if (!optionalPatient.isPresent()) {
            throw new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST);
        }
        Patient existedPatient = optionalPatient.get();
        UserProfile existedUserProfile = null;
        User existedUser = null;

        Optional<UserProfile> optionalUserProfile = userProfileRepository.findById(existedPatient.getPersonalDetails().getId());
        if (optionalUserProfile.isPresent()) {
            existedUserProfile = optionalUserProfile.get();
        }
        Optional<User> optionalUser = userRepository.findById(existedUserProfile.getUser().getId());
        if (optionalUser.isPresent()) {
            existedUser = optionalUser.get();
        }
        // Optional<UserProfile> optionalUserProfile=userProfileRepository.fi
        IpdBed ipdBed = null;
        Optional<IpdBed> optionalIpdBed = ipdBedRepository.findByIpdDetailIdAndExitDateNullAndStatusTrue(ipdDetail.getId());
        if (optionalIpdBed.isPresent()) {
            ipdBed = optionalIpdBed.get();
        }
        IpdInsuranceDetail ipdInsuranceDetail = null;
        Optional<IpdInsuranceDetail> optionalIpdInsuranceDetail = ipdInsuranceDetailRepository.findByIpdDetailIdAndStatus(ipdDetail.getId(), Boolean.TRUE);
        if (optionalIpdInsuranceDetail.isPresent()) {
            ipdInsuranceDetail = optionalIpdInsuranceDetail.get();

        }
        IpdInsuranceDetailDto tpaDetails = null;
        Address address = addressRepository.findByUserProfileIdAndForemost(existedUserProfile.getId(), Boolean.TRUE);
        AddressResponseDTO addressForm = new AddressResponseDTO(address);

        IpdResponseDetails ipdDetailResponse = new IpdResponseDetails();
        RegistrationDetails registrationDetails = new RegistrationDetails(ipdDetail);


        List<IpdCareTakerDetail> careTakerDetails = careTakerRepository.findAllByIpdDetailId(ipdDetail.getId());

        PatientResponse personalDetails = new PatientResponse(existedPatient);
        if (ipdInsuranceDetail != null) {
            tpaDetails = new IpdInsuranceDetailDto(ipdInsuranceDetail);
        }
        IpdBedDto bedDetails;
        if (!ipdDetail.getIpdStatus().equals(IpdStatus.ACTIVE)) {
            List<IpdBed> ipdBeds = ipdBedRepository.findByIpdDetailIdOrderByBookDateDesc(ipdId);
            bedDetails = new IpdBedDto(ipdBeds.get(0));
        } else {
            bedDetails = new IpdBedDto(ipdBed);
        }

        List<IpdServiceRecord> serviceRecordList = ipdServiceRepository.findAllByIpdDetailIdAndDefaultServiceTrue(ipdDetail.getId());
        ServiceDetails serviceDetails = new ServiceDetails();
        serviceDetails.setServices(serviceRecordList.stream().map(IpdServiceRecord::getEntityId).collect(Collectors.toList()));

        List<String> ipdAdditionalDoctorsList = ipdAdditonalDoctorRepository.findAllByIpdDetailId(ipdDetail.getId())
                .stream()
                .map(IpdAdditionalDoctors::getDocId)
                .collect(Collectors.toList());

        serviceDetails.setAdditionalDoctors(ipdAdditionalDoctorsList);

        return ipdDetailResponse.builder()
                .registrationDetails(registrationDetails)
                .addressForm(addressForm)
                .personalDetails(personalDetails)
                .tpaDetails(tpaDetails)
                .careTakers(careTakerDetails.stream().map(CareTakerDto::new).collect(Collectors.toList()))
                .serviceDetails(serviceDetails)
                .bedDetail(bedDetails)
                .ipdStatus(ipdDetail.getIpdStatus())
                .wardDetails(ipdDetail.getBedDetails())
                .build();
    }


    @Override
    public ByteArrayInputStream createLabelPdf(String ipdId) throws IOException, ParseException {
        Optional<IpdDetail> optionalIpdDetail = ipdDetailRepository.findById(ipdId);
        if (optionalIpdDetail.isEmpty()) throw new ResourceNotFoundExeception("Ipd does not exist");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        PdfWriter.getInstance(document, outputStream);
        document.open();
        createLabelDataDynamic(optionalIpdDetail.get(), document);
        document.close();
        return new ByteArrayInputStream(outputStream.toByteArray());

    }

    private void createLabelDataDynamic(IpdDetail ipdDetail, Document document) {
        Optional<IpdBed> optBed = ipdBedRepository.findWardIdByIpdDetailIdAndExitDateNull(ipdDetail.getId());
        if (optBed.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.BED_NOT_EXISTS);
        }

        IpdBed bed = optBed.get();
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(20);
        // setting column widths
        table.setWidths(new float[]{10f, 10f});
        table.getDefaultCell().setBorder(1);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        float[] pointColumnWidths1 = {100f, 100f};
        PdfPTable table1 = new PdfPTable(pointColumnWidths1);
        table1.setHorizontalAlignment(Element.ALIGN_LEFT);

        table1.setWidthPercentage(90f);

        // Populating row 1 and adding it to the table
        PdfPCell cell1 = new PdfPCell();
        cell1.setPhrase(new Phrase("Name : ", font));
        table1.addCell(cell1);

        PdfPCell cell2 = new PdfPCell();
        cell2.setPhrase(new Phrase(ipdDetail.getPatient().getPersonalDetails().getFullName(), font));
        table1.addCell(cell2);

        PdfPCell cell3 = new PdfPCell();
        cell3.setPhrase(new Phrase("Ward Detail : ", font));
        table1.addCell(cell3);

        PdfPCell cell4 = new PdfPCell();
        cell4.setPhrase(new Phrase(bed.getWard().getDescription(), font));
        table1.addCell(cell4);

        PdfPCell cell5 = new PdfPCell();
        cell5.setPhrase(new Phrase("Age/Sex : ", font));
        table1.addCell(cell5);
        LocalDate date1 = LocalDate.from(dateService.convertToLocalDateTimeViaInstant(ipdDetail.getPatient().getPersonalDetails().getDob()));
        long years = ChronoUnit.YEARS.between(date1, LocalDate.now());
        PdfPCell cell6 = new PdfPCell();
        cell6.setPhrase(new Phrase(years + "/" + ipdDetail.getPatient().getPersonalDetails().getGender().toString(), font));
        table1.addCell(cell6);

        PdfPCell cell7 = new PdfPCell();
        cell7.setPhrase(new Phrase("Date/Time : ", font));
        table1.addCell(cell7);
        String newDate = dateService.formatDate(ipdDetail.getCreatedDate(), DATEFORMAT);
        PdfPCell cell8 = new PdfPCell();
        cell8.setPhrase(new Phrase(newDate, font));
        table1.addCell(cell8);

        PdfPCell cell9 = new PdfPCell();
        cell9.setPhrase(new Phrase("Mobile number  : ", font));
        table1.addCell(cell9);

        PdfPCell cell10 = new PdfPCell();
        cell10.setPhrase(new Phrase(ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber(), font));
        table1.addCell(cell10);
        float[] pointColumnWidths2 = {130f, 130f};
        PdfPTable table2 = new PdfPTable(pointColumnWidths2);
        table2.setWidthPercentage(100f);
        table2.getDefaultCell().setBorder(Rectangle.NO_BORDER);
        PdfPCell p1 = new PdfPCell();
        p1.addElement(table1);
        p1.setBorder(0);

        table2.addCell(p1);
        PdfPCell p2 = new PdfPCell();
        p2.addElement(table1);
        p2.setBorder(0);
        table2.addCell(p2);
        Paragraph p = new Paragraph();
        p.setSpacingAfter(10f);
        for (int i = 1; i < 9; i++) {
            document.add(table2);
            document.add(p);
        }
    }

    public Double getPaidAmountByIpdDetail(String ipdDetailId) {
        Double sum = 0d;
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdDetailId).orElseThrow(() -> new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST));
        List<OrderDto> orderDto = orderRepository.findAllOrderByEntityId(ipdDetail.getId());
        List<TransactionDto> transaction = transactionRepository.getAllTransactionOfOrderIn(orderDto.stream().map(OrderDto::getId).collect(Collectors.toList()));
        if (transaction != null && !transaction.isEmpty()) {
            sum += transaction.stream().filter(obj -> obj.getTransactionType().equals(TransactionType.CREDIT.name())).mapToDouble(TransactionDto::getAmount).sum();
            sum += transaction.stream().filter(obj -> obj.getTransactionType().equals(TransactionType.DEBIT.name())).mapToDouble(TransactionDto::getAmount).sum();
        }
        return sum;
    }

    @Override
    public IpdResponse getIpdResponse(String ipdId) {
        IpdDetail ipdDetail = ipdDetailRepository.findByIdAndStatus(ipdId, Boolean.TRUE);
        if (ipdDetail == null) {
            throw new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST);
        }
        IpdBed ipdBed = ipdBedRepository.findByIpdDetailIdAndExitDateNullAndStatusTrue(ipdDetail.getId()).orElseThrow(() -> new ResourceNotFoundExeception("Ipd Bed Details does not exist"));
        return IpdResponse.builder()
                .ipdId(ipdDetail.getId())
                .ipdNo(ipdDetail.getIpdNumber())
                .patientId(ipdDetail.getPatient().getId())
                .patientName(ipdDetail.getPatient().getPersonalDetails().getFirstName() + " " + ipdDetail.getPatient().getPersonalDetails().getLastName())
                .doctorId(ipdDetail.getDoctor().getId())
                .wardId(ipdBed.getWard().getId())
                .wardName(ipdBed.getWard().getValue())
                .bedNumber(ipdBed.getBed().getBedNumber())
                .bedId(ipdBed.getBed().getId())
                .roomNumber(ipdBed.getRoom().getRoomNumber())
                .roomId(ipdBed.getRoom().getId())
                .totalAmount(HealthCareUtils.formatAmount(calculateTotalBillForIpd(ipdDetail.getId())))
                .paidAmount(HealthCareUtils.formatAmount(getPaidAmountByIpdDetail(ipdDetail.getId())))
                .uhidNo(ipdDetail.getPatient().getUhid())
                .createdDate(ipdDetail.getCreatedDate())
                .regDate(ipdDetail.getRegDateTime())
                .ipdStatus(ipdDetail.getIpdStatus())
                .build();

    }

    @Override
    @Transactional
    public String depositAdvance(IpdAdvanceDepositRequest ipdAdvanceDepositRequest) {

        if (ipdAdvanceDepositRequest.getAmount() <= 0) {
            throw new RuntimeException("Please enter amount greater than 0 to proceed");
        }
        if (!ipdDetailRepository.existsByIpdNumberAndStatus(ipdAdvanceDepositRequest.getIpdNumber(), Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST);
        }

        IpdDetail ipd = ipdDetailRepository.findByIpdNumber(ipdAdvanceDepositRequest.getIpdNumber()).get();
        if (!ipd.getIpdStatus().equals(IpdStatus.ACTIVE)) {
            throw new ResourceNotFoundExeception("Ipd is not active");
        }
        Order order = orderService.generateReceipt(ipd, ipdAdvanceDepositRequest.getAmount());
        IpdAdvance ipdAdvance = IpdAdvance.builder()
                .amount(ipdAdvanceDepositRequest.getAmount())
                .ipdDetail(ipd)
                .hospital(ipd.getHospital())
                .order(order)
                .status(true)
                .build();

        ipdAdvanceRepository.save(ipdAdvance);

        Double advance = ipdAdvanceRepository.getSumOfAdvanceByIpdId(ipd.getId());
        ipd.setAdvanceAmount(advance);

        ipdDetailRepository.save(ipd);

        return order.getId();
    }

    @Transactional
    private IpdDetail getUpdatedIPD(IpdRequest ipdRequest) {
        boolean isEdit = !ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getIpdId());

        if (isEdit && !ipdDetailRepository.existsByIdAndStatus(ipdRequest.getRegistrationDetails().getIpdId(), Boolean.TRUE)) {
            throw new ResourceNotFoundExeception("No IPD exists for the id.");
        }

        // Check if we have patient id and it's a valid one
        if (
                !ObjectUtils.isEmpty(ipdRequest.getPersonalDetails().getId()) &&
                        !patientRepository.existsByIdAndStatus(ipdRequest.getPersonalDetails().getId(), Boolean.TRUE)
        ) {
            throw new ResourceNotFoundExeception(Message.INVALID_PATIENT_ID);
        }
        Patient patient = null;
        IpdDetail ipdDetail = null;
        // if edit is true then fetch ipd from db
        if (isEdit) {
            ipdDetail = ipdDetailRepository.findByIdAndStatus(ipdRequest.getRegistrationDetails().getIpdId(), Boolean.TRUE);
            patient = ipdDetail.getPatient();
            this.updatePatient(ipdRequest.getPersonalDetails());
            this.saveAndUpdateAddress(ipdRequest.getAddressForm(), patient.getPersonalDetails());
            IpdBedDto ipdBedDtoDetail = ipdRequest.getBedDetail();
            String bedDetails = getIpdBedDetails(ipdDetail.getId(), ipdBedDtoDetail);

            if(!ObjectUtils.isEmpty(bedDetails)) {
                ipdDetail.setBedDetails(bedDetails);
            }

        } else {
            // If we have patient id at this point it will be a valid one so need to fetch from db
            if (!ObjectUtils.isEmpty(ipdRequest.getPersonalDetails().getId())) {
                patient = Patient.builder().id(ipdRequest.getPersonalDetails().getId()).build();
            } else {
                // Fetch Existing patients Mobile number
                List<Patient> patients = patientRepository.findAllByPersonalDetailsUserMobileNumber(ipdRequest.getPersonalDetails().getMobileNumber());

                // Check if any record math with incoming request if yes throw Exception for confirmation
                boolean isPatientExistsWithSameName = patients.size() > 0 &&
                        patients.stream().anyMatch(p -> p.getPersonalDetails().getFirstName().equals(ipdRequest.getPersonalDetails().getFirstName()));
                if (isPatientExistsWithSameName) {
                    throw new PatientExistWithMobileNumberAndNameException();
                }

                // No valid patient found in db for incoming request
                // If no valid Patient then there will be nore valid User Profile
                // Check for user with incoming mobile number if exist fetch one or else create new customer
                boolean isUserExists = userRepository.existsByMobileNumberIgnoreCase(ipdRequest.getPersonalDetails().getMobileNumber());
                User user = isUserExists ?
                        userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(ipdRequest.getPersonalDetails().getMobileNumber()).get() :
                        saveUser(ipdRequest, Organisation.builder().id(ipdRequest.getOrganisationId()).build());

                // Create user Profile
                UserProfile userProfile = getUserProfile(ipdRequest.getPersonalDetails(), user);

                this.saveAndUpdateAddress(ipdRequest.getAddressForm(), userProfile);
                // Create Patient
                patient = getPatient(userProfile, ipdRequest);
            }
        }

        // Check for existing IPD for the patient
        if (!isEdit && ipdDetailRepository.existsByPatientAndIpdStatusAndStatus(patient, IpdStatus.ACTIVE, Boolean.TRUE)) {
            throw new InvalidStateException("IPD for the patient is already exists");
        }

        // To-Do: Check for exiting OPD id there then closed it

        // Save or update the IPD Details
        ipdDetail = getUpdateIpdDetails(ipdRequest, patient);

        // Check And Save Insurance
        if (
                ipdRequest.getRegistrationDetails().getPaymentType() != null &&
                        ipdRequest.getRegistrationDetails().getPaymentType().equals(PaymentType.TPA)
        ) {
            IpdInsuranceDetail ipdInsuranceDetail = this.getInsurance(ipdRequest, ipdDetail);
            if (ipdInsuranceDetail != null) {
                ipdInsuranceDetailRepository.save(ipdInsuranceDetail);
            }

            ipdDetail.setInsuranceDetail(ipdInsuranceDetail);
        }

        ipdDetail = ipdDetailRepository.save(ipdDetail);

        this.saveOrUpdateInsuranceDetails(ipdDetail, ipdRequest);

        if (!isEdit) {
            IpdBedDto ipdBedDto = ipdRequest.getBedDetail();
            ipdBedDto.setIpdDetailId(ipdDetail.getId());
            ipdBedDto.setHospitalId(ipdRequest.getHospitalId());
            ipdBedDto.setOrganisationId(ipdRequest.getOrganisationId());
            ipdBedDto.setPatientId(ipdDetail.getPatient().getId());
            Date roomStartDate;
            if (!ObjectUtils.isEmpty(ipdRequest.getRegistrationDetails().getRegDateTime())) {
                roomStartDate = ipdRequest.getRegistrationDetails().getRegDateTime();
            } else {
                roomStartDate = new Date();
            }
            ipdBedDto.setBookDate(roomStartDate);
            IpdBed bed = getIpdBed(ipdBedDto);
            ipdDetail.setBedDetails(bed.getWard().getValue() + "," + bed.getRoom().getRoomNumber() + "," + bed.getBed().getBedNumber());

        }

        // Save Care Takers Details
        saveOrUpdateCareTakers(ipdRequest, ipdDetail);


        return ipdDetailRepository.save(ipdDetail);
    }

    @Transactional
    private void addServiceToIpd(IpdRequest ipdRequest, String ipdId) {
        IpdDetail ipd = ipdDetailRepository.findByIdAndStatus(ipdId, Boolean.TRUE);
        Doctor doctor = doctorRepository.findByIdAndStatusTrue(ipd.getDoctor().getId()).get();
        List<ServiceMasterResponse> serviceMasterList = serviceRepository.findByServiceTypeAndStatusTrue(ipd.getHospital().getId(), PatientServiceType.IPD);
        if (serviceMasterList.size() <= 0) {
            throw new ResourceNotFoundExeception("No master data is there to create a opd.");
        }

        ServiceMasterResponse serviceMasterIpd = serviceMasterList.get(Integer.valueOf(0));
        List<PatientServiceDetail> patientServiceDetailList = new ArrayList<>();
        patientServiceDetailList.add(PatientServiceDetail.builder()
                .opdId(null)
                .ipdId(ipd.getId())
                .patientServiceType(PatientServiceType.IPD)
                .qty(Integer.valueOf(1))
                .doctorId(ipd.getDoctor().getId())
                .entityId(serviceMasterIpd.getId())
                .charges(serviceMasterIpd.getIpdCharges())
                .defaultService(false)
                .departmentId(serviceMasterIpd.getDepartmentId())
                .endDate(null)
                .procedureName(serviceMasterIpd.getServiceName())
                .discountAuthority(null)
                .discount(Double.valueOf(0))
                .build());


        if (ipdRequest.getServiceDetails().getServices() != null) {
            ipdRequest.getServiceDetails().getServices().forEach(ipdDefServices -> {
                Optional<Service> optionalServiceMaster = serviceRepository.findById(ipdDefServices);
                if (!optionalServiceMaster.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_SERVICE_ID);
                }
                Service service = optionalServiceMaster.get();
                patientServiceDetailList.add(PatientServiceDetail.builder()
                        .opdId(null)
                        .ipdId(ipd.getId())
                        .patientServiceType(PatientServiceType.IPD)
                        .qty(Integer.valueOf(1))
                        .doctorId(ipd.getDoctor().getId())
                        .entityId(ipdDefServices)
                        .charges(service.getIpdCharges())
                        .defaultService(false)
                        .departmentId(service.getDepartmentId())
                        .endDate(new Date())
                        .procedureName(service.getServiceName())
                        .discountAuthority(null)
                        .discount(Double.valueOf(0))
                        .build());
            });
        }

        List<ServiceMasterResponse> serviceMasterListRoomDep = serviceRepository.findByServiceTypeAndStatusTrue(ipd.getHospital().getId(), PatientServiceType.ROOM_DETAIL);
        if (serviceMasterListRoomDep.size() <= 0) {
            throw new ResourceNotFoundExeception("No master data for Room Allotment is there to create ipd.");
        }
        ServiceMasterResponse serviceMasterIpdRoomDep = serviceMasterListRoomDep.get(Integer.valueOf(0));

        // Save the bed for patient
        Optional<IpdBed> optionalIpdBed = ipdBedRepository.findByIpdDetailIdAndExitDateNullAndStatusTrue(ipd.getId());

        if(optionalIpdBed.isPresent()) {
            IpdBed ipdBed = optionalIpdBed.get();
            patientServiceDetailList.add(PatientServiceDetail.builder()
                    .opdId(null)
                    .ipdId(ipd.getId())
                    .patientServiceType(PatientServiceType.ROOM_DETAIL)
                    .recurring(Boolean.TRUE)
                    .qty(Integer.valueOf(1))
                    .doctorId(ipd.getDoctor().getId())
                    .entityId(ipdBed.getId())
                    .charges(ipdBed.getRoom().getCharges())
                    .defaultService(Boolean.TRUE)
                    .departmentId(serviceMasterIpdRoomDep.getDepartmentId())
                    .endDate(null)
                    .procedureName(serviceMasterIpdRoomDep.getServiceName())
                    .discountAuthority(null)
                    .discount(Double.valueOf(0))
                    .startDate(ipdRequest.getRegistrationDetails().getRegDateTime())
                    .build());
        }



        PatientService patientServiceRequest = PatientService.builder()
                .patientServiceMode(PatientServiceMode.IPD)
                .opdId(null)
                .ipdId(ipd.getId())
                .patientId(ipd.getPatient().getId())
                .hospitalId(ipd.getHospital().getId())
                .organisationId(ipd.getHospital().getOrganisation().getId())
                .patientServiceDetailList(patientServiceDetailList)
                .paymentInfo(null)
                .build();

        patientService.addPatientService(patientServiceRequest);
    }

    @Transactional
    private User saveUser(IpdRequest ipdRequest, Organisation organisation) {
        String userId = HealthCareUtils.createUniqueId(new Date().toString() + UUID.randomUUID());
        User user = User.builder()
                .id(userId)
                .mobileNumber(ipdRequest.getPersonalDetails().getMobileNumber())
                .password(passwordEncoder.encode("welcome@123"))
                .nextStep("DASHBOARD")
                .username(ipdRequest.getPersonalDetails().getFirstName())
                .status(true)
                .organisation(organisation)
                .build();
        return userRepository.save(user);
    }

    private IpdInsuranceDetail getInsurance(IpdRequest ipdRequest, IpdDetail ipdDetail) {
        if (ObjectUtils.isEmpty(ipdRequest.getTpaDetails()) || (!ObjectUtils.isEmpty(ipdRequest.getTpaDetails()) && ipdRequest.getTpaDetails().isInsurance())) {
            return null;
        }


        if (ipdDetail.getPaymentType().equals(PaymentType.TPA)) {
            IpdInsuranceDetail ipdInsuranceDetail = new IpdInsuranceDetail(ipdRequest.getTpaDetails());
            ipdInsuranceDetail.setIpdDetail(ipdDetail);

            return ipdInsuranceDetail;
        }

        return null;
    }

    private int getExistingIpd(String hospitalId) {
        String ipdNumber = "";
        int ipd = 0;
        Integer ipdCount = ipdDetailRepository.getIpdCountByHospitalId(hospitalId);
        if (ipdCount > 0) {
            PageRequest pagination = PageRequest.of(Integer.valueOf(0), Integer.valueOf(1));
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.ASC, "createdDate")));
            Page<IpdPageResponse> ipdPageResponse = ipdDetailRepository.getIpdNumber(hospitalId, pagination);
            if (ipdPageResponse.getContent() == null || ipdPageResponse.getContent().size() <= 0) {
                //  throw new ResourceNotFoundExeception("Please add a doctor to continue");
            }
            ipdNumber = ipdPageResponse.getContent().get(Integer.valueOf(0)).getIpdNo();
            String separator = "-";
            int sepPos = ipdNumber.indexOf(separator);
            ipdNumber = ipdNumber.substring(sepPos + separator.length());

            ipd = Integer.parseInt(ipdNumber);
        } else {
            ipd = 000000;
        }

        return ipd;
    }

    @Override
    public BillEstimateResponse getEstimateBill(String id, Optional<String> startDate, Optional<String> endDate) {
        if (!ipdDetailRepository.existsByIdAndStatus(id, Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST);
        }
        IpdDetail ipd = ipdDetailRepository.findByIdAndStatus(id, Boolean.TRUE);
        List<PatientServiceRecordDTO> patientServices = patientService.getAllServiceByIPD(ipd);
        Double discount = Double.valueOf(0);
        Double netAmount = Double.valueOf(0);
        for (PatientServiceRecordDTO patientService : patientServices) {

            if (patientService.getPatientServiceType().equals(PatientServiceType.ROOM_DETAIL)) {
                Optional<IpdBed> optionalIpdBed = ipdBedRepository.findById(patientService.getEntityId());
                IpdBed ipdBed = optionalIpdBed.get();
                Double roomEstimation = this.getRoomEstimation(ipdBed);
                long roomQty = this.getRoomQty(ipdBed);
                discount += patientService.getDiscount();
                netAmount += (roomEstimation - patientService.getDiscount());

                patientService.setAmount(roomEstimation);
                patientService.setQty((int) roomQty);
                patientService.setNetAmount(roomEstimation - patientService.getDiscount());

                patientService.setServiceDescription(ipdBed.getWard().getValue() + "," + ipdBed.getRoom().getRoomNumber() + ","
                        + ipdBed.getBed().getBedNumber());

                continue;
            }

            Double serviceDiscount = Double.valueOf(0);
            Double serviceAmount = Double.valueOf(0);
            if (patientService.getRecurring()) {
                long diffInMills = new Date().getTime() - patientService.getCreatedDate().getTime();
                long diff = TimeUnit.DAYS.convert(diffInMills, TimeUnit.MILLISECONDS);
                if (diff == Long.valueOf(0)) {
                    serviceAmount = patientService.getAmount();
                    patientService.setQty((int) diff);
                } else {
                    serviceAmount = (patientService.getCharges() * diff);
                }
            } else {
                serviceAmount = patientService.getAmount();
            }

            serviceDiscount = patientService.getDiscount();
            discount += serviceDiscount;
            netAmount += (serviceAmount - patientService.getDiscount());

            patientService.setAmount(serviceAmount);
            patientService.setNetAmount(serviceAmount - patientService.getDiscount());
        }

        Double advance = ipdAdvanceRepository.findAllByIpdDetailAndStatus(ipd, Boolean.TRUE).stream().reduce(0.0, (sum, a) -> sum + a.getAmount(), Double::sum);

        return BillEstimateResponse.builder()
                .ipdId(ipd.getId())
                .ipdNumber(ipd.getIpdNumber())
                .receivedAmount(advance)
                .patientResponse(new PatientResponse(ipd.getPatient()))
                .balance(netAmount - advance)
                .patientServices(patientServices)
                .estimatedAmount(netAmount)
                .estimatedDiscount(discount)
                .ipdRegistrationDate(ipd.getRegDateTime())
                .build();
    }

    private Double getRoomEstimation(IpdBed bed) {

        Double roomAmount = Double.valueOf(0);

        Double dayCharge = ObjectUtils.isEmpty(bed.getDayCharge()) ? bed.getBed().getRoom().getCharges() : bed.getDayCharge();
        Date startDate = bed.getBookDate();
        Date endDate = ObjectUtils.isEmpty(bed.getExitDate()) ? new Date() : bed.getExitDate();
        long diffInMills = endDate.getTime() - startDate.getTime();
        long diff = TimeUnit.DAYS.convert(diffInMills, TimeUnit.MILLISECONDS);
        if (diff == Long.valueOf(0)) {
            roomAmount = dayCharge;
        } else {
            roomAmount = dayCharge * diff;
        }

        return roomAmount;
    }


    private long getRoomQty(IpdBed ipdBed) {
        long diff = 0;
        Date starDate = ipdBed.getBookDate();
        Date endDate = ObjectUtils.isEmpty(ipdBed.getExitDate()) ? new Date() : ipdBed.getExitDate();
        long diffInMills = endDate.getTime() - starDate.getTime();
        diff = TimeUnit.DAYS.convert(diffInMills, TimeUnit.MILLISECONDS);
        if (diff == Long.valueOf(0)) {
            diff = 1;
        }

        return diff;
    }

    private void updatePatient(CreatePersonalDetailRequest personalDetailsRequest) {
        PatientUpdateRequest updateRequest = PatientUpdateRequest.builder()
                .firstName(personalDetailsRequest.getFirstName())
                .avatar(personalDetailsRequest.getAvatar())
                .lastName(personalDetailsRequest.getLastName())
                .aadharNumber(personalDetailsRequest.getAadharCard())
                .email(personalDetailsRequest.getEmail())
                .salutation(personalDetailsRequest.getSalutation())
                .dob(personalDetailsRequest.getDob())
                .gender(personalDetailsRequest.getGender())
                .maritalStatus(personalDetailsRequest.getMaritalStatus())
                .fatherOrSpouseName(personalDetailsRequest.getFatherOrSpouseName())
                .categoryId(personalDetailsRequest.getCategoryId())
                .build();

        patientService.updatePatient(personalDetailsRequest.getId(), updateRequest);
    }

    @Transactional
    private Address saveAndUpdateAddress(CreateAddressRequest addressRequest, UserProfile userProfile) {
        Address address = Address.builder()
                .id(ObjectUtils.isEmpty(addressRequest.getId()) ? UUID.randomUUID().toString() : addressRequest.getId())
                .zipcode(addressRequest.getZipcode())
                .addressLine(addressRequest.getAddressLine())
                .landmark(addressRequest.getLandmark())
                .foremost(Boolean.TRUE)
                .city(City.builder().id(Long.valueOf(addressRequest.getCity())).build())
                .status(true)
                .state(State.builder().id(Long.valueOf(addressRequest.getState())).build())
                .country(Country.builder().id(Long.valueOf(addressRequest.getCountry())).build())
                .userProfile(userProfile)
                .build();

        return addressRepository.save(address);
    }

    @Override
    public List<TPADropDownDTO> getAllTPA(CommonRequestParam requestParam) {
        List<TPADropDownDTO> optionalTpaList = tpaRepository.getAllTpaList(requestParam.getHospitalId());

        if (!optionalTpaList.isEmpty()) {
            return optionalTpaList;
        }

        throw new ResourceNotFoundExeception("No TPA Found for this Hospital.");
    }

    @Override
    public BillEstimateResponse getAllServices(String id) {
        if (!ipdDetailRepository.existsByIdAndStatus(id, Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }
        IpdDetail ipdDetail = ipdDetailRepository.findByIdAndStatus(id, Boolean.TRUE);
        Optional<Order> orderOptional = orderRepository.findByEntityIdAndOrderTypeAndStatus(ipdDetail.getId(), OrderType.IPD, Boolean.TRUE);
        Order order = null;
        List<OrderItem> orderItems = new ArrayList<>();
        if (!orderOptional.isEmpty()) {
            order = orderOptional.get();
            orderItems = orderItemRepository.findByOrderId(order.getId());
        }

        BillEstimateResponse billEstimate = this.getEstimateBill(ipdDetail.getId(), Optional.of(""), Optional.of(""));

        List<PatientServiceRecordDTO> appliedServices = billEstimate.getPatientServices();

        for (PatientServiceRecordDTO service : appliedServices) {
            OrderItem orderItem = orderItems.stream().filter(o -> o.getEntityId().equals(service.getId())).findAny().orElse(null);
            if (orderItem != null) {
                service.setOrderItemId(orderItem.getId());
                service.setNetAmount(orderItem.getFinalAmount());
                service.setAmount(orderItem.getAmount());
                service.setCharges(orderItem.getCharges());
                service.setDiscount(orderItem.getDiscount());
                service.setDiscountAuthority(ObjectUtils.isEmpty(orderItem.getDiscountAuthority()) ? null : orderItem.getDiscountAuthority().getId());
                service.setQty(orderItem.getQuantity());
                service.setCreatedDate(orderItem.getCreatedDate());
            } else {
                if (orderItems.size() > 0) {
                    service.setDeleted(Boolean.TRUE);
                }
            }
        }

        if (order != null) {
            billEstimate.setOrderId(order.getId());
            billEstimate.setEstimatedAmount(order.getNetAmount());
            billEstimate.setOrderDate(order.getOrderDate());
            billEstimate.setOrderStatus(order.getOrderStatus());
            if (!ObjectUtils.isEmpty(order.getDiscountAuthority())) {
                billEstimate.setOrderDiscountAuthorityId(order.getDiscountAuthority().getId());
                billEstimate.setOrderDiscount(order.getDiscount());
            }

        } else {
            billEstimate.setOrderDate(new Date());
        }

        return billEstimate;
    }

    @Override
    @Transactional
    public String createInvoice(IpdBill ipdBill) {
        if (!ipdDetailRepository.existsByIdAndStatus(ipdBill.getIpdId(), Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }
        IpdDetail ipd = ipdDetailRepository.findByIdAndStatus(ipdBill.getIpdId(), Boolean.TRUE);
        boolean isEdit = false;
        Optional<Order> orderOptional = orderRepository.findByEntityIdAndOrderTypeAndStatus(ipd.getId(), OrderType.IPD, Boolean.TRUE);
        isEdit = !orderOptional.isEmpty();
        Order order = null;
        if (isEdit) {
            order = orderOptional.get();
        } else {
            order = Order.builder()
                    .id(String.valueOf(UUID.randomUUID()))
                    .receiptNo(orderService.getOrderNo(ipd.getHospital().getId()))
                    .orderStatus(OrderStatus.ACTIVE)
                    .orderType(OrderType.IPD)
                    .entityId(ipd.getId())
                    .status(true)
                    .hospital(ipd.getHospital())
                    .organisation(ipd.getHospital().getOrganisation())
                    .userProfile(ipd.getPatient().getPersonalDetails())
                    .build();
        }
        order.setNetAmount(ipdBill.getOrderNetAmount());
        order.setTotalAmount(ipdBill.getOrderAmount());
        order.setDiscount(ipdBill.getOrderDiscount());
        order.setDiscountAuthority(ObjectUtils.isEmpty(ipdBill.getOrderDiscountAuthority()) ? null : DiscountAuthority.builder().id(ipdBill.getOrderDiscountAuthority()).build());
        order.setPaidAmount(ipdBill.getPaidAmount());
        order.setOrderDate(ipdBill.getOrderDate());
        order = orderRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        List<IpdBillItem> billItemsToBeCreatedOrUpdated = ipdBill.getBillItems().stream().filter(ipdBillItem -> !ipdBillItem.isDeleted()).collect(Collectors.toList());
        List<IpdBillItem> billItemsToBeDeleted = ipdBill.getBillItems().stream().filter(ipdBillItem -> ipdBillItem.isDeleted()).collect(Collectors.toList());

        // Add or Update bill items
        for (IpdBillItem bill : billItemsToBeCreatedOrUpdated) {
            orderItems.add(this.createOrUpdateOrderItem(ipd, bill, order));
        }

        // Remove bill Items
        for (IpdBillItem bill : billItemsToBeDeleted) {
            if (ObjectUtils.isEmpty(bill.getOrderItemId())) {
                continue;
            }
            orderItemRepository.delete(OrderItem.builder().id(bill.getOrderItemId()).build());
            orderItems.add(this.createOrUpdateOrderItem(ipd, bill, order));
        }

        orderItems = orderItemRepository.saveAll(orderItems);

        ipd.setIpdStatus(IpdStatus.BILL_GENERATED);
        ipdDetailRepository.save(ipd);

        return order.getId();
    }

    private OrderItem createOrUpdateOrderItem(IpdDetail ipd, IpdBillItem billItem, Order order) {
        PatientServiceRecord patientService = patientServiceRepository.findByIdAndStatus(billItem.getServiceId(), Boolean.TRUE);
        boolean isEdit = !ObjectUtils.isEmpty(billItem.getOrderItemId());
        OrderItem orderItem = OrderItem.builder()
                .id(!isEdit ? String.valueOf(UUID.randomUUID()) : billItem.getOrderItemId())
                .order(order)
                .entityId(patientService.getId())
                .doctor(ipd.getDoctor())
                .discountAuthority(!ObjectUtils.isEmpty(billItem.getDiscountAuthorityId()) ? DiscountAuthority.builder().id(billItem.getDiscountAuthorityId()).build() : null)
                .serviceType(patientService.getPatientServiceType())
                .charges(billItem.getCharges())
                .finalAmount(billItem.getNetAmount())
                .procedureName(patientService.getProcedureName())
                .discount(billItem.getDiscount())
                .amount(billItem.getAmount())
                .quantity(billItem.getQuantity())
                .status(true)
                .build();
        if (ObjectUtils.isEmpty(patientService.getOrderId())) {
            patientService.setOrderId(order.getId());
        }
        return orderItem;
    }

}
