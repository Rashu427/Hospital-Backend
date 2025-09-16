package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.*;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.entity.Package;
import com.nexdew.sum.healthcare.exception.InvalidStateException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.scheduler.SchedulerService;
import com.nexdew.sum.healthcare.service.*;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class PatientServiceImpl implements IPatientService {

    private final PatientRepository patientRepository;
    private final OpdRepository opdRepository;
    private final PatientLabTestRepository patientLabTestRepository;
    private final OrganisationRepository organisationRepository;
    private final LabTestRepository labTestRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final DoctorAppointmentRepository doctorAppointmentRepository;
    private final BranchRepository branchRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorSlotRepository doctorSlotRepository;
    private final DateService dateService;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final ControlUnitRepository controlUnitRepository;
    private final SchedulerService schedulerService;
    private final Scheduler scheduler;
    private final ServiceRepository serviceRepository;
    private final PatientServiceRepository patientServiceRepository;
    private final BedRepository bedRepository;
    private final PackageRepository packageRepository;
    private final DiscountAuthorityRepository discountAuthorityRepository;
    private final IOrderService orderInvoiceService;
    private final AddressRepository addressRepository;

    @PersistenceContext
    EntityManager entityManager;

    @Override
    public PatientResponse getPatientById(String id) throws ResourceNotFoundExeception {
        Optional<Patient> patientOptional = patientRepository.findById(id);
        if (patientOptional.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST);
        }
        Patient patient = patientOptional.get();

        return new PatientResponse(patient);
    }

    @Override
    public PatientResponse getPatientByUhid(String hospitalId, String uhid) throws ResourceNotFoundExeception {
        PatientResponse patientResponse = patientRepository.getPatientByUhid(hospitalId, uhid);
        if (patientResponse == null) {
            throw new ResourceNotFoundExeception(Message.INVALID_UHID);
        }

        AddressResponseDTO addressResponseDTO = addressRepository.findByUserProfile(patientResponse.getUserProfileId());
        patientResponse.setAddress(addressResponseDTO);

        return patientResponse;
    }

    @Override
    public String getNewUhid(String hospitalId) {
        if(!branchRepository.existsByIdAndStatus(hospitalId, Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        Branch hospital = branchRepository.findById(hospitalId).get();
        int existingUhid = getExistingUhid(hospitalId);

        Organisation organisation = organisationRepository.findById(hospital.getOrganisation().getId()).get();

        String prefix = HealthCareUtils.getPrefix(organisation);
        String suffix = HealthCareUtils.getSuffix(existingUhid);

        String newUhid = prefix + suffix;

        while(patientRepository.existsByUhidAndBranchId(newUhid, hospitalId)) {
            existingUhid++;
            newUhid = prefix + HealthCareUtils.getSuffix(existingUhid);
        }

        return newUhid;
    }

    private int getExistingUhid(String hospitalId) {
        String uhid = "";
        int uhidNo=0;
        Integer patientCount = patientRepository.getPatientCountByHospitalId(hospitalId);
        if (patientCount > 0) {
            PageRequest pagination = PageRequest.of(Integer.valueOf(0), Integer.valueOf(1));
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.ASC, "createdDate")));
            Page<PatientResponse> patientResponses = patientRepository.getPatientUhid(hospitalId, pagination);
            if (patientResponses.getContent() == null || patientResponses.getContent().size() <= 0) {
                return 000000;
            }

            uhid = patientResponses.getContent().get(Integer.valueOf(0)).getUhid();

            String separator ="-";
            int sepPos = uhid.indexOf(separator);
            uhid = uhid.substring(sepPos + separator.length());
            uhidNo = Integer.parseInt(uhid);
        } else {
            uhidNo=000000;
        }

        return uhidNo;
    }

    @Override
    public String createAppointmentForPatient(AppointmentRequest appointmentRequest) throws SchedulerException {
        Branch branch = branchRepository.findById(appointmentRequest.getHospitalId()).orElse(null);
        if (branch == null) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        Doctor doctor = doctorRepository.findById(appointmentRequest.getDoctorId()).orElse(null);
        if (doctor == null) {
            throw new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST);
        }

        DoctorSlot doctorSlot = doctorSlotRepository.findById(appointmentRequest.getDoctorSlotId()).orElse(null);
        if (doctorSlot == null) {
            throw new ResourceNotFoundExeception(Message.DOCTOR_SLOT_NOT_EXIST);
        }

        appointmentRequest.setAppointmentDate(dateService.atStartOfDay(appointmentRequest.getAppointmentDate()));

        Boolean isEdit = false;
        if (appointmentRequest.getId() != null) {
            isEdit = true;

            if (!doctorAppointmentRepository.existsById(appointmentRequest.getId())) {
                throw new ResourceNotFoundExeception("Invalid appointment");
            }
        }

        if (Boolean.FALSE.equals(isEdit)) {
            if (doctorAppointmentRepository.existsByAppointmentDateAndAppointmentNumberAndHospitalIdAndStatusTrue(appointmentRequest.getAppointmentDate(), appointmentRequest.getAppointmentNumber(), appointmentRequest.getHospitalId())) {
                throw new InvalidStateException(Message.APPOINTMENT_NUMBER_ALREADY_EXISTS);
            }
            //NO double appointment for a mobile number in a day (TBD)
            if (doctorAppointmentRepository.existsByAppointmentDateAndMobileNumberAndDoctorIdAndStatusTrue(appointmentRequest.getAppointmentDate(), appointmentRequest.getMobileNumber(), appointmentRequest.getDoctorId())) {
                throw new InvalidStateException(Message.APPOINTMENT_ALREADY_BOOKED_PATIENT);
            }
            //already appointment should not be there for that doctor
            if (doctorAppointmentRepository.existsByAppointmentStartTimeAndAppointmentEndTimeAndDoctorIdAndStatusTrue(appointmentRequest.getAppointmentStartTime(), appointmentRequest.getAppointmentEndTime(), appointmentRequest.getDoctorId())) {
                throw new InvalidStateException(Message.APPOINTMENT_ALREADY_BOOKED_SLOT);
            }
        }
        String uuid = Boolean.TRUE.equals(isEdit) ? appointmentRequest.getId() : UUID.randomUUID().toString();
        DoctorAppointment doctorAppointment = doctorAppointmentRepository.save(DoctorAppointment.builder().id(uuid).appointmentDate(appointmentRequest.getAppointmentDate())
                .appointmentEndTime(appointmentRequest.getAppointmentEndTime())
                .appointmentNumber(appointmentRequest.getAppointmentNumber())
                .appointmentInfo(appointmentRequest.getAppointmentInfo())
                .appointmentStartTime(appointmentRequest.getAppointmentStartTime())
                .hospital(branch).dob(appointmentRequest.getDob()).doctor(doctor)
                .patientName(appointmentRequest.getFirstName()).mobileNumber(appointmentRequest.getMobileNumber())
                .fatherOrSpouseName(appointmentRequest.getFatherOrSpouseName())
                .lastName(appointmentRequest.getLastName())
                .doctorSlot(doctorSlot)
                .appointmentStatus(SlotBookingEnum.IN_PROGRESS)
                .status(true).gender(appointmentRequest.getGender()).salutation(appointmentRequest.getSalutation()).build());

        if (Boolean.FALSE.equals(isEdit)) {
            JobDetail jobDetail = schedulerService.buildJobDetail(doctorAppointment);
            Trigger trigger = schedulerService.buildTrigger(jobDetail, appointmentRequest.getAppointmentEndTime());
            scheduler.scheduleJob(jobDetail, trigger);
        }

        return uuid;
    }

    @Override
    @Transactional
    public String cancelAppointment(CancelAppointment cancelAppointment) {
        if (!doctorAppointmentRepository.existsByIdAndMobileNumber(cancelAppointment.getAppointmentId(), cancelAppointment.getMobileNumber())) {
            throw new ResourceNotFoundExeception(Message.APPOINTMENT_NOT_EXISTS);
        }
        doctorAppointmentRepository.cancelAppointment(cancelAppointment.getAppointmentId());
        return cancelAppointment.getAppointmentId();
    }

    @Override
    public Page<AppointmentResponse> getAppointments(GetAppointmentRequest getAppointmentRequest) {
        PageRequest pagination = PageRequest.of(getAppointmentRequest.getPageNumber(), getAppointmentRequest.getPageSize());
        if (getAppointmentRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(getAppointmentRequest.getSortDirection().toUpperCase()), getAppointmentRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if (ObjectUtils.isEmpty(getAppointmentRequest.getMobileNumber())) {
            getAppointmentRequest.setMobileNumber(null);
        }

        if (ObjectUtils.isEmpty(getAppointmentRequest.getDoctorId())) {
            getAppointmentRequest.setDoctorId(null);
        }

        if (!ObjectUtils.isEmpty(getAppointmentRequest.getPatientName())) {
            getAppointmentRequest.setPatientName(getAppointmentRequest.getPatientName().toLowerCase());
        }

        if (ObjectUtils.isEmpty(getAppointmentRequest.getAppointmentStartDate()) || ObjectUtils.isEmpty(getAppointmentRequest.getAppointmentEndDate())) {
            getAppointmentRequest.setAppointmentStartDate(null);
            getAppointmentRequest.setAppointmentEndDate(null);
        }
        GetAppointmentRequest getAppointmentRequest1 = new GetAppointmentRequest();
        getAppointmentRequest1.setHospitalId(getAppointmentRequest.getHospitalId());
        getAppointmentRequest1.setAppointmentNumber(getAppointmentRequest.getAppointmentNumber());
        getAppointmentRequest1.setAppointmentStartDate(getAppointmentRequest.getAppointmentStartDate());
        getAppointmentRequest1.setAppointmentEndDate(getAppointmentRequest.getAppointmentEndDate());
        getAppointmentRequest1.setMobileNumber(getAppointmentRequest.getMobileNumber());
        getAppointmentRequest1.setDoctorId(getAppointmentRequest.getDoctorId());
        getAppointmentRequest1.setPatientName(getAppointmentRequest.getPatientName());

        return doctorAppointmentRepository.findAppointments(
                getAppointmentRequest1,
                pagination
        );
    }

    @Override
    public List<PatientDropdownResponse> getPatientForHospital(String hospitalId) {
        return patientRepository.findByBranchId(hospitalId);
    }

    @Override
    public List<PatientResponse> getAllPatientByMobileNumber(PatientByMobileNumberRequest patientByMobileNumberRequest) {
        List<PatientResponse> patientResponseList = new ArrayList<>();
        if (!branchRepository.existsById(patientByMobileNumberRequest.getHospitalId())) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        Optional<User> optUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(patientByMobileNumberRequest.getMobileNumber());
        if (optUser.isEmpty()) {
            return patientResponseList;
        }
        return patientRepository.getPatientByUserId(optUser.get().getId());
    }

    @Override
    public Page<PatientResponse> getAllPatients(BaseRequest baseRequest) {
        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if (baseRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(baseRequest.getSortDirection().toUpperCase()), baseRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if (ObjectUtils.isEmpty(baseRequest.getMobileNumber())) {
            baseRequest.setMobileNumber(null);
        }

        if (ObjectUtils.isEmpty(baseRequest.getUhidNo())) {
            baseRequest.setUhidNo(null);
        }

        if (ObjectUtils.isEmpty(baseRequest.getStartDate()) || ObjectUtils.isEmpty(baseRequest.getEndDate())) {
            baseRequest.setStartDate(null);
            baseRequest.setEndDate(null);
        }

        return patientRepository.getPatients(
                baseRequest.getHospitalId(),
                baseRequest.getMobileNumber(),
                baseRequest.getSearchString(),
                baseRequest.getUhidNo(),
                baseRequest.getStartDate(),
                baseRequest.getEndDate(),
                pagination);
    }

    @Override
    public void updatePatient(String id, PatientUpdateRequest patientUpdateRequest) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundExeception("Invalid patient id.");
        }

        if (!patientRepository.existsByIdAndStatus(id, Boolean.TRUE)) {
            throw new ResourceNotFoundExeception("Patient has been deleted from the hospital.");
        }

        if (!controlUnitRepository.existsByIdAndStatus(patientUpdateRequest.getCategoryId(), true)) {
            throw new ResourceNotFoundExeception("Invalid category id.");
        }

        Patient patient = patientRepository.findByIdAndStatus(id, true);

        if (patientUpdateRequest.getPreExistingDisease() != null && patientUpdateRequest.getPreExistingDisease().isEmpty()) {
            // To be updated
            // patient.setPreExistingDisease(String.join(",", patientUpdateRequest.getPreExistingDisease()));
//            patientRepository.save(patient);
        }

        UserProfile userProfile = patient.getPersonalDetails();

        userProfile.setFirstName(patientUpdateRequest.getFirstName());
        if (!ObjectUtils.isEmpty(patientUpdateRequest.getAvatar())) {
            userProfile.setAvatar(patientUpdateRequest.getAvatar());
        }
        userProfile.setLastName(patientUpdateRequest.getLastName());
        userProfile.setAadharNumber(patientUpdateRequest.getAadharNumber());
        userProfile.setEmail(patientUpdateRequest.getEmail());
        userProfile.setSalutation(patientUpdateRequest.getSalutation());
        userProfile.setDob(patientUpdateRequest.getDob());
        userProfile.setGender(patientUpdateRequest.getGender());
        userProfile.setMaritalStatus(patientUpdateRequest.getMaritalStatus());
        userProfile.setFatherOrSpouseName(patientUpdateRequest.getFatherOrSpouseName());
        userProfile.setCategory(patientUpdateRequest.getCategoryId() != null ? ControlUnit.builder().id(patientUpdateRequest.getCategoryId()).build() : null);

        userProfileRepository.save(userProfile);
    }

    @Transactional
    @Override
    public Order addPatientService(PatientService patientService) {

        if (!organisationRepository.existsByIdAndStatus(patientService.getOrganisationId(), true)) {
            throw new ResourceNotFoundExeception(Message.NO_ORGANISATION_EXIST);
        }

        if (!branchRepository.existsByIdAndStatus(patientService.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        if (!patientRepository.existsById(patientService.getPatientId())) {
            throw new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST);
        }

        Patient patient = patientRepository.findById(patientService.getPatientId()).get();

        if (
                ObjectUtils.isEmpty(patientService.getPatientServiceMode())
        ) {
            List<PatientServiceRecord> patientServiceRecordList = patientServiceRepository.findByPatientIdAndServiceStatus(patient.getId(), ServiceStatus.ACTIVE)
                    .stream()
                    .filter(patientServiceRecord -> patientServiceRecord.getPatientServiceType().equals(PatientServiceType.IPD) ||
                            patientServiceRecord.getPatientServiceType().equals(PatientServiceType.OPD))
                    .collect(Collectors.toList());

            if (patientServiceRecordList.size() > 1) {
                throw new ResourceNotFoundExeception("Something went wrong. Contact to tech team.");
            }

            if (patientServiceRecordList.size() == 0) {
                patientService.setPatientServiceMode(PatientServiceMode.OTHERS);
                patientService.setOpdId(null);
                patientService.setIpdId(null);
            } else {
                PatientServiceRecord patientServiceRecord = patientServiceRecordList.get(0);
                if (patientServiceRecord.getPatientServiceType().equals(PatientServiceType.IPD)) {
                    patientService.setPatientServiceMode(PatientServiceMode.IPD);
                    patientService.setIpdId(patientServiceRecord.getIpdDetail().getId());
                    patientService.setOpdId(null);
                } else if (patientServiceRecord.getPatientServiceType().equals(PatientServiceType.OPD)) {
                    patientService.setPatientServiceMode(PatientServiceMode.OPD);
                    patientService.setOpdId(patientServiceRecord.getOpd().getId());
                    patientService.setIpdId(null);
                } else {
                    patientService.setPatientServiceMode(PatientServiceMode.OTHERS);
                    patientService.setOpdId(null);
                    patientService.setIpdId(null);
                }
            }

        }

        Order order = null;
        switch (patientService.getPatientServiceMode()) {
            case IPD:
                List<PatientServiceRecord> ipdPatientServiceRecords = this.getPatientServiceRecordList(patientService);
                patientServiceRepository.saveAll(ipdPatientServiceRecords);
                break;
            case OPD:
            case OTHERS:
                if (patientService.getPaymentInfo() == null) {
                    throw new ResourceNotFoundExeception("Payment is necessary to complete the OPD.");
                }
                List<PatientServiceRecord> opdPatientServiceRecords = this.getPatientServiceRecordList(patientService);
                order = this.placeOrderForService(opdPatientServiceRecords, patientService);
                Order finalOrder = order;
                List<PatientServiceRecord> updatedList = opdPatientServiceRecords.stream().map(patientServiceRecord -> {
                            patientServiceRecord.setOrderId(finalOrder.getId());

                            return patientServiceRecord;
                        }).collect(Collectors.toList());
                patientServiceRepository.saveAll(updatedList);

                break;
        }

        if(patientService.getPatientServiceMode().equals(PatientServiceMode.IPD)) {
            return Order.builder().id("").build();
        }
        return order;
    }

    @Transactional
    @Override
    public String updatePatientService(PatientService patientService) {
        if (!patientRepository.existsById(patientService.getPatientId())) {
            throw new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST);
        }

        double totalAmount = 0;
        List<String> serviceIds = patientService.getPatientServiceDetailList()
                .stream()
                .map(patientServiceDetail -> patientServiceDetail.getId()).collect(Collectors.toList());

        List<PatientServiceRecord> patientServiceRecordList = patientServiceRepository.findByIdInAndStatus(serviceIds, true);
        List<OrderItem> orderItemList = orderItemRepository.findByEntityIdInAndStatus(serviceIds, true);
        List<PatientServiceRecord> finalServiceList = patientServiceRecordList.stream().map(service -> {
            PatientServiceDetail patientServiceDetail1 = patientService.getPatientServiceDetailList()
                    .stream()
                    .filter(patientServiceDetail -> patientServiceDetail.getId().equals(service.getId()))
                    .findFirst().get();
            if(!patientServiceDetail1.isStatus()) {
                service.setStatus(false);
                return  service;
            }
            DiscountAuthority discountAuthority = null;
            if (!ObjectUtils.isEmpty(patientServiceDetail1.getDiscountAuthority())) {
                Optional<DiscountAuthority> optionalDiscountAuthority = discountAuthorityRepository.findById(patientServiceDetail1.getDiscountAuthority());
                if (!optionalDiscountAuthority.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_DISCOUNT_AUTHORITY);
                }
                discountAuthority = optionalDiscountAuthority.get();
            }

            CalculateNetAmount calculateNetAmount = new CalculateNetAmount(
                    patientServiceDetail1.getQty(),
                    patientServiceDetail1.getCharges(),
                    ObjectUtils.isEmpty(patientServiceDetail1.getDiscount()) ? Double.valueOf(0) : patientServiceDetail1.getDiscount(),
                    discountAuthority
            );
            service.setCharges(patientServiceDetail1.getCharges());
            service.setQty(patientServiceDetail1.getQty());
            service.setAmount(calculateNetAmount.getAmount());
            service.setNetAmount(calculateNetAmount.getNetAmount());
            service.setDiscount(patientServiceDetail1.getDiscount());
            service.setStatus(patientServiceDetail1.isStatus());
            patientServiceDetail1.setAmount(calculateNetAmount.getAmount());
            patientServiceDetail1.setNetAmount(calculateNetAmount.getNetAmount());
//            patientServiceDetail1.setQty();
            return service;

        }).collect(Collectors.toList());

        List<OrderItem> orderItemList1= orderItemList.stream().map(orderItems -> {
            PatientServiceDetail patientServiceDetail1 = patientService.getPatientServiceDetailList()
                    .stream()
                    .filter(patientServiceDetail -> patientServiceDetail.getId().equals(orderItems.getEntityId()))
                    .findFirst().get();
            if(!patientServiceDetail1.isStatus()) {
                orderItems.setStatus(false);
                return  orderItems;
            }

            DiscountAuthority discountAuthority = null;
            if (!ObjectUtils.isEmpty(patientServiceDetail1.getDiscountAuthority())) {
                Optional<DiscountAuthority> optionalDiscountAuthority = discountAuthorityRepository.findById(patientServiceDetail1.getDiscountAuthority());
                if (!optionalDiscountAuthority.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_DISCOUNT_AUTHORITY);
                }
                discountAuthority = optionalDiscountAuthority.get();
            }

            CalculateNetAmount calculateNetAmount = new CalculateNetAmount(
                    patientServiceDetail1.getQty(),
                    patientServiceDetail1.getCharges(),
                    ObjectUtils.isEmpty(patientServiceDetail1.getDiscount()) ? Double.valueOf(0) : patientServiceDetail1.getDiscount(),
                    discountAuthority
            );

            orderItems.setAmount(calculateNetAmount.getAmount());
            orderItems.setQuantity(patientServiceDetail1.getQty());
            orderItems.setFinalAmount(calculateNetAmount.getNetAmount());
            orderItems.setDiscount(patientServiceDetail1.getDiscount());
            orderItems.setCharges(patientServiceDetail1.getCharges());
            return  orderItems;
        }).collect(Collectors.toList());

        Order order = orderRepository.findById(finalServiceList.get(Integer.valueOf(0)).getOrderId()).get();

        patientServiceRepository.saveAll(finalServiceList);
        orderItemRepository.saveAll(orderItemList1);
//        calculateTotalAmountForOrder(finalServiceList);
        order.setNetAmount(calculateNetAmountForOrder(finalServiceList));
        order.setTotalAmount(calculateTotalAmountForOrder(finalServiceList));
       // order.setPaidAmount();
        orderRepository.save(order);
        orderInvoiceService.createTransactionsForOrder(order, patientService.getPaymentInfo());
        return null;
    }


    @Transactional
    private List<PatientServiceRecord> getPatientServiceRecordList(PatientService patientService) {
        List<PatientServiceRecord> patientServiceRecords = patientService.getPatientServiceDetailList()
                .stream()
                .map(patientServiceDetail -> {
                    patientServiceDetail.setPatientId(patientService.getPatientId());
                    patientServiceDetail.setOpdId(patientService.getOpdId());
                    patientServiceDetail.setIpdId(patientService.getIpdId());
                    patientServiceDetail.setPatientServiceMode(patientService.getPatientServiceMode());
                    patientServiceDetail.setOrganisationId(patientService.getOrganisationId());
                    patientServiceDetail.setHospitalId(patientService.getHospitalId());
                    log.info("calling save service");
                    return saveService(patientServiceDetail);
                }).collect(Collectors.toList());

        return patientServiceRecords;
    }


    @Transactional
    private Order placeOrderForService(List<PatientServiceRecord> patientServiceRecords, PatientService patientService) {
        double totalAmount = calculateTotalAmountForOrder(patientServiceRecords);
        double netAmount = calculateNetAmountForOrder(patientServiceRecords);

     long recNo=orderInvoiceService.getOrderNo(patientService.getHospitalId());

        Patient patient = patientRepository.findById(patientService.getPatientId()).get();
        OrderRequest orderRequest = OrderRequest.builder()
                .serviceStatus(ServiceStatus.INACTIVE)
                .userProfileId(patient.getPersonalDetails().getId())
                .totalAmount(totalAmount)
                .orderDate(new Date())
                .netAmount(netAmount)
                .orderStatus(OrderStatus.CLOSED)
                .branchId(patientService.getHospitalId())
                .organisationId(patientService.getOrganisationId())
                .receiptNo(recNo)

                .build();

        if (patientService.getPatientServiceMode().equals(PatientServiceMode.IPD)) {
            orderRequest.setEntityId(patientService.getIpdId());
            orderRequest.setOrderType(OrderType.IPD);
        } else if (patientService.getPatientServiceMode().equals(PatientServiceMode.OPD)) {
            orderRequest.setEntityId(patientService.getOpdId());
            orderRequest.setOrderType(OrderType.OPD);
        } else {
            orderRequest.setEntityId(null);
            orderRequest.setOrderType(OrderType.OTHERS);
        }
        List<OrderItem> orderItems = patientServiceRecords
                .stream()
                .map(patientServiceRecord -> new OrderItem(patientServiceRecord))
                .collect(Collectors.toList());
        orderRequest.setOrderItems(orderItems);

        Order order = orderInvoiceService.addNewOrderForPatientService(orderRequest);
        orderInvoiceService.createTransactionsForOrder(order, patientService.getPaymentInfo());

        return order;
    }


    @Transactional
    private PatientServiceRecord saveService(PatientServiceDetail patientServiceDetail) {
        log.info("inside save service");
        String serviceId = HealthCareUtils.createUniqueId(patientServiceDetail.getEntityId() + new Date() + UUID.randomUUID());
        patientServiceDetail.setId(serviceId);
//        if(ObjectUtils.isEmpty(patientServiceDetail.getStartDate()))
        DiscountAuthority discountAuthority = null;
        if (!ObjectUtils.isEmpty(patientServiceDetail.getDiscountAuthority())) {
            Optional<DiscountAuthority> optionalDiscountAuthority = discountAuthorityRepository.findById(patientServiceDetail.getDiscountAuthority());
            if (!optionalDiscountAuthority.isPresent()) {
                throw new ResourceNotFoundExeception(Message.INVALID_DISCOUNT_AUTHORITY);
            }
            discountAuthority = optionalDiscountAuthority.get();
        }

        Optional<Service> optionalServiceMaster = null;
        Service service = null;


        patientServiceDetail.setDefaultService(false);

        if (!ObjectUtils.isEmpty(patientServiceDetail.getCharges())) {
            if (patientServiceDetail.getCharges() < 0) {
                throw new InvalidStateException(Message.INVALID_CHARGES);
            }
        } else {
            patientServiceDetail.setCharges(Double.valueOf(0));
        }

        if (ObjectUtils.isEmpty(patientServiceDetail.getQty())) {
            patientServiceDetail.setQty(Integer.valueOf(1));
        }

        CalculateNetAmount calculateNetAmount = new CalculateNetAmount(
                patientServiceDetail.getQty(),
                patientServiceDetail.getCharges(),
                ObjectUtils.isEmpty(patientServiceDetail.getDiscount()) ? Double.valueOf(0) : patientServiceDetail.getDiscount(),
                discountAuthority
        );

        patientServiceDetail.setStatus(true);
        patientServiceDetail.setCharges(calculateNetAmount.getCharges());
        patientServiceDetail.setDiscount(calculateNetAmount.getDiscount());
        patientServiceDetail.setAmount(calculateNetAmount.getAmount());
        patientServiceDetail.setNetAmount(calculateNetAmount.getNetAmount());
        patientServiceDetail.setEndDate(new Date());

        switch (patientServiceDetail.getPatientServiceType()) {
            case OPD:
                // To-Do Add code for OPD service Integration
                optionalServiceMaster = serviceRepository.findByIdAndServiceType(patientServiceDetail.getEntityId(),PatientServiceType.OPD);
                if (!optionalServiceMaster.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_SERVICE_ID);
                }

                break;
            case DEFAULT_SERVICES:
                optionalServiceMaster = serviceRepository.findByIdAndDefaultServiceTrueAndStatusTrue(patientServiceDetail.getEntityId());
                if (!optionalServiceMaster.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_SERVICE_ID);
                }
                service = optionalServiceMaster.get();

                patientServiceDetail.setDepartmentId(service.getDepartmentId());
                patientServiceDetail.setProcedureName(service.getServiceName());
                patientServiceDetail.setDefaultService(true);
                break;
            case ROOM_DETAIL:
                patientServiceDetail.setProcedureName("Room Allotment");
                patientServiceDetail.setEndDate(null);
                bedRepository.updateBedStatus(BedStatus.BOOKED, patientServiceDetail.getEntityId());

                break;
            case VISIT_DETAIL:
                Doctor visitDoctor = doctorRepository.findByIdAndStatus(patientServiceDetail.getEntityId(), true);
                if (visitDoctor == null) {
                    throw new ResourceNotFoundExeception(Message.INVALID_DOCTOR_VISIT_ID);
                }
                String visitDocDep = visitDoctor.getDepartment().getId();
                patientServiceDetail.setDepartmentId(visitDocDep);
                patientServiceDetail.setProcedureName("Add " + visitDoctor.getPersonalDetail().getFirstName() + " as visiting Doctor");

                break;
            case SERVICE_DETAIL:
            case SERVICE:
                optionalServiceMaster = serviceRepository.findByIdAndServiceType(patientServiceDetail.getEntityId(),PatientServiceType.SERVICE);
                if (!optionalServiceMaster.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_SERVICE_ID);
                }
                service = optionalServiceMaster.get();
                patientServiceDetail.setDepartmentId(service.getDepartmentId());
                patientServiceDetail.setProcedureName(service.getServiceName());

                break;
            case RADIOLOGY:
                optionalServiceMaster = serviceRepository.findByIdAndServiceType(patientServiceDetail.getEntityId(),PatientServiceType.RADIOLOGY);
                if (!optionalServiceMaster.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_SERVICE_ID);
                }
                service = optionalServiceMaster.get();
                patientServiceDetail.setDepartmentId(service.getDepartmentId());
                patientServiceDetail.setProcedureName(service.getServiceName());

                break;
            case PACKAGE:
                Doctor doctor=doctorRepository.findById(patientServiceDetail.getDoctorId()).get();
                Optional<Package> optionalPackage = packageRepository.findById(patientServiceDetail.getEntityId());
                Package packageDetail = null;
                if (!optionalPackage.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_PACKAGE);
                }
                packageDetail = optionalPackage.get();

                patientServiceDetail.setDefaultService(false);
                patientServiceDetail.setEndDate(new Date());
                patientServiceDetail.setProcedureName(packageDetail.getName());
                patientServiceDetail.setDepartmentId(doctor.getDepartment().getId());

                break;
            case LAB_TEST:
                Optional<LabTest> optionalLabTest = labTestRepository.findById(patientServiceDetail.getEntityId());
                if (!optionalLabTest.isPresent()) {
                    throw new ResourceNotFoundExeception(Message.INVALID_LAB_TEST);
                }
                LabTest labTest = optionalLabTest.get();

                PatientLabTest patientLabTest = PatientLabTest.builder()
                        .id(String.valueOf(UUID.randomUUID()))
                        .patient(Patient.builder().id(patientServiceDetail.getPatientId()).build())
                        .labTest(labTest)
                        .amount(calculateNetAmount.getNetAmount())
                        .patientLabStatus(PatientLabStatus.BOOKED)
                        .discount(patientServiceDetail.getDiscount())
                        .build();

                if (patientServiceDetail.getPatientServiceMode().equals(PatientServiceMode.IPD)) {
                    patientLabTest.setPatientLabMode(PatientLabMode.IPD);
                    patientLabTest.setIpdDetail(
                            !ObjectUtils.isEmpty(patientServiceDetail.getIpdId()) ?
                                    IpdDetail.builder().id(patientServiceDetail.getIpdId()).build() :
                                    null
                    );
                }

                if (patientServiceDetail.getPatientServiceMode().equals(PatientServiceMode.OPD)) {
                    patientLabTest.setPatientLabMode(PatientLabMode.OPD);
                    patientLabTest.setOpd(
                            !ObjectUtils.isEmpty(patientServiceDetail.getOpdId()) ?
                                    Opd.builder().id(patientServiceDetail.getOpdId()).build() :
                                    null
                    );
                }

                patientLabTestRepository.save(patientLabTest);

                patientServiceDetail.setEntityId(patientLabTest.getId());
                patientServiceDetail.setProcedureName(labTest.getTestName());
                patientServiceDetail.setDepartmentId(labTest.getMainGroup().getId());

                break;
            default:
        }
        if(ObjectUtils.isEmpty(patientServiceDetail.getStartDate())) {
            patientServiceDetail.setStartDate(new Date());
            patientServiceDetail.setEndDate(new Date());
            if(patientServiceDetail.getPatientServiceType().equals(PatientServiceType.ROOM_DETAIL)) {
                patientServiceDetail.setEndDate(null);
            }
        }
        else
        {
            patientServiceDetail.setEndDate(patientServiceDetail.getStartDate());
            if(patientServiceDetail.getPatientServiceType().equals(PatientServiceType.ROOM_DETAIL)) {
                patientServiceDetail.setEndDate(null);
            }
        }

        return new PatientServiceRecord(patientServiceDetail);
    }

    public double calculateTotalAmountForOrder(List<PatientServiceRecord> patientServiceRecords) {
        double totalAmount = 0;
        if (patientServiceRecords != null && !patientServiceRecords.isEmpty()) {
            //totalAmount = patientServiceRecords.stream().mapToDouble(PatientServiceRecord::getAmount).sum();
            totalAmount += patientServiceRecords.stream().filter(obj -> obj.getStatus().equals(true)).mapToDouble(PatientServiceRecord::getAmount).sum();
            totalAmount -= patientServiceRecords.stream().filter(obj -> obj.getStatus().equals(false)).mapToDouble(PatientServiceRecord::getAmount).sum();
        }

        return totalAmount;
    }

    public double calculateNetAmountForOrder(List<PatientServiceRecord> patientServiceRecords) {
        double totalAmount = 0;
        if (patientServiceRecords != null && !patientServiceRecords.isEmpty()) {
            //totalAmount = patientServiceRecords.stream().mapToDouble(PatientServiceRecord::getAmount).sum();
            totalAmount += patientServiceRecords.stream().filter(obj -> obj.getStatus().equals(true)).mapToDouble(PatientServiceRecord::getNetAmount).sum();
            totalAmount -= patientServiceRecords.stream().filter(obj -> obj.getStatus().equals(false)).mapToDouble(PatientServiceRecord::getNetAmount).sum();
        }

        return totalAmount;
    }

    @Override
    public List<PatientServiceRecordDTO> getPatientServices(PatientActiveServiceRequest patientActiveServiceRequest) {
        String mode = patientActiveServiceRequest.getMode();
        List<String> servTyp = new ArrayList<>();
        servTyp.add("OPD");
        servTyp.add("IPD");
        List<PatientServiceRecord> patientServiceRecordList = null;
        if (mode.equals("OPD")) {
            Optional<Opd> optionalOpd = opdRepository.findById(patientActiveServiceRequest.getEntityId());
            if (!optionalOpd.isPresent()) {
                throw new ResourceNotFoundExeception(Message.INVALID_OPD);
            }
            if (patientActiveServiceRequest.getPatientServiceTypes().isEmpty()) {
                List<PatientServiceType> patientServiceTypes = new ArrayList<>(Arrays.asList(PatientServiceType.values()));
                patientServiceTypes.removeIf(s -> (s.equals(PatientServiceType.IPD) || s.equals(PatientServiceType.OPD)));
                patientActiveServiceRequest.setPatientServiceTypes(patientServiceTypes);
            }
            patientServiceRecordList = patientServiceRepository.findOpds(patientActiveServiceRequest.getEntityId(), patientActiveServiceRequest.getPatientServiceTypes());
        }

        return patientServiceRecordList.stream().map(patientServiceRecord -> {
            if (patientServiceRecord.getPatientServiceType() == PatientServiceType.LAB_TEST) {
                Optional<PatientLabTest> optionalPatientLabTest = patientLabTestRepository.findById(patientServiceRecord.getEntityId());
                if (optionalPatientLabTest.isEmpty()) {
                    throw new ResourceNotFoundExeception("Not a valid patient lab.");
                }
                PatientLabTest patientLabTest = optionalPatientLabTest.get();
                patientServiceRecord.setEntityId(patientLabTest.getLabTest().getId());
            }
            return patientServiceRecord;
        }).map(PatientServiceRecordDTO::new).collect(Collectors.toList());
    }

    @Override
    public List<PatientServiceRecordDTO> getAllServiceByIPD(IpdDetail ipd) {
        List<PatientServiceRecord> patientServiceRecords = patientServiceRepository.findByIpdDetailAndStatus(ipd, Boolean.TRUE);
        return patientServiceRecords.stream().map(PatientServiceRecordDTO::new).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updatePatientRoomDetails(IpdBed bed) {
        PatientServiceRecord patientService = patientServiceRepository.findByIpdDetailAndEntityIdAndPatientServiceTypeAndStatus(bed.getIpdDetail(), bed.getId(), PatientServiceType.ROOM_DETAIL, Boolean.TRUE);
        patientService.setCharges(bed.getDayCharge());
        patientServiceRepository.save(patientService);
    }

    @Override
    public void updateExitDateForRoomService(IpdBed previousAllocatedBed, Date roomTransferDate) {
        Optional<PatientServiceRecord> optionalPatientServiceRecord = patientServiceRepository.findByIpdDetailIdAndPatientServiceTypeAndEndDateNull(previousAllocatedBed.getIpdDetail().getId(), PatientServiceType.ROOM_DETAIL);
        if(optionalPatientServiceRecord.isEmpty()) {
            throw new InvalidStateException("Must have  record with exit date null.");
        }

        PatientServiceRecord patientServiceRecord = optionalPatientServiceRecord.get();
        patientServiceRecord.setEndDate(roomTransferDate);

        patientServiceRepository.save(patientServiceRecord);
    }

}
