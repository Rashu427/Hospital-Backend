package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.ModuleType;
import com.nexdew.sum.healthcare.constants.RoleNameEnum;
import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.entity.Module;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.CommonRequestParam;
import com.nexdew.sum.healthcare.model.request.CreateOrganisationRequest;
import com.nexdew.sum.healthcare.model.request.EmailDetails;
import com.nexdew.sum.healthcare.model.request.OrganisationRequest;
import com.nexdew.sum.healthcare.model.response.UserDropDownDTO;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IOrganisationService;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrganisationService implements IOrganisationService {

    private final OrganisationRepository organisationRepository;

    private final UserRepository userRepository;
    private final UserProfileRepository userPersonalDetailRepository;

    private final PasswordEncoder passwordEncoder;

    private final OrganisationModuleRepository organisationModuleRepository;

    private final OrganisationFeatureRepository organisationFeatureRepository;

    private final FeatureRepository featureRepsitory;

    private final PermissionRepository permissionRepository;

    private final RolesPermissionRepository rolesPermissionRepository;

    private final RolesRepository rolesRepository;

    private final UserRolesRepository userRolesRepository;

    private final DateService dateService;

    private final ModuleRepository moduleRepository;

    private final OrganisationFeaturePermissionRepository organisationFeaturePermissionRepository;
    private final EmailServiceImpl emailServiceImpl;
    private final OrganisationStaffRepository organisationStaffRepository;


    @Override
    @Transactional
    public String createOrganisation(CreateOrganisationRequest createOrganisationRequest, String currentUser) {

        // create an organisation
        log.info("create a new organisation");

        Optional<User> optionalUser = userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(currentUser);

        if (!optionalUser.isPresent()) {
            throw new EntityAlreadyExistsException(Message.USER_NOT_EXIST);
        }

        User user = optionalUser.get();

        Organisation checkOrganisation = user.getOrganisation();

        if(checkOrganisation != null) {
            throw new EntityAlreadyExistsException("User already has an organisation.");
        }

        if (organisationRepository.existsByNameIgnoreCase(createOrganisationRequest.getOrganisationName())) {
            throw new EntityAlreadyExistsException("Organisation Already exists");
        }


        String uniqueId = HealthCareUtils.createUniqueId(
                currentUser + new Date() + UUID.randomUUID());

        Organisation organisation = Organisation.builder()
                .id(uniqueId)
                .name(createOrganisationRequest.getOrganisationName())
                .desc(createOrganisationRequest.getOrganisationDesc())
                .email(currentUser)
                .logo(createOrganisationRequest.getOrganisationLogo())
                .prefix(createOrganisationRequest.getPrefix())
                .status(true)
                .build();

        Organisation organisationEntity = organisationRepository.save(organisation);
        user.setOrganisation(organisationEntity);

        //Update User Personal Detail
        List<UserProfile> personalDetails = userPersonalDetailRepository.findByUserIdAndUserType(user.getId(), UserType.SUPER_ADMIN);
        if(personalDetails.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
        }
        if(personalDetails.size() > 1) {
            throw  new ResourceNotFoundExeception(Message.USER_PATIENT);
        }
        UserProfile personalDetail = personalDetails.get(0);

        userPersonalDetailRepository.save(personalDetail);

        EmailDetails emailDetails = new EmailDetails();
        emailDetails.setRecipient(uniqueId);
        emailDetails.setMsgBody("Hey!,\n\n This is simple Email \n\n Thanks");
        emailDetails.setSubject("organisation successfully created");

        this.emailServiceImpl.sendSimpleMail(emailDetails);
        log.info("Organisation created");

        user.setNextStep("PURCHASE_MODULE");

        userRepository.save(user);

        return uniqueId;

    }

    @Override
    public List<UserDropDownDTO> getAllUserByOrganisation(CommonRequestParam baseRequest, Principal principal) throws ResourceNotFoundExeception {

        List<UserType> userTypes = new ArrayList<>();
        userTypes.add(UserType.ORG_ADMIN);
        userTypes.add(UserType.OTHER);

        List<UserProfile> users = organisationStaffRepository.findAllByOrganisationIdAndHospitalIdNull(baseRequest.getOrganisationId())
                .stream()
                .map(organisationStaff -> organisationStaff.getPersonalDetails())
                .collect(Collectors.toList());

        return users.stream().map(user -> UserDropDownDTO.builder()
                .userId(user.getUser().getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .userPersonalDetailId(user.getId())
                .mobileNumber(user.getUser()!=null?user.getUser().getMobileNumber():null)
                .build()).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public String asignFeatureModuleRolePermission(OrganisationRequest organisationRequest, String currentUser) {

        Optional<Organisation> orgId = this.organisationRepository.findById(organisationRequest.getOrganisationId());
        if (orgId.isPresent()) {
            Organisation organisation = orgId.get();
            organisation.setEmail(currentUser);
            organisation=organisationRepository.save(organisation);
            this.saveOrganisationModule(organisation, organisationRequest.getModuleList(), currentUser);
            return "Organisation feature module role assign successfully";
        } else {
            throw new ResourceNotFoundExeception("organisation id not found");
        }
    }

    @Override
    public List<OrganisationModule> getAllModuleByOrganisation(String organisationId) {
        return organisationModuleRepository.findByOrganisationIdAndModuleType(organisationId, ModuleType.SERVICE);
    }

    public void saveOrganisationModule(Organisation savedOrganisation, List<String> moduleList, String currentUser) {
        if (moduleList != null && !moduleList.isEmpty()) {
            Optional<User> userOpt = this.userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(currentUser);
            List<OrganisationModule> orgModuleList = new ArrayList<>();
            moduleList.forEach(moduleId -> {
                String
                        uniqueId = HealthCareUtils.createUniqueId(moduleId + new Date() + UUID.randomUUID());

                orgModuleList.add(OrganisationModule.builder()
                        .module(new Module(moduleId))
                        .organisation(savedOrganisation)
                        .status(true)
                        .id(uniqueId)
                        .createdAt(dateService.getCurrentDateTime())
                        .updatedAt(dateService.getCurrentDateTime())
                        .build());
            });

            // SAVE ALL CONFIG MODULE TO ORG_ADMIN HERE
            List<Module> modules = moduleRepository.findAllByTypeInAndStatus(
                    List.of(ModuleType.CONFIG, ModuleType.ORGANISATION_CONFIG, ModuleType.CORE),
                    true
            );

            modules.forEach(module -> {
                String uniqueId = HealthCareUtils.createUniqueId(module.getModuleId() + new Date() + UUID.randomUUID());

                orgModuleList.add(OrganisationModule.builder()
                        .module(module)
                        .organisation(savedOrganisation)
                        .status(true)
                        .id(uniqueId)
                        .createdAt(dateService.getCurrentDateTime())
                        .updatedAt(dateService.getCurrentDateTime())
                        .build());
            });
            organisationModuleRepository.saveAll(orgModuleList);

            List<String> modulesList = orgModuleList.stream().map(organisationModule -> organisationModule.getModule().getModuleId()).collect(Collectors.toList());

            List<OrganisationFeature> orgFeatureList = new ArrayList<>();

            List<Features> features = featureRepsitory.findByModuleModuleIdIn(modulesList);

            if (features != null && !features.isEmpty()) {
                features.forEach(feature -> {
                    String
                            uniqueId = HealthCareUtils.createUniqueId(feature.getFeatureId() + new Date() + UUID.randomUUID());

                    orgFeatureList.add(OrganisationFeature.builder().feature(feature).organisation(savedOrganisation)
                            .status(true).id(uniqueId).module(feature.getModule()).createdAt(dateService.getCurrentDateTime())
                            .updatedAt(dateService.getCurrentDateTime()).build());
                });

                String roleId = HealthCareUtils.createUniqueId(savedOrganisation.getId() + new Date() + UUID.randomUUID());
                Roles roles = Roles.builder().status(Boolean.TRUE).name(RoleNameEnum.ORG_ADMIN.toString())
                        .organisation(savedOrganisation).id(roleId).build();

                Roles roles1 = rolesRepository.save(roles);
                String userRoleId = HealthCareUtils.createUniqueId(roles1.getId() + new Date() + UUID.randomUUID());
                if(userOpt.isEmpty())
                {
                    throw  new ResourceNotFoundExeception(Message.USER_NOT_EXIST);
                }
                UserRoles userRoles = UserRoles.builder().user(userOpt.get()).role(roles1).id(userRoleId).status(Boolean.TRUE).build();
                userRolesRepository.save(userRoles);
                List<Permission> permissions = permissionRepository.findByFeatureIn(features);


                permissions.forEach(permission -> {
                    String uniqueId = HealthCareUtils.createUniqueId(permission.getId() + new Date() + UUID.randomUUID());
                    OrganisationFeaturePermission organisationFeaturePermission = OrganisationFeaturePermission.builder()
                            .features(permission.getFeature())
                            .organisation(savedOrganisation)
                            .permission(permission)
                            .id(uniqueId)
                            .identifier(permission.getIdentifier())
                            .build();
                    organisationFeaturePermission = organisationFeaturePermissionRepository.save(organisationFeaturePermission);
                    rolesPermissionRepository.save(RolesPermission.builder()
                            .role(roles1)
                            .organisationFeaturePermission(organisationFeaturePermission)
                            .status(Boolean.TRUE)
                            .id(uniqueId)
                            .build()
                    );
                });

                organisationFeatureRepository.saveAll(orgFeatureList);
            }
            User user=null;
            if (userOpt.isPresent()) {
                user = userOpt.get();
                user.setNextStep("DASHBOARD");
                user.setProfileCompleted(true);
                userRepository.save(user);
            }

        }
    }


}

