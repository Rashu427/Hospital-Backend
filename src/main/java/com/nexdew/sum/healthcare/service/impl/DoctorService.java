package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.constants.WeekDay;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.InvalidStateException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.AppointmentSlot;
import com.nexdew.sum.healthcare.model.dto.DoctorAppointmentDto;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IDoctorService;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import com.nexdew.sum.healthcare.util.WeekdayComparator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService implements IDoctorService {

	private final DoctorRepository doctorRepository;
	private final OrganisationRepository organisationRepository;
	private final BranchRepository hospitalRepository;
	private final UserRepository userRepository;
	private final UserProfileRepository userPersonalDetailRepository;
	private final DateService dateService;
	private final PasswordEncoder passwordEncoder;
	private final AddressRepository addressRepository;
	private final QualificationRepository qualificationRepository;
	private final WorkExperienceRepository workExperienceRepository;
	private final DoctorFeeRepository doctorFeeRepository;

	private final DoctorSlotRepository doctorSlotRepository;

	private final DoctorAppointmentRepository doctorAppointmentRepository;

	private final Calendar calendar = Calendar.getInstance();

	private final ControlUnitRepository controlUnitRepository;

	private final AddressService addressService;

	@Override
	@Transactional
	public String createOrUpdateDoctorDoctor(CreateDoctorRequest createDoctorRequest, String doctorId, boolean createMode) {

//		// CHECK IF DOCTOR WITH MOBILE NUMBER EXIST OR NOT
		if (createMode && userPersonalDetailRepository.existsByUserTypeAndUserMobileNumber(UserType.DOCTOR,createDoctorRequest.getMobileNumber())) {
			throw new EntityAlreadyExistsException(Message.DOCTOR_EXIST);
		}

		// CHECK ORGANISATION ID
		Optional<Organisation> organisationOpt = this.organisationRepository.findById(createDoctorRequest.getOrganisationId());
		if(organisationOpt.isEmpty()){
			throw new ResourceNotFoundExeception(Message.NO_ORGANISATION_EXIST);
		}

		// CHECK HOSPITAL ID
		Optional<Branch> hospitalOpt = this.hospitalRepository.findById(createDoctorRequest.getHospitalId());
		if(hospitalOpt.isEmpty()){
			throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
		}

		Doctor previousDoctor=null;
		if(!createMode){
			previousDoctor=doctorRepository.findById(doctorId).orElse(null);
			if(previousDoctor==null){
				throw new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST);
			}
		}

		// SAVE A NEW USER
		log.info("create or  updating User as a doctor");
		String uniqueUserId = HealthCareUtils.createUniqueId(createDoctorRequest.getFirstName() + new Date() + UUID.randomUUID());
		String randomPassword = RandomStringUtils.random(8, "qwerty1234!@#");
		User user = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(createDoctorRequest.getMobileNumber()).orElse(null);
		if(user==null){
			user = User.builder()
					.id(createMode?uniqueUserId:previousDoctor.getPersonalDetail().getUser().getId())
					.username(createDoctorRequest.getFirstName())
					.mobileNumber(createDoctorRequest.getMobileNumber())
					.nextStep("DASHBOARD")
					.status(true)
					.password(passwordEncoder.encode(randomPassword))
					.organisation(Organisation.builder().id(createDoctorRequest.getOrganisationId()).build())
					.build();
			user=userRepository.save(user);

		}


		log.info("user created as a doctor");

		// SAVE PERSONAL INFORMATION
		String personalDetailId = HealthCareUtils.createUniqueId(user.getId() + new Date() + UUID.randomUUID());
		UserProfile personalDetails = UserProfile.builder()
				.id(createMode?personalDetailId:previousDoctor.getPersonalDetail().getId())
				.firstName(createDoctorRequest.getFirstName())
				.lastName(createDoctorRequest.getLastName())
				.user(user)
				.userType(UserType.DOCTOR)
				.email(createDoctorRequest.getEmail())
				.dob(createDoctorRequest.getDob())
				.status(true)
				.aadharNumber(createDoctorRequest.getAadharCard())
				.fatherOrSpouseName(createDoctorRequest.getFatherOrSpouseName())
				.salutation(createDoctorRequest.getSalutation())
				.gender(createDoctorRequest.getGender())
				.maritalStatus(createDoctorRequest.getMaritalStatus())
				.avatar(createDoctorRequest.getAvatar())
				.build();

		userPersonalDetailRepository.save(personalDetails);

		Doctor doctor ;
		if(createMode) {
			// SAVE DOCTOR DETAILS
			String uniqueDoctorId = HealthCareUtils.createUniqueId(user.getId() + new Date() + UUID.randomUUID());
			doctor = Doctor.builder()
					.id(uniqueDoctorId)
					.personalDetail(personalDetails)
					.opdNumber(createDoctorRequest.getOpdNumber())
					.department(ControlUnit.builder().id(createDoctorRequest.getDepartment()).build())
					.designation(ControlUnit.builder().id(createDoctorRequest.getDesignation()).build())
					.opdDuration(createDoctorRequest.getOpdDuration())
					.hospital(Branch.builder().id(createDoctorRequest.getHospitalId()).build())
					.status(true)
					.build();
		} else {
			// UPDATE THE DOCTOR
			doctor = previousDoctor;
			doctor.setPersonalDetail(personalDetails);
			doctor.setOpdNumber(createDoctorRequest.getOpdNumber());
			doctor.setDepartment(ControlUnit.builder().id(createDoctorRequest.getDepartment()).build());
			doctor.setDesignation(ControlUnit.builder().id(createDoctorRequest.getDesignation()).build());
			doctor.setOpdDuration(createDoctorRequest.getOpdDuration());
			doctor.setHospital(Branch.builder().id(createDoctorRequest.getHospitalId()).build());

		}


		doctorRepository.save(doctor);
		// TODO: check organisationId as well in hospital

		log.info("email sent to doctor");
		saveDoctorAddressAndQualification(createDoctorRequest, personalDetails);
		//TODO: CREATE ROLE AND ROLE_PERMISSIONS FOR THAT USER
		return doctor.getId();
		
	}

	/*
	 * create address list
	 */
	public void saveDoctorAddressAndQualification(CreateDoctorRequest createDoctorRequest, UserProfile user) {
		if(
				ObjectUtils.isEmpty(createDoctorRequest.getAddress())
		) {
			throw new ResourceNotFoundExeception("Must have a address");
		}
		this.addressService.saveOrUpdateAddress(createDoctorRequest.getAddress(), user);
		/*
		 * create qualification list
		 */

		if (createDoctorRequest.getQualification() != null && !createDoctorRequest.getQualification().isEmpty()) {
			List<Qualification> qualificationList = new ArrayList<>();
			for (CreateQualificationRequest createQualification : createDoctorRequest.getQualification()) {
				String uuid = ObjectUtils.isEmpty(createQualification.getId()) ? createQualification.getUniversity() + new Date() + UUID.randomUUID() : createQualification.getId();
				Qualification qualification=new Qualification();
				qualification.setId(uuid);
				qualification.setBachelor(createQualification.getBachelor());
				qualification.setUser(user.getUser());
				qualification.setStatus(true);
				qualification.setMasters(createQualification.getMasters());
				qualification.setCompletionYear(createQualification.getCompletionYear());
				qualification.setUniversity(createQualification.getUniversity());
				qualification.setCreatedAt(dateService.getCurrentDateTime());
				qualification.setUpdatedAt(dateService.getCurrentDateTime());
				qualificationList.add(qualification);
			}
			qualificationRepository.saveAll(qualificationList);

			log.info("doctor qualification details saved");

			saveDoctorExperience(createDoctorRequest, user.getUser());
		}
	}

	/*
	 * create work-experience list
	 */
	public void saveDoctorExperience(CreateDoctorRequest createDoctorRequest, User user) {
		if (createDoctorRequest.getWorkExperience() != null && !createDoctorRequest.getWorkExperience().isEmpty()) {
			List<WorkExperience> experienceList = new ArrayList<>();
			for (CreateWorkExperienceRequest createExperience : createDoctorRequest.getWorkExperience()) {

				String uuid = ObjectUtils.isEmpty(createExperience.getId()) ? createExperience.getPreviousOrganisation() + new Date() + UUID.randomUUID() : createExperience.getId();
				WorkExperience experience = WorkExperience.builder().id(uuid).user(user)
						.experience(createExperience.getExperience())
						.previousOrganisation(createExperience.getPreviousOrganisation()).status(true)
						.createdAt(dateService.getCurrentDateTime()).updatedAt(dateService.getCurrentDateTime())
						.build();

				experienceList.add(experience);
			}
			workExperienceRepository.saveAll(experienceList);

			log.info("doctor experience details saved");
		}
	}

	@Override
	public Page<DoctorResponse> getListOfDoctors(BaseRequest filterRequest) {
		PageRequest pagination = PageRequest.of(filterRequest.getPageNumber(), filterRequest.getPageSize());

		if (filterRequest.getSortField() != null) {
			pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(filterRequest.getSortDirection().toUpperCase()), filterRequest.getSortField())));
		} else {
			pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
		}

		if(filterRequest.getHospitalId() == null) {
			throw new ResourceNotFoundExeception("Please add a valid hospital id.");
		}

		if(ObjectUtils.isEmpty(filterRequest.getMobileNumber())) {
			filterRequest.setMobileNumber(null);
		}

		return doctorRepository.findDoctor(filterRequest.getHospitalId(), filterRequest.getMobileNumber(), filterRequest.getSearchString(), pagination);

	}

	@Override
	public DoctorDropDownDTO getDoctorById(String doctorId) {
		Optional<Doctor> optionalDoctor = doctorRepository.findById(doctorId);
		if (optionalDoctor.isPresent()) {
			Doctor doctor = optionalDoctor.get();
			return  DoctorDropDownDTO.builder()
					.id(doctor.getId())
					.avatar(doctor.getPersonalDetail().getAvatar())
					.name(doctor.getPersonalDetail().getFirstName() + " " + doctor.getPersonalDetail().getLastName())
					.department(doctor.getDepartment())
					.email(doctor.getPersonalDetail().getEmail())
					.designation(doctor.getDesignation())
					.build();
		}
		throw new ResourceNotFoundExeception("Doctor not found");
	}

	@Override
	@Transactional
	public String deleteDoctorById(String doctorId) {
		Optional<Doctor> optionalDoctor = doctorRepository.findById(doctorId);
		if(optionalDoctor.isPresent()){
			Doctor doctor = optionalDoctor.get();
			doctorRepository.updateDoctorStatus(doctor.getId());
			log.info("Doctor status updated");
			return doctorId;
		}
		log.info("Doctor not found with id"+doctorId);
		throw new ResourceNotFoundExeception("Doctor not found");

	}

	@Override
	public List<DoctorDropDownDTO> getAllDoctors(CommonRequestParam requestParam) {
		List<DoctorDropDownDTO> optionalDoctorList = doctorRepository.getAllDoctorForOrganisationAndHospital(requestParam.getOrganisationId(), requestParam.getHospitalId(), Boolean.TRUE);

		if(!optionalDoctorList.isEmpty()) {
			return optionalDoctorList;
		}

		throw  new ResourceNotFoundExeception("No Doctor Found for this Hospital.");
	}

	@Override
	public List<DoctorFeeResponse> getDoctorFees(String doctorId) {
		if(!doctorRepository.existsById(doctorId)) {
			throw new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
		}
		return doctorFeeRepository.findAllByDoctorId(doctorId).stream().map(DoctorFeeResponse::new).collect(Collectors.toList());
	}

	@Override
	public void createDoctorFee(DoctorFeeRequest doctorFeeRequest) {
		ControlUnit category;
		if(!controlUnitRepository.existsById(doctorFeeRequest.getCategoryId())) {
			throw new ResourceNotFoundExeception(Message.MESSAGE_INVALID_DATA);
		}

		category = controlUnitRepository.findById(doctorFeeRequest.getCategoryId()).orElse(null);
		if(category==null){
			throw new ResourceNotFoundExeception(Message.CATEGORY_NOT_EXIST);
		}

		if(!doctorRepository.existsById(doctorFeeRequest.getDoctorId())) {
			throw new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST);
		}

		if(doctorFeeRequest.getOpdFees().isEmpty())
		{
			throw new ResourceNotFoundExeception(Message.INVALID_DOCTOR_FEES);
		}


		List<DoctorFee> doctorFeeList = doctorFeeRequest.getOpdFees().stream().map(opdFeeItem -> DoctorFee.builder()
					.id(ObjectUtils.isEmpty(opdFeeItem.getId()) ? String.valueOf(UUID.randomUUID()) : opdFeeItem.getId())
					.category(category)
					.opdType(ControlUnit.builder().id(opdFeeItem.getOpdTypeId()).build())
					.doctor(Doctor.builder().id(doctorFeeRequest.getDoctorId()).build())
					.fees(opdFeeItem.getFees())
					.build()
		).collect(Collectors.toList());

		doctorFeeRepository.saveAll(doctorFeeList);
	}

	@Override
	public List<String> createDoctorSlots(DoctorSlotRequest doctorSlotRequest) {
		List<DoctorSlot> doctorSlots= new ArrayList<>();

		List<String> uuids= new ArrayList<>();
		Doctor doctor = doctorRepository.findById(doctorSlotRequest.getDoctorId()).orElse(null);
		if(doctor==null) {
			throw new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST);
		}
		Branch branch = hospitalRepository.findById(doctorSlotRequest.getHospitalId()).orElse(null);
		if(branch==null) {
			throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
		}

		if(ObjectUtils.isEmpty(doctorSlotRequest.getSlotRequests())){
			throw new ResourceNotFoundExeception("No slots found");
		}
		//TODO can be changes, but as of now we are having 7 configurations
		if(doctorSlotRequest.getSlotRequests().size() > 7){
			throw new InvalidStateException("Max 7 days slot can be created");
		}
		for(SlotRequest slotRequest:doctorSlotRequest.getSlotRequests()){

			if (Boolean.TRUE.equals(!HealthCareUtils.validateDate(slotRequest.getTimingStart())
					|| !HealthCareUtils.validateDate(slotRequest.getTimingEnd())
					|| !HealthCareUtils.validateDate(slotRequest.getBreakStart()))
					|| Boolean.TRUE.equals(!HealthCareUtils.validateDate(slotRequest.getBreakEnd())))
				throw new InvalidStateException("Invalid time format");


			if(Boolean.TRUE.equals(!HealthCareUtils.isBefore(slotRequest.getTimingStart(), slotRequest.getTimingEnd())
				|| !HealthCareUtils.isBefore(slotRequest.getBreakStart(), slotRequest.getBreakEnd())
				|| !HealthCareUtils.isBefore(slotRequest.getBreakStart(), slotRequest.getTimingEnd())
				|| HealthCareUtils.isBefore(slotRequest.getBreakEnd(), slotRequest.getTimingStart())
				|| !HealthCareUtils.isBefore(slotRequest.getBreakEnd(), slotRequest.getTimingEnd()))
				|| Boolean.TRUE.equals(HealthCareUtils.isBefore(slotRequest.getBreakStart(), slotRequest.getTimingStart())))	throw new InvalidStateException("Slot configuration is not correct");



			String uuid= slotRequest.getId() != null ? slotRequest.getId() : UUID.randomUUID().toString();
			uuids.add(uuid);
			doctorSlots.add(
					DoctorSlot.builder().id(uuid).slotDuration(doctorSlotRequest.getSlotDuration()).doctor(doctor)
							.breakEnd(slotRequest.getBreakEnd()).breakStart(slotRequest.getBreakStart())
							.timingEnd(slotRequest.getTimingEnd()).timingStart(slotRequest.getTimingStart()).isOffDay(slotRequest.getIsOffDay())
							.hospital(branch).weekDay(slotRequest.getWeekDay()).status(true).build()
			);

		}
		doctorSlotRepository.saveAll(doctorSlots);
		return uuids;
	}

	@Override
	public List<DoctorSlotResponse> getAllSlotsOfDoctor(String doctorId) {
		return doctorSlotRepository.getSlotsByDoctorId(doctorId);
	}

	@Override
	public DoctorSlotRequest getAllSlotOfDoctor(String doctorId) {
		Optional<Doctor> optDoctor = doctorRepository.findById(doctorId);
		if(optDoctor.isEmpty()) {
			throw new ResourceNotFoundExeception("No Doctor found.");
		}
		DoctorSlotRequest doctorSlotRequest = new DoctorSlotRequest();

		Doctor doctor = optDoctor.get();

		doctorSlotRequest.setDoctor(DoctorDropDownDTO.builder()
				.id(doctor.getId())
				.avatar(doctor.getPersonalDetail().getAvatar())
				.name(doctor.getPersonalDetail().getFirstName())
				.department(doctor.getDepartment())
				.email(doctor.getPersonalDetail().getEmail())
				.designation(doctor.getDesignation())
				.build());
		doctorSlotRequest.setDoctorId(doctor.getId());
		doctorSlotRequest.setHospitalId(doctor.getHospital().getId());
		List<DoctorSlot> doctorSlots = doctorSlotRepository.findAllByDoctorIdAndStatus(doctorId, Boolean.TRUE);


		if(doctorSlots.isEmpty()) {
			doctorSlotRequest.setSlotDuration(10);
			List<SlotRequest> slotRequests = new ArrayList<>();
			doctorSlotRequest.setSlotRequests(slotRequests);
		} else {
			List<SlotRequest> slotRequests = doctorSlots.stream().map(this::convertToSlotRequest).collect(Collectors.toList());
			WeekdayComparator weekdayComparator = new WeekdayComparator();
			Collections.sort(slotRequests, weekdayComparator);
			doctorSlotRequest.setSlotRequests(slotRequests);
			doctorSlotRequest.setSlotDuration(doctorSlots.get(0).getSlotDuration());
		}

		return doctorSlotRequest;
	}

	@Override
	public List<AppointmentSlot> getAvailableSlots(AvailableSlotRequest availableSlotRequest) {
		availableSlotRequest.setAppointmentDate(dateService.atStartOfDay(availableSlotRequest.getAppointmentDate()));
		calendar.setTime(availableSlotRequest.getAppointmentDate());
		int day = calendar.get(Calendar.DAY_OF_WEEK);
		Optional<DoctorSlot> doctorSlot = doctorSlotRepository.findAllByDoctorIdAndStatusAndWeekDay(availableSlotRequest.getDoctorId(), Boolean.TRUE, WeekDay.values()[day-1]);
		if(doctorSlot.isEmpty()) throw new ResourceNotFoundExeception("No Slots Available");
		DoctorSlot doctorSlot1 = doctorSlot.get();
		List<AppointmentResponse> alreadyBooked=doctorAppointmentRepository.findAppointmentByDoctorIdAndDate(availableSlotRequest.getDoctorId(), availableSlotRequest.getAppointmentDate());
		return HealthCareUtils.getAvailableSlots(doctorSlot1, availableSlotRequest.getAppointmentDate(),alreadyBooked);
	}

	@Override
	@Transactional
	public void deleteSlot(String doctorId, String slotId) {
		if(!doctorSlotRepository.existsByIdAndDoctorId(slotId,doctorId)){
			throw new ResourceNotFoundExeception("Slot does not exists for doctor");
		}
		doctorSlotRepository.deleteSlot(slotId);
	}

	@Override
	public Integer getAppointmentId(String hospitalId, Date date) {
		Calendar calendarAppoint = Calendar.getInstance();
		calendarAppoint.setTime(date);
		calendarAppoint.set(Calendar.HOUR, 0);
		calendarAppoint.set(Calendar.MINUTE, 0);
		date = calendarAppoint.getTime();
		return doctorAppointmentRepository.getAppointmentNumber(hospitalId, date) + 1;
	}

	@Override
	public DoctorDetailResponse getDoctorWithCompleteDetails(String doctorId) {
		Optional<Doctor> doctor = this.doctorRepository.findById(doctorId);
		if(doctor.isEmpty()){
			throw new ResourceNotFoundExeception("Doctor Not Found");
		}
		Doctor d = doctor.get();
		Address address = addressRepository.findByUserProfileIdAndForemost(d.getPersonalDetail().getId(), Boolean.TRUE);
		return new DoctorDetailResponse(d, address);
	}

	@Override
	public DoctorAppointmentDto getAppointmentById(String id) {
		if(!doctorAppointmentRepository.existsById(id)) throw new ResourceNotFoundExeception("Appointment Does not exists");
		return doctorAppointmentRepository.findByAppointmentId(id);
	}

	SlotRequest convertToSlotRequest(DoctorSlot doctorSlot) {
		return SlotRequest.builder()
				.id(doctorSlot.getId())
				.isOffDay(doctorSlot.getIsOffDay())
				.weekDay(doctorSlot.getWeekDay())
				.timingStart(doctorSlot.getTimingStart())
				.breakEnd(doctorSlot.getBreakEnd())
				.timingEnd(doctorSlot.getTimingEnd())
				.breakStart(doctorSlot.getBreakStart())
				.build();
	}



	@Transactional
	@Override
	public void setAsDefault(String doctorId) throws ResourceNotFoundExeception {
		if(!doctorRepository.existsByIdAndStatus(doctorId, true)) {
			throw new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST);
		}

		Doctor doctor = doctorRepository.findByIdAndStatus(doctorId, true);
		if(doctor.getIsDefault()==Boolean.TRUE) {
			doctor.setIsDefault(false);
			doctorRepository.save(doctor);

			return;
		}

		Doctor existingDefaultDoctor = doctorRepository.findByStatusAndIsDefault(true, true);
		if(existingDefaultDoctor != null) {
			existingDefaultDoctor.setIsDefault(false);
			doctorRepository.save(existingDefaultDoctor);
		}

		doctor.setIsDefault(true);
		doctorRepository.save(doctor);
	}

	@Override
	public DoctorDropDownDTO getDefaultDoctor(String hospitalId) throws ResourceNotFoundExeception {
		if(!hospitalRepository.existsById(hospitalId)) {
			throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
		}
		return doctorRepository.getDefaultDoctor(hospitalId);
	}


}
