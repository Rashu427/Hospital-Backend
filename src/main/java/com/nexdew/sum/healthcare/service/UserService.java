package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.config.SessionUtil;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.UserStatus;
import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.*;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.ReferredUserResponseDTO;
import com.nexdew.sum.healthcare.model.response.UserDetailResponse;
import com.nexdew.sum.healthcare.model.response.UserInformation;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.impl.AddressService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import com.nexdew.sum.healthcare.util.PasswordEncryiptAndDecryipt;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Configuration
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRolesRepository userRoleRepository;
    private final RolesRepository rolesRepository;
    private final UserProfileRepository userPersonalDetailRepository;
    private final OrganisationRepository organisationRepository;
    private final RolesPermissionRepository rolesPermissionRepository;

    private final BranchRepository hospitalRepository;
    private final OrganisationStaffRepository organisationStaffRepository;
    private final OrganisationFeaturePermissionRepository organisationFeaturePermissionRepository;
    private final AddressService addressService;
    private final AddressRepository addressRepository;

    private final ControlUnitRepository controlUnitRepository;
    private final ReferredUserRepository referredUserRepository;
    private User userData = null;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(username).orElseThrow(() -> new RuntimeException("User not found " + username));
        userData = new User();
        userData.setId(user.getId());
        List<Roles> role = new ArrayList<>();
        UserInformation userInformation = new UserInformation();
        List<UserRoles> findByUserId = this.userRoleRepository.findByUserId(user.getId());
        if (!findByUserId.isEmpty()) {
            findByUserId.forEach(userId -> {
                Roles roles = rolesRepository.findByIdAndStatus(userId.getRole().getId(), true);
                role.add(roles);
            });
        }
        userInformation.setRoles(role);
        userInformation.setMobileNumber(user.getMobileNumber());
        userInformation.setPassword(user.getPassword());
        return userInformation;
    }

    public ApiResponse signin(SigninDto signinDto, HttpServletRequest httpServletRequest){
        User user = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(signinDto.getUsername()).orElse(null);
        ApiResponse apiResponse = new ApiResponse();
        if(user == null){
            log.error("User with username {} does not exist", signinDto.getUsername());
            apiResponse.setStatus(HttpStatus.UNAUTHORIZED);
            apiResponse.setMessage("User does not exist");
        }else if(!passwordMatches(signinDto.getPassword(), user.getPassword())){
            log.error("password does not match");
            apiResponse.setStatus(HttpStatus.UNAUTHORIZED);
            apiResponse.setMessage("Password does not match");
        }else{
            HttpSession session = signInUser(user, httpServletRequest);
            SecurityContext sc = SecurityContextHolder.getContext();
            org.springframework.security.core.userdetails.User princpal = new org.springframework.security.core.userdetails.User(signinDto.getUsername(), signinDto.getPassword(), List.of());
            sc.setAuthentication(new UsernamePasswordAuthenticationToken(princpal, session.getId(), null ));
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);
            apiResponse.setStatus(HttpStatus.FOUND);
            apiResponse.setMessage("Success");
            apiResponse.setData(session.getId());
        }
        return apiResponse;
    }

    private HttpSession signInUser(User user, HttpServletRequest httpServletRequest){
        HttpSession session = httpServletRequest.getSession();
        httpServletRequest.changeSessionId();
        SessionUtil.setCurrentUserId(session, user.getMobileNumber());
        return session;
    }

    @SneakyThrows
    private boolean passwordMatches(String password, String passwordHash){
        return passwordEncoder.matches(password, passwordHash);
    }

    public String changePassword(ChangePasswordRequest changePasswordRequest, Principal principal) {
        String message = "Password change successfully";
        Optional<User> userOpt = this.userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(principal.getName());
        if (userOpt.isPresent()) {
            PasswordEncryiptAndDecryipt passwordEncryiptAndDecryipt = new PasswordEncryiptAndDecryipt();
            User user = userOpt.get();
            if (changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) {
                String newPassword = passwordEncryiptAndDecryipt.passwordEncrypt(changePasswordRequest.getNewPassword());
                if (this.passwordEncoder.matches(newPassword, user.getPassword())) {
                    throw new EntityAlreadyExistsException.CommonMessageExecption(
                            "Current password is same as old password please chose a different password.");
                } else {
                    user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
                    this.userRepository.save(user);
                }
            } else {
                throw new EntityAlreadyExistsException.CommonMessageExecption("New password should be same as confirm password.");
            }
        }
        return message;
    }

    public List<OrganisationStaffDto> getAllStaffUser(BaseRequest baseRequest){
        List<OrganisationStaffDto> organisationStaffs= null;
        if(!ObjectUtils.isEmpty(baseRequest.getHospitalId()) && !ObjectUtils.isEmpty(baseRequest.getOrganisationId())){
            organisationStaffs = organisationStaffRepository.findAllByOrganisationIdAndHospitalId(baseRequest.getOrganisationId(), baseRequest.getHospitalId())
                    .stream().map(organisationStaff -> OrganisationStaffDto.builder().id(organisationStaff.getId()).personalDetail(organisationStaff.getPersonalDetails())
                            .address(convertAddressToDTO(addressRepository.findByUserProfileIdAndForemost(organisationStaff.getPersonalDetails().getId(), Boolean.TRUE)))
                            .roleIds(
                                    userRoleRepository.findByUserId(organisationStaff.getPersonalDetails().getUser().getId())
                                            .stream().map(userRoles -> RoleDto.builder().id(userRoles.getRole().getId()).name(userRoles.getRole().getName()).build()).collect(Collectors.toList())
                            ).build()).collect(Collectors.toList());
        } else if(!ObjectUtils.isEmpty(baseRequest.getOrganisationId())){
            organisationStaffs = organisationStaffRepository.findAllByOrganisationIdAndHospitalIdNull(baseRequest.getOrganisationId())
                    .stream().map(organisationStaff -> OrganisationStaffDto.builder().id(organisationStaff.getId()).personalDetail(organisationStaff.getPersonalDetails())
                            .address(convertAddressToDTO(addressRepository.findByUserProfileIdAndForemost(organisationStaff.getPersonalDetails().getId(), Boolean.TRUE)))
                            .roleIds(
                            userRoleRepository.findByUserId(organisationStaff.getPersonalDetails().getUser().getId())
                                    .stream().map(userRoles -> RoleDto.builder().id(userRoles.getRole().getId()).name(userRoles.getRole().getName()).build()).collect(Collectors.toList())
                    ).build()).collect(Collectors.toList());
        }
        return organisationStaffs;
    }

    public List<StaffDTO> getStaffForDropDown(BaseRequest baseRequest) {
        if(!organisationRepository.existsByIdAndStatus(baseRequest.getOrganisationId(), true)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }
        if(!hospitalRepository.existsByIdAndStatus(baseRequest.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }
        return userPersonalDetailRepository.getStaffForDropDown(baseRequest.getHospitalId());
    }

    AddressDto convertAddressToDTO(Address address){
        if(address == null) return new AddressDto();
        return AddressDto.builder()
                .id(address.getId())
                .addressLine(address.getAddressLine())
                .zipCode(address.getZipcode())
                .state(String.valueOf(address.getState()))
                .city(String.valueOf(address.getCity()))
                .landmark(address.getLandmark())
                .country(String.valueOf(address.getCountry()))
                .build();
    }

    public UserProfile saveUserProfile(UserProfile userProfile, NormalStaffUserRequest normalStaffUserRequest){
        userProfile.setFirstName(normalStaffUserRequest.getFirstName());
        userProfile.setLastName(normalStaffUserRequest.getLastName());
        userProfile.setAadharNumber(normalStaffUserRequest.getAadharCard());
        userProfile.setAvatar(normalStaffUserRequest.getAvatar());
        userProfile.setDob(normalStaffUserRequest.getDob());
        userProfile.setEmail(normalStaffUserRequest.getEmailAddress());
        userProfile.setFatherOrSpouseName(normalStaffUserRequest.getFatherOrSpouseName());
        userProfile.setGender(normalStaffUserRequest.getGender());
        userProfile.setStatus(Boolean.TRUE);
        userProfile.setSalutation(normalStaffUserRequest.getSalutation());
        userProfile.setMaritalStatus(normalStaffUserRequest.getMaritalStatus());
        userProfile = userPersonalDetailRepository.save(userProfile);
        return userProfile;
    }

    public void saveAddress(NormalStaffUserRequest normalStaffUserRequest, UserProfile userProfile) {
       CreateAddressRequest createAddressRequestData = new CreateAddressRequest();
        createAddressRequestData.setAddressLine(normalStaffUserRequest.getAddressLine());
        createAddressRequestData.setCity(normalStaffUserRequest.getCity());
        createAddressRequestData.setCountry(normalStaffUserRequest.getCountry());
        createAddressRequestData.setLandmark(normalStaffUserRequest.getLandmark());
        createAddressRequestData.setZipcode(normalStaffUserRequest.getZipCode());
        createAddressRequestData.setState(normalStaffUserRequest.getState());
        addressService.saveOrUpdateAddress( createAddressRequestData, userProfile);
    }

    @Transactional
    public String updateStaffUser(NormalStaffUserRequest baseRequest){
        OrganisationStaff organisationStaff = organisationStaffRepository.findById(baseRequest.getId()).orElse(null);
        if(organisationStaff == null) throw new ResourceNotFoundExeception("User not found");
        saveUserProfile(organisationStaff.getPersonalDetails(), baseRequest);
        Address address = addressRepository.findByUserProfileIdAndForemost(organisationStaff.getPersonalDetails().getId(), Boolean.TRUE);
        CreateAddressRequest createAddressRequest = new CreateAddressRequest();
        createAddressRequest.setId(address.getId());
        saveAddress(baseRequest, organisationStaff.getPersonalDetails());
        userRoleRepository.deleteAllByUserId(organisationStaff.getPersonalDetails().getUser().getId());
        List<UserRoles> userRoles = new ArrayList<>();
        baseRequest.getRoleIds().forEach(roleId->{
            String rid = HealthCareUtils.createUniqueId(roleId + new Date() + UUID.randomUUID());
            userRoles.add(UserRoles.builder().id(rid).status(Boolean.TRUE).role(Roles.builder().id(roleId).build()).user(organisationStaff.getPersonalDetails().getUser()).build());
        });

        userRoleRepository.saveAll(userRoles);
        return "Roles Updated Successfully";
    }

    @Transactional
    public String deleteStaffUser(String id){
        OrganisationStaff organisationStaff = organisationStaffRepository.findById(id).orElse(null);
        if(organisationStaff == null) throw new ResourceNotFoundExeception("User not found");

        organisationStaffRepository.deleteByPersonalDetailsUserId(organisationStaff.getPersonalDetails().getUser().getId());
        userRoleRepository.deleteAllByUserId(organisationStaff.getPersonalDetails().getUser().getId());
        userPersonalDetailRepository.deleteAllByUserId(organisationStaff.getPersonalDetails().getUser().getId());
        userRepository.deleteById(organisationStaff.getPersonalDetails().getUser().getId());
        return "User Deleted Successfully";
    }

    @Transactional
    public String createStaffUser(NormalStaffUserRequest normalStaffUserRequest){
        Organisation organisation = organisationRepository.findById(normalStaffUserRequest.getOrganisationId()).orElse(null);
        if(organisation == null) throw new ResourceNotFoundExeception("Organisation Does Not Exists.");

        if(userRepository.existsByMobileNumberIgnoreCase(normalStaffUserRequest.getMobileNumber())){
            throw new EntityAlreadyExistsException("Mobile number already registered");
        }
        String userId = HealthCareUtils.createUniqueId(normalStaffUserRequest.getOrganisationId() + new Date() + UUID.randomUUID());
        User user = new User();
        user.setId(userId);
        user.setOrganisation(organisation);
        user.setPassword(passwordEncoder.encode(normalStaffUserRequest.getPassword()));
        user.setMobileNumber(normalStaffUserRequest.getMobileNumber());
        user.setNextStep("DASHBOARD");
        user.setStatus(Boolean.TRUE);
        user.setUsername(normalStaffUserRequest.getUserName());
        user.setProfileCompleted(Boolean.TRUE);
        user = userRepository.save(user);
        User finalUser = user;

        String profileId = HealthCareUtils.createUniqueId(finalUser.getId() + new Date() + UUID.randomUUID());
        UserProfile userProfile = new UserProfile();
        userProfile.setId(profileId);
        userProfile.setUser(finalUser);
        userProfile.setUserType(UserType.STAFF);
        userProfile = saveUserProfile(userProfile, normalStaffUserRequest);



        saveAddress(normalStaffUserRequest, userProfile);

        String id = HealthCareUtils.createUniqueId(userProfile.getId() + new Date() + UUID.randomUUID());
        OrganisationStaff organisationStaff = new OrganisationStaff();
        organisationStaff.setStatus(Boolean.TRUE);
        organisationStaff.setPersonalDetails(userProfile);
        organisationStaff.setId(id);
        organisationStaff.setOrganisation(normalStaffUserRequest.getOrganisationId()!=null? new Organisation(normalStaffUserRequest.getOrganisationId()): null);
        organisationStaff.setHospital(!ObjectUtils.isEmpty(normalStaffUserRequest.getHospitalId()) ? new Branch(normalStaffUserRequest.getHospitalId()): null);

        organisationStaffRepository.save(organisationStaff);
        List<UserRoles> userRoles = new ArrayList<>();
        if(normalStaffUserRequest.getRoleIds()!=null) {
            normalStaffUserRequest.getRoleIds().forEach(roleId -> {
                String rid = HealthCareUtils.createUniqueId(roleId + new Date() + UUID.randomUUID());
                userRoles.add(UserRoles.builder().id(rid).status(Boolean.TRUE).role(Roles.builder().id(roleId).build()).user(finalUser).build());
            });


            userRoleRepository.saveAll(userRoles);
        }


        return "Created User Successfully";
    }



    public String createUser(NomalUserRequest nomalUserRequest) {
        String uniqueId = HealthCareUtils.createUniqueId(nomalUserRequest.getEmail() + new Date() + UUID.randomUUID());
        if (userRepository.existsByMobileNumberIgnoreCase(nomalUserRequest.getMobileNumber())) {
            throw new EntityAlreadyExistsException("Email Already exists");
        }
        Branch hospital = new Branch();
        hospital.setId(nomalUserRequest.getHospitalId());

        Organisation organisation = new Organisation();
        organisation.setId(nomalUserRequest.getOrganisationId());
        User user = User.builder()
                .id(uniqueId)
                .status(true)
                .mobileNumber(nomalUserRequest.getMobileNumber())
                .username(nomalUserRequest.getFullName())
                .build();
        this.userRepository.save(user);

        return uniqueId;
    }

    @Transactional
   public User saveUser(UserRequest userRequest)
    {
        User user = null;
        Organisation organisation = new Organisation();
        organisation.setId(userRequest.getOrganisation());
        if (!userRepository.existsByMobileNumberIgnoreCase(userRequest.getMobileNumber())) {
            String userId = HealthCareUtils.createUniqueId("" + new Date() + UUID.randomUUID());
            user = User.builder()
                    .id(userId)
                    .mobileNumber(userRequest.getMobileNumber())
                    .password(passwordEncoder.encode("welcome@123"))
                    .nextStep("DASHBOARD")
                    .username(userRequest.getUsername())
                    .status(true)
                    .organisation(organisation)
                    .build();
        }
        else {
            //throw new EntityAlreadyExistsException("Mobile Already exists");
        }
        return userRepository.save(user);
    }

    public void signUp(SignupForm signupForm) {

        // CHECK IF USER EXIST BY MOBILE NUMBER
        if (userRepository.existsByMobileNumberIgnoreCase(signupForm.getMobileNumber())) {
            throw new EntityAlreadyExistsException(Message.MOBILE_NUMBER_EXIST);
        }

        // CREATE UNIQUE ID FOR USER
        String uniqueId = HealthCareUtils.createUniqueId(signupForm.getMobileNumber() + new Date() + UUID.randomUUID());


        User user = User.builder().
                id(uniqueId).
                password(passwordEncoder.encode(signupForm.getPassword())).
                status(true).
                mobileNumber(signupForm.getMobileNumber()).
                username(signupForm.getEmail()).
                profileCompleted(false).
                nextStep("ORG_SETUP").
                build();

        userRepository.save(user);

        String id = HealthCareUtils.createUniqueId(signupForm.getMobileNumber() + new Date() + UUID.randomUUID());

        UserProfile personalDetails = UserProfile.builder()
                .id(id)
                .firstName(signupForm.getFirstName())
                .lastName(signupForm.getLastName())
                .email(signupForm.getEmail())
                .userType(UserType.SUPER_ADMIN)
                .user(user)
                .status(true)
                .build();

       userPersonalDetailRepository.save(personalDetails);

    }

    public UserDetailResponse getLoginUser(String number) throws ResourceNotFoundExeception {
        Optional<User> optionalUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(number);
        if(optionalUser.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
        }

        User user = optionalUser.get();

        List<UserProfile> personalDetail = userPersonalDetailRepository.findByUserIdAndUserType(user.getId(), UserType.SUPER_ADMIN);
        if(personalDetail.isEmpty()) {
            personalDetail = userPersonalDetailRepository.findByUserIdAndUserType(user.getId(), UserType.STAFF);
        }
        if(personalDetail.isEmpty()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Staff User Does Not Exists");

        UserProfile userPersonalDetails = personalDetail.get(0);

        UserDetailResponse userDetailResponse = UserDetailResponse.builder()
            .username(user.getUsername())
            .id(user.getId())
            .userType(userPersonalDetails.getUserType())
            .mobileNumber(user.getMobileNumber())
            .profileCompleted(user.getProfileCompleted())
            .status(user.getStatus())
            .nextStep(user.getNextStep())
            .aadharNumber(userPersonalDetails.getAadharNumber())
            .dob(userPersonalDetails.getDob())
            .email(userPersonalDetails.getEmail())
            .userProfileId(userPersonalDetails.getId())
            .fatherOrSpouseName(userPersonalDetails.getFatherOrSpouseName())
            .firstName(userPersonalDetails.getFirstName())
            .lastName(userPersonalDetails.getLastName())
            .gender(userPersonalDetails.getGender())
            .maritalStatus(userPersonalDetails.getMaritalStatus())
            .avatar(userPersonalDetails.getAvatar())
            .build();


        userDetailResponse.setOrganisation(user.getOrganisation() != null ?
                OrganisationDto.builder()
                        .id(user.getOrganisation().getId())
                        .email(user.getOrganisation().getEmail())
                        .name(user.getOrganisation().getName())
                        .logo(user.getOrganisation().getLogo())
                        .build()
                : null);

        Set<String> roles = new HashSet<>();
        Set<String> permissions = new HashSet<>();

        if(userPersonalDetails.getUserType().equals(UserType.SUPER_ADMIN)) {
            roles.add(UserType.SUPER_ADMIN.name());
            permissions.add(UserType.SUPER_ADMIN.name());
        } else {
            List<UserRoles> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), Boolean.TRUE);
            roles = userRoles.stream().map(userRole -> userRole.getRole().getName()).collect(Collectors.toSet());

            permissions = rolesPermissionRepository.findAllByRoleIdInAndStatus(
                    userRoles.stream().map(userRoles1 -> userRoles1.getRole().getId()).collect(Collectors.toList()),
                    Boolean.TRUE
            ).stream().map(permission -> permission.getOrganisationFeaturePermission().getIdentifier()).collect(Collectors.toSet());

            OrganisationStaff organisationStaff = organisationStaffRepository.findByPersonalDetailsId(userPersonalDetails.getId());
            userDetailResponse.setHospital(new HospitalDto(organisationStaff.getHospital()));
        }


        userDetailResponse.setRoles(new ArrayList<>(roles));
        userDetailResponse.setPermissions(new ArrayList<>(permissions));

        return userDetailResponse;

    }

    public List<RolesPermission> getUserPermissionByRole(String userId){
        User user = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(userId).orElse(null);
        if(user == null) throw new ResourceNotFoundExeception("User not fount");
        List<UserRoles> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), Boolean.TRUE);
        return rolesPermissionRepository.findAllByRoleIdInAndStatus(userRoles.stream().map(userRoles1 -> userRoles1.getRole().getId()).collect(Collectors.toList()), Boolean.TRUE);
    }


    public void updateUser(UserDetailRequestDTO userRequest) throws ResourceNotFoundExeception {
        Optional<UserProfile> personalDetailOptional = userPersonalDetailRepository.findById(userRequest.getId());

        if(!personalDetailOptional.isPresent()) {
            throw  new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
        }


        UserProfile personalDetail = personalDetailOptional.get();

        Optional<User> userOptional = userRepository.findById(personalDetail.getUser().getId());

        if(!userOptional.isPresent()) {
            throw  new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
        }

        personalDetail.setAadharNumber(userRequest.getAadharNumber() != null ? userRequest.getAadharNumber() : personalDetail.getAadharNumber());
        personalDetail.setDob(userRequest.getDob() != null ? userRequest.getDob() : personalDetail.getDob());
        personalDetail.setEmail(userRequest.getEmail() != null ? userRequest.getEmail() : personalDetail.getEmail());
        personalDetail.setFirstName(userRequest.getFirstName() != null ? userRequest.getFirstName() : personalDetail.getFirstName());
        personalDetail.setLastName(userRequest.getLastName() != null ? userRequest.getLastName() : personalDetail.getLastName());
        personalDetail.setFatherOrSpouseName(userRequest.getFatherOrSpouseName() != null ? userRequest.getFatherOrSpouseName() : personalDetail.getFatherOrSpouseName());
        personalDetail.setGender(userRequest.getGender() != null ? userRequest.getGender() : personalDetail. getGender());
        personalDetail.setMaritalStatus(userRequest.getMaritalStatus() != null ? userRequest.getMaritalStatus() : personalDetail.getMaritalStatus());
        personalDetail.setAvatar(userRequest.getAvatar());
        userPersonalDetailRepository.save(personalDetail);

        User user = userOptional.get();
        user.setMobileNumber(userRequest.getMobileNumber());
        userRepository.save(user);
    }

    public void forgetPassword(String mobileNumber) throws ResourceNotFoundExeception {
        Optional<User> optionalUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(mobileNumber);
        if(!optionalUser.isPresent()) {
            throw new ResourceNotFoundExeception(Message.INVALID_MOBILE);
        }

        User user = optionalUser.get();
        user.setOtp("1111");

        Calendar c = Calendar.getInstance();
        c.add(Calendar.HOUR, 1);

        user.setOtpExpiredTime(c.getTimeInMillis());

        userRepository.save(user);
    }

    public void verifyOTP(VerifyOtpRequest verifyOtpRequest) {
        Optional<User> optionalUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(verifyOtpRequest.getMobileNumber());
        if(!optionalUser.isPresent()) {
            throw new ResourceNotFoundExeception("Please enter a valid mobile number.");
        }
        User user = optionalUser.get();
        Calendar c = Calendar.getInstance();
        if(user.getOtpExpiredTime() <= c.getTimeInMillis()) {
            throw new ResourceNotFoundExeception("This OTP is expired.");
        }

        if(user.getOtp().equals(verifyOtpRequest.getOtp())) {
            user.setOtp(null);
            user.setOtpExpiredTime(null);
            userRepository.save(user);
        }
    }

    public void changePasswordWithoutToken(ChangePasswordViaMobileNumberRequest changePasswordViaMobileNumberRequest) {
        Optional<User> optionalUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(changePasswordViaMobileNumberRequest.getMobileNumber());
        if(!optionalUser.isPresent()) {
            throw new ResourceNotFoundExeception("Please enter a valid mobile number.");
        }
        User user = optionalUser.get();

        if (changePasswordViaMobileNumberRequest.getNewPassword().equals(changePasswordViaMobileNumberRequest.getConfirmPassword())) {
            PasswordEncryiptAndDecryipt passwordEncryiptAndDecryipt = new PasswordEncryiptAndDecryipt();
            String newPassword = passwordEncryiptAndDecryipt.passwordEncrypt(changePasswordViaMobileNumberRequest.getNewPassword());
            if (this.passwordEncoder.matches(newPassword, user.getPassword())) {
                throw new EntityAlreadyExistsException.CommonMessageExecption(
                        "Current password is same as old password please chose a different password.");
            } else {
                user.setPassword(passwordEncoder.encode(changePasswordViaMobileNumberRequest.getNewPassword()));
                this.userRepository.save(user);
            }
        } else {
            throw new EntityAlreadyExistsException.CommonMessageExecption("New password should be same as confirm password.");
        }
    }

    public void createReferredUser(CreateReferredRequest createReferredRequest) {
        if(!controlUnitRepository.existsByIdAndStatus(createReferredRequest.getType(), true)) {
            throw new ResourceNotFoundExeception("Invalid Type");
        }

        if(!hospitalRepository.existsByIdAndStatus(createReferredRequest.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception("Invalid Hospital Id.");
        }

        if(!ObjectUtils.isEmpty(createReferredRequest.getId()) && !referredUserRepository.existsByIdAndStatus(createReferredRequest.getId(), true)) {
            throw new ResourceNotFoundExeception("Invalid user id for update.");
        }
        // CREATE UNIQUE ID FOR USER
        String uuid = ObjectUtils.isEmpty(createReferredRequest.getId()) ? HealthCareUtils.createUniqueId(createReferredRequest.getType() + new Date() + UUID.randomUUID()) : createReferredRequest.getId();

        ReferredUser user = ReferredUser.builder()
                .id(uuid)
                .userStatus(UserStatus.ACTIVE)
                .name(createReferredRequest.getName())
                .mobileNumber(createReferredRequest.getMobileNumber())
                .type(ControlUnit.builder().id(createReferredRequest.getType()).build())
                .hospital(Branch.builder().id(createReferredRequest.getHospitalId()).build())
                .status(true)
                .build();

        referredUserRepository.save(user);
    }

    public Page<ReferredUserResponseDTO> getReferredUsers(GetReferredUserRequest getReferredUserRequest) {
        PageRequest pagination = PageRequest.of(getReferredUserRequest.getPageNumber(), getReferredUserRequest.getPageSize());
        if(getReferredUserRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(getReferredUserRequest.getSortDirection().toUpperCase()), getReferredUserRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if(ObjectUtils.isEmpty(getReferredUserRequest.getSearchString())) {
            getReferredUserRequest.setSearchString(null);
        } else {
            getReferredUserRequest.setSearchString(getReferredUserRequest.getSearchString().toLowerCase());
        }

        if(ObjectUtils.isEmpty(getReferredUserRequest.getType())) {
            getReferredUserRequest.setType(null);
        }

        if(ObjectUtils.isEmpty(getReferredUserRequest.getMobileNumber())) {
            getReferredUserRequest.setMobileNumber(null);
        }


        if(!hospitalRepository.existsByIdAndStatus(getReferredUserRequest.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception(Message.INVALID_HOSPITAL_ID);
        }

        return referredUserRepository.getUsers(
                getReferredUserRequest.getHospitalId(),
                getReferredUserRequest.getType(),
                getReferredUserRequest.getMobileNumber(),
                getReferredUserRequest.getSearchString(),
                pagination
        );

    }

    @Transactional
    public void deleteReferredUser(String userId) {
        if(!ObjectUtils.isEmpty(userId) && !referredUserRepository.existsByIdAndStatus(userId, true)) {
            throw new ResourceNotFoundExeception("Invalid user id for update.");
        }

        referredUserRepository.deleteUser(userId);
    }

    public ReferredUserResponseDTO getReferredUser(String hospitalId, String userId) {

        if(!hospitalRepository.existsByIdAndStatus(hospitalId, true)) {
            throw new ResourceNotFoundExeception(Message.INVALID_HOSPITAL_ID);
        }

        if(!referredUserRepository.existsByIdAndStatus(userId, true)) {
            throw new ResourceNotFoundExeception("Invalid user id.");
        }

        return referredUserRepository.getUser(hospitalId, userId);
    }

    public List<StaffDTO> getReferredUserAsDropDown(String hospitalId) {
        if(!hospitalRepository.existsByIdAndStatus(hospitalId, true)) {
            throw new ResourceNotFoundExeception(Message.INVALID_HOSPITAL_ID);
        }

        return referredUserRepository.getReferredUserAsDropDown(hospitalId);
    }
}
