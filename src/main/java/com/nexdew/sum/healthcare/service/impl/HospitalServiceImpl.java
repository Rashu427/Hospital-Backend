package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.ModuleType;
import com.nexdew.sum.healthcare.constants.RoleNameEnum;
import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.ExpenseDTO;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.DiscountAuthorityDto;
import com.nexdew.sum.healthcare.model.response.HospitalResonse;
import com.nexdew.sum.healthcare.model.response.UserDropDownDTO;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IHospitalService;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HospitalServiceImpl implements IHospitalService {

    private final BranchRepository branchRepository;

    private final OrganisationRepository organisationRepository;

    private final UserRepository userRepository;
    private final BranchModuleRepository branchModuleRepository;

    private final RolesRepository rolesRepository;
    private final UserRolesRepository userRolesRepository;
    private final DateService dateService;
    private final PasswordEncoder passwordEncoder;
    private final DiscountAuthorityRepository discountAuthorityRepository;
    private final UserProfileRepository userProfileRepository;
    private final OrganisationModuleRepository organisationModuleRepository;
    private final OrganisationFeatureRepository organisationFeatureRepository;
    private final OrganisationFeaturePermissionRepository organisationFeaturePermissionRepository;
    private final RolesPermissionRepository rolesPermissionRepository;
    private final ControlUnitRepository controlUnitRepository;
    private final OrganisationStaffRepository organisationStaffRepository;
    private final ExpenseRepository expenseRepository;
    private  final CountryRepository countryRepository;
    private  final  CityRepository cityRepository;
    private  final  StateRepository stateRepository;

    @Override
    @Transactional
    public String createHospital(CreateHospitalRequest createHospitalRequest) {
        log.info("create a new Hospital");
        if (branchRepository.existsByNameIgnoreCaseAndStatus(createHospitalRequest.getHospitalName(),true)) {
            log.error("Hospital Already exists");
            throw new EntityAlreadyExistsException("Hospital Already exists");
        }
        if (branchRepository.existsByEmailIgnoreCaseAndStatus(createHospitalRequest.getHospitalEmail(),true)) {
            log.error("Hospital Email  Already exists");
            throw new EntityAlreadyExistsException("Hospital Email Already exists");
        }
        Optional<Organisation> organisation = this.organisationRepository
                .findById(createHospitalRequest.getOrganisationId());
        if (organisation.isEmpty()) {
            log.error("Organisation does not exists");
            throw new ResourceNotFoundExeception("Organisation does not exists");
        }
        Optional<User> userOptional = userRepository.findById(createHospitalRequest.getUserId());
        if (userOptional.isEmpty()) {
            log.error("User does not exists");
            throw new ResourceNotFoundExeception("User does not exists");
        }
        Organisation org = organisation.get();
        User user = userOptional.get();
        OrganisationStaff organisationStaff = organisationStaffRepository.findByPersonalDetailsUser(user);
        if(organisationStaff == null) {
            throw new ResourceNotFoundExeception("Not a valid staff user");
        }
        if(userRolesRepository.existsByRoleOrganisationIdAndRoleNameAndUserId(org.getId(), RoleNameEnum.BRANCH_ADMIN.name(), user.getId())) {
            throw new ResourceNotFoundExeception("User is already an hospital admin");
        }

        Country country = countryRepository.findById(Long.parseLong(createHospitalRequest.getAddressDto().getCountry())).get();
        State state = stateRepository.findById(Long.parseLong(createHospitalRequest.getAddressDto().getState())).get();
        City city = cityRepository.findById(Long.parseLong(createHospitalRequest.getAddressDto().getCity())).get();

        String uniqueId = HealthCareUtils
                .createUniqueId(createHospitalRequest.getHospitalEmail() + new Date() + UUID.randomUUID());
        Branch hospital = Branch.builder()
                .id(uniqueId)
                .name(createHospitalRequest.getHospitalName())
                .desc(createHospitalRequest.getHospitalDesc())
                .email(createHospitalRequest.getHospitalEmail())
                .contactNo(createHospitalRequest.getMobileNumber())
                .logo(createHospitalRequest.getLogo())
                .addressLine(createHospitalRequest.getAddressDto().getAddressLine())
                .city(city)
                .state(state)
                .country(country)
                .landmark(createHospitalRequest.getAddressDto().getLandmark())
                .zipcode(createHospitalRequest.getAddressDto().getZipcode())
                .status(true)
                .organisation(org)
                .build();
        hospital = branchRepository.save(hospital);

        List<OrganisationModule> modules = organisationModuleRepository.findByOrganisationIdAndModuleTypeIn(createHospitalRequest.getOrganisationId(), List.of(ModuleType.CONFIG, ModuleType.CORE));
        modules.addAll(organisationModuleRepository.findByOrganisationIdAndIdIn(createHospitalRequest.getOrganisationId(), createHospitalRequest.getModuleList()));

        List<BranchModule> hospitalModuleList = new ArrayList<>();
        Branch finalHospital = hospital;
        modules.forEach(module -> {
             String id = HealthCareUtils.createUniqueId(module.getId() + new Date() + UUID.randomUUID());
             hospitalModuleList.add(BranchModule.builder()
                     .id(id)
                     .branch(finalHospital)
                     .status(Boolean.TRUE)
                     .module(module)
                     .createdAt(dateService.getCurrentDateTime())
                     .updatedAt(dateService.getCurrentDateTime())
                     .build()
             );
        });

        branchModuleRepository.saveAll(hospitalModuleList);
        log.info("Hospital created for organisation " + createHospitalRequest.getOrganisationId() + "  Hospital Id -   "+ finalHospital.getId());

        // Create New Role of Hospital Admin
       Roles role = rolesRepository.save(Roles.builder()
                       .id(HealthCareUtils.createUniqueId(hospital.getId() + new Date() + UUID.randomUUID()))
                       .branch(hospital)
                       .desc("Hospital Admin for Hospital " + hospital.getId())
                       .status(true)
                       .organisation(org)
                       .name(RoleNameEnum.BRANCH_ADMIN.name())
               .build()
       );

       userRolesRepository.save(UserRoles.builder()
                       .id(HealthCareUtils.createUniqueId(role.getId() + new Date() + UUID.randomUUID()))
                       .role(role)
                       .status(true)
                       .user(user)
               .build()
       );

        List<String> modulesList = modules.stream().map(branchModule -> branchModule.getModule().getModuleId()).collect(Collectors.toList());
        List<Features> organisationFeatures = organisationFeatureRepository.findByOrganisationIdAndModuleModuleIdIn(org.getId(), modulesList)
                .stream().map(organisationFeature -> organisationFeature.getFeature()).collect(Collectors.toList());

        List<OrganisationFeaturePermission> permissions = organisationFeaturePermissionRepository.findByFeaturesIn(organisationFeatures);

        permissions.forEach(permission -> {
            String rolePermissionId = HealthCareUtils.createUniqueId(permission.getId() + new Date() + UUID.randomUUID());
            rolesPermissionRepository.save(RolesPermission.builder()
                    .role(role)
                    .organisationFeaturePermission(permission)
                    .status(Boolean.TRUE)
                    .id(rolePermissionId)
                    .build()
            );
        });

        organisationStaff.setHospital(hospital);
        organisationStaffRepository.save(organisationStaff);

        return uniqueId;
    }
    @Transactional
    @Override
    public  String updateHospital(CreateHospitalRequest createHospitalRequest)
    {
        Branch branch=null;
        if (branchRepository.existsByNameIgnoreCaseAndStatus(createHospitalRequest.getHospitalName(),true)) {
            {
                branch=branchRepository.findById(createHospitalRequest.getId()).get();
            }
        }
        Optional<Organisation> organisation = this.organisationRepository
                .findById(createHospitalRequest.getOrganisationId());
        if (organisation.isEmpty()) {
            log.error("Organisation does not exists");
            throw new ResourceNotFoundExeception("Organisation does not exists");
        }

        Organisation org = organisation.get();

        Country country = countryRepository.findById(Long.parseLong(createHospitalRequest.getAddressDto().getCountry())).get();
        State state = stateRepository.findById(Long.parseLong(createHospitalRequest.getAddressDto().getState())).get();
        City city = cityRepository.findById(Long.parseLong(createHospitalRequest.getAddressDto().getCity())).get();

        Branch hospital = Branch.builder()
                .id(createHospitalRequest.getId())
                .name(createHospitalRequest.getHospitalName())
                .desc(createHospitalRequest.getHospitalDesc())
                .email(createHospitalRequest.getHospitalEmail())
                .contactNo(createHospitalRequest.getMobileNumber())
                .logo(createHospitalRequest.getLogo())
                .addressLine(createHospitalRequest.getAddressDto().getAddressLine())
                .city(city)
                .state(state)
                .country(country)
                .landmark(createHospitalRequest.getAddressDto().getLandmark())
                .zipcode(createHospitalRequest.getAddressDto().getZipcode())
                .status(true)
                .organisation(org)
                .build();
        hospital = branchRepository.save(hospital);

        List<String> existingModuleList = branchModuleRepository.findAllByBranchId(createHospitalRequest.getId()).stream()
                .filter(branchModule -> branchModule.getModule().getModule().getType().equals(ModuleType.SERVICE))
                .map(branchModule -> branchModule.getModule().getId())
                .collect(Collectors.toList());

        List<String> updatedModule = createHospitalRequest.getModuleList()
                .stream()
                .filter(m -> !existingModuleList.contains(m))
                .collect(Collectors.toList());


        List<OrganisationModule> modules = organisationModuleRepository.findByOrganisationIdAndIdIn(createHospitalRequest.getOrganisationId(), updatedModule);


        if(modules.size() > 0) {

            List<BranchModule> hospitalModuleList = new ArrayList<>();
            Branch finalHospital = hospital;
            modules.forEach(module -> {
                String id = HealthCareUtils.createUniqueId(module.getId() + new Date() + UUID.randomUUID());
                hospitalModuleList.add(BranchModule.builder()
                        .id(id)
                        .branch(finalHospital)
                        .status(Boolean.TRUE)
                        .module(module)
                        .createdAt(dateService.getCurrentDateTime())
                        .updatedAt(dateService.getCurrentDateTime())
                        .build()
                );
            });

            branchModuleRepository.saveAll(hospitalModuleList);

            List<String> modulesList = modules.stream().map(branchModule -> branchModule.getModule().getModuleId()).collect(Collectors.toList());
            List<Features> organisationFeatures = organisationFeatureRepository.findByOrganisationIdAndModuleModuleIdIn(org.getId(), modulesList)
                    .stream().map(organisationFeature -> organisationFeature.getFeature()).collect(Collectors.toList());

            List<OrganisationFeaturePermission> permissions = organisationFeaturePermissionRepository.findByFeaturesIn(organisationFeatures);
            UserRoles userRole = userRolesRepository.findByRoleNameAndRoleBranchId(RoleNameEnum.BRANCH_ADMIN.toString(), createHospitalRequest.getId());

            permissions.forEach(permission -> {
                String rolePermissionId = HealthCareUtils.createUniqueId(permission.getId() + new Date() + UUID.randomUUID());
                rolesPermissionRepository.save(RolesPermission.builder()
                        .role(userRole.getRole())
                        .organisationFeaturePermission(permission)
                        .status(Boolean.TRUE)
                        .id(rolePermissionId)
                        .build()
                );
            });
        }

        return hospital.getId();
    }

    @Override
    public Page<Branch> getAllHospitalByOrganisationId(BaseRequest baseRequest) {
        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if (baseRequest.getSortField() != null) {
            if (baseRequest.getSortDirection().equals("asc")) {
                pagination = pagination.withSort(Sort.by(baseRequest.getSortField()).ascending());
            } else {
                pagination = pagination.withSort(Sort.by(baseRequest.getSortField()).descending());
            }
        }
        if (baseRequest.getOrganisationId() != null) {
            return branchRepository.findAllByOrganisationIdAndStatus(baseRequest.getOrganisationId(), true, pagination);
        } else {
            throw new ResourceNotFoundExeception("organisation id is not found ");
        }
    }

    @Override
    public List<User> getAllUsersForHospitalByNameAndMobileNumber(AvailablePatientDTO requestParam) {
        Optional<User> optionalUser=userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(requestParam.getMobileNumber());
        if(!optionalUser.isPresent())
        {
            throw new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
        }


        return optionalUser.stream().collect(Collectors.toList());

    }

    @Transactional
    @Override
    public void deleteHospital(String hospitalId) throws ResourceNotFoundExeception {
        if(branchRepository.existsById(hospitalId)) {
            branchRepository.updateHospitalStatus(hospitalId);
            return;
        }
        throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);

    }

    @Override
    public List<DiscountAuthorityDto> getAllDiscountAuthority(String hospitalId) {
        if (!branchRepository.existsById(hospitalId)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        return discountAuthorityRepository.findByHospitalId(hospitalId);

    }

    @Transactional()
    @Override
    public String createDiscountAuthority(DiscountAuthorityRequest discountAuthorityRequest) {
        if (!branchRepository.existsById(discountAuthorityRequest.getHospitalId())) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        if (!userProfileRepository.existsById(discountAuthorityRequest.getAuthorityId())) {
            throw new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
        }
        DiscountAuthority discountAuthority=null;

        if (discountAuthorityRepository.existsByAuthorityId(discountAuthorityRequest.getAuthorityId())) {
            if (discountAuthorityRepository.existsByAuthorityIdAndStatus(discountAuthorityRequest.getAuthorityId(), true)) {
                log.error("DiscountAuthority Already exists" + discountAuthorityRequest.getAuthorityId());
                throw new EntityAlreadyExistsException("Discount Authority Already exists.");
            }
            if (discountAuthorityRepository.existsByAuthorityIdAndStatus(discountAuthorityRequest.getAuthorityId(), false)) {
                log.info("false");
                DiscountAuthorityUpdateRequest discountAuthorityUpdateRequest = new DiscountAuthorityUpdateRequest();
                discountAuthorityUpdateRequest.setAuthorityId(discountAuthorityRequest.getAuthorityId());
                discountAuthorityUpdateRequest.setHospitalId(discountAuthorityRequest.getHospitalId());
                discountAuthorityUpdateRequest.setLimitPercentage(discountAuthorityRequest.getLimitPercentage());
                discountAuthority = discountAuthorityRepository.getByAuthorityId(discountAuthorityRequest.getAuthorityId());
                discountAuthority.setMaximumAmount(discountAuthorityRequest.getLimitAmount());
                discountAuthority.setStatus(Boolean.TRUE);
                discountAuthority.setLimitPercentage(discountAuthorityRequest.getLimitPercentage());
                discountAuthorityRepository.save(discountAuthority);


            }
        } else {

            discountAuthority = discountAuthorityRepository.save(
                    DiscountAuthority.builder()
                            .id(UUID.randomUUID().toString())
                            .authority(UserProfile.builder().id(discountAuthorityRequest.getAuthorityId()).build())
                            .hospital(Branch.builder().id(discountAuthorityRequest.getHospitalId()).build())
                            .maximumAmount(discountAuthorityRequest.getLimitAmount())
                            .status(true)
                            .limitPercentage(discountAuthorityRequest.getLimitPercentage())
                            .build()
            );
        }

        if(discountAuthority ==null)
        {
            throw new ResourceNotFoundExeception(Message.NO_DISCOUNT_AUTHORITY_AVAILABLE);
        }

        return discountAuthority.getId();
    }

    @Transactional
    @Override
    public void updateDiscountAuthority(DiscountAuthorityUpdateRequest discountAuthorityRequest) {
        if (!branchRepository.existsById(discountAuthorityRequest.getHospitalId())) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }



        if (!discountAuthorityRepository.existsById(discountAuthorityRequest.getId())) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }

        Optional<DiscountAuthority> optionalDiscountAuthority=discountAuthorityRepository.findById(discountAuthorityRequest.getId());
        if(!optionalDiscountAuthority.isPresent())
        {
            throw  new ResourceNotFoundExeception(Message.NO_DISCOUNT_AUTHORITY_AVAILABLE);
        }

        DiscountAuthority discountAuthority = optionalDiscountAuthority.get();
        discountAuthority.setMaximumAmount(discountAuthorityRequest.getLimitAmount());
        discountAuthority.setLimitPercentage(discountAuthorityRequest.getLimitPercentage());
        discountAuthority.setStatus(true);
        discountAuthorityRepository.save(discountAuthority);
    }

    @Transactional
    @Override
    public void deleteDiscountAuthority(String discountAuthorityId) throws ResourceNotFoundExeception {
        if (discountAuthorityRepository.existsById(discountAuthorityId)) {
            discountAuthorityRepository.updateDiscountAuthorityStatus(discountAuthorityId);
            return;
        }
        throw new ResourceNotFoundExeception(Message.INVALID_ID);
    }

    @Override
    public void createExpense(SaveExpenseRequest saveExpenseRequest) {
        if(!ObjectUtils.isEmpty(saveExpenseRequest.getId()) && !expenseRepository.existsById(saveExpenseRequest.getId())) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }
        if(!branchRepository.existsByIdAndStatus(saveExpenseRequest.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        if(!controlUnitRepository.existsByIdAndStatus(saveExpenseRequest.getType(), true)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }

        if(!userProfileRepository.existsByIdAndStatus(saveExpenseRequest.getApprovedById(), true)) {
            throw new ResourceNotFoundExeception("Invalid Approver Id.");
        }

        if(saveExpenseRequest.isReceiverFromStaff() && !userProfileRepository.existsByIdAndStatus(saveExpenseRequest.getReceiverFromStaffId(), true)) {
            throw new ResourceNotFoundExeception("Invalid Receiver Id.");
        }

        String uniqueId = ObjectUtils.isEmpty(saveExpenseRequest.getId()) ? HealthCareUtils
                .createUniqueId(saveExpenseRequest.getHospitalId() + new Date() + UUID.randomUUID()) : saveExpenseRequest.getId();

        Expense expense = Expense.builder()
                .id(uniqueId)
                .receiverFromStaff(saveExpenseRequest.isReceiverFromStaff() ? UserProfile.builder().id(saveExpenseRequest.getReceiverFromStaffId()).build() : null)
                .approvedBy(UserProfile.builder().id(saveExpenseRequest.getApprovedById()).build())
                .type(ControlUnit.builder().id(saveExpenseRequest.getType()).build())
                .amount(saveExpenseRequest.getAmount())
                .isReceiverStaff(saveExpenseRequest.isReceiverFromStaff())
                .receiverOutSideStaff(saveExpenseRequest.isReceiverFromStaff() ? null : saveExpenseRequest.getReceiverOutSideStaff())
                .hospital(Branch.builder().id(saveExpenseRequest.getHospitalId()).build())
                .status(true)
                .build();

        expenseRepository.save(expense);
    }

    @Override
    public Page<ExpenseDTO> getExpense(ExpenseRequestDTO expenseRequestDTO) {
        PageRequest pagination = PageRequest.of(expenseRequestDTO.getPageNumber(), expenseRequestDTO.getPageSize());
        if(expenseRequestDTO.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(expenseRequestDTO.getSortDirection().toUpperCase()), expenseRequestDTO.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "createdDate")));
        }

        if(ObjectUtils.isEmpty(expenseRequestDTO.getApprovedBy())) {
            expenseRequestDTO.setApprovedBy(null);
        }

        if(ObjectUtils.isEmpty(expenseRequestDTO.getHospitalId())) {
            expenseRequestDTO.setHospitalId(null);
        }

        if(ObjectUtils.isEmpty(expenseRequestDTO.getStartDate()) || ObjectUtils.isEmpty(expenseRequestDTO.getEndDate())) {
            expenseRequestDTO.setStartDate(null);
            expenseRequestDTO.setEndDate(null);
        }

        return expenseRepository.findExpense(
                expenseRequestDTO.getHospitalId(),
                expenseRequestDTO.getApprovedBy(),
                expenseRequestDTO.getStartDate(),
                expenseRequestDTO.getEndDate(),
                pagination
        );
    }

    @Override
    @Transactional
    public void deleteExpense(String expenseId) {
        if(!expenseRepository.existsById(expenseId)) {
            throw new ResourceNotFoundExeception("No Expense found with this id");
        }

        expenseRepository.deleteExpense(expenseId);
    }

    @Override
    public ExpenseDTO getExpenseById(String expenseId) {
        if(!expenseRepository.existsById(expenseId)) {
            throw new ResourceNotFoundExeception("No Expense found with this id");
        }
     Optional<Expense> optionalExpense=expenseRepository.findById(expenseId);
        if(!optionalExpense.isPresent())
        {
            throw new ResourceNotFoundExeception(Message.INVALID_EXPENSE_DETAIL);
        }
        Expense expense = optionalExpense.get();

        return new ExpenseDTO(expense);
    }

    @Override
    public List<StaffDTO> getAllUsersByHospital(BaseRequest baseRequest) {
        if(ObjectUtils.isEmpty(baseRequest.getHospitalId()) || ObjectUtils.isEmpty(baseRequest.getOrganisationId())) {
            throw new ResourceNotFoundExeception("Please provide a valid hospital and organisation id");
        }

        return organisationStaffRepository.findAllByOrganisationIdAndHospitalId(baseRequest.getOrganisationId(), baseRequest.getHospitalId())
                .stream().map(organisationStaff -> StaffDTO.builder()
                        .id(organisationStaff.getPersonalDetails().getId())
                        .name(organisationStaff.getPersonalDetails().getFirstName() + " " + organisationStaff.getPersonalDetails().getLastName())
                        .build()
                ).collect(Collectors.toList());
    }

    @Override
    public HospitalResonse getHospitalById(String hospitalId) {
        if(!branchRepository.existsByIdAndStatus(hospitalId, Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        HospitalResonse hospitalResponse = new HospitalResonse(branchRepository.findById(hospitalId).get());
        List<String> modules = branchModuleRepository.findAllByBranchId(hospitalId).stream()
                .filter(branchModule -> branchModule.getModule().getModule().getType().equals(ModuleType.SERVICE))
                .map(branchModule -> branchModule.getModule().getId())
                .collect(Collectors.toList());
        hospitalResponse.setModuleList(modules);
        UserRoles userRole = userRolesRepository.findByRoleNameAndRoleBranchId(RoleNameEnum.BRANCH_ADMIN.toString(), hospitalId);

        List<UserProfile> userProfiles = userProfileRepository.findByUserIdAndUserType(userRole.getUser().getId(), UserType.STAFF);
        if(userProfiles.size() == Integer.valueOf(1)) {
            UserProfile user = userProfiles.get(Integer.valueOf(0));
            hospitalResponse.setUserDropDown(UserDropDownDTO.builder()
                    .userId(user.getUser().getId())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .userPersonalDetailId(user.getId())
                    .mobileNumber(user.getUser()!=null?user.getUser().getMobileNumber():null)
                    .build());
        }
        hospitalResponse.setUserId(userRole.getUser().getId());

        return hospitalResponse;
    }

}
