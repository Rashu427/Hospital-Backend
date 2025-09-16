package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.ModuleType;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.entity.Module;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.FeatureDto;
import com.nexdew.sum.healthcare.model.dto.ModuleDto;
import com.nexdew.sum.healthcare.model.dto.PermissionDto;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.MedicineResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IMasterService;
import com.nexdew.sum.healthcare.util.CsvUtils;
import com.nexdew.sum.healthcare.util.DateService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MasterServiceImpl implements IMasterService {

    private final ModuleRepository moduleRepository;
    private final BranchRepository branchRepository;

    private final FeatureRepository featureRepository;

    private final ControlUnitRepository controlUnitRepository;
    private final MedicineMasterRepository medMasterRepository;

    private final DateService dateService;

    private final PermissionRepository permissionRepository;

    private final BranchRepository hospitalRepository;
    private final ServiceRepository serviceRepository;

    @Override
    public List<Module> getAllModules() {
        return moduleRepository.findAllByTypeAndStatus(ModuleType.SERVICE, true);
    }

    @Override
    @Transactional
    public String createMasterData(MasterRequest masterRequest) {
        String moduleId = moduleRepository.save(convertModuleToEntity(masterRequest.getModule())).getModuleId();

        masterRequest.getModule().getFeatures().forEach(featureDto -> {
            String featureId = featureRepository.save(convertFeatureToEntity(featureDto, moduleId)).getFeatureId();
            featureDto.getPermissions().forEach(permissionDto -> permissionRepository.save(convertPermissionToEntity(permissionDto, featureId)));
        });
        return "Successfully created Master data";
    }

    @Override
    @Transactional
    public String createModule(MasterRequest masterRequest) {
        List<Module> modules = masterRequest.getModules().stream().map(this::convertModuleToEntity).collect(Collectors.toList());
        moduleRepository.saveAll(modules);
        return "Successfully created modules";
    }

    @Override
    @Transactional
    public String createFeature(MasterRequest masterRequest) {
        List<Features> features = masterRequest.getFeatures().stream().map(featureDto -> convertFeatureToEntity(featureDto, null)).collect(Collectors.toList());
        featureRepository.saveAll(features);
        return "Successfully created features";
    }

    @Override
    @Transactional
    public String createPermission(MasterRequest masterRequest) {
        List<Permission> permissions = masterRequest.getPermissions().stream().map(permissionDto -> convertPermissionToEntity(permissionDto, null)).collect(Collectors.toList());
        permissionRepository.saveAll(permissions);
        return "Successfully created permissions";
    }

    @Override
    public List<Features> getFeatureByModule(String moduleId) {
        return featureRepository.findByModuleModuleId(moduleId);
    }

    @Override
    public Page<ControlUnit> getAllControlUnits(FilterRequest filterRequest) {
        PageRequest of = PageRequest.of(filterRequest.getPageNumber(), filterRequest.getPageSize());
        PageRequest pagination = PageRequest.of(filterRequest.getPageNumber(), filterRequest.getPageSize());
        if (filterRequest.getSortField() != null) {
            if (filterRequest.getSortDirection().equals("asc")) {
                pagination = pagination.withSort(Sort.by(filterRequest.getSortField()).ascending());
            } else {
                pagination = pagination.withSort(Sort.by(filterRequest.getSortField()).descending());
            }
        }
        if (filterRequest.getSearchString() != null) {
            return controlUnitRepository.findAllByTypeIgnoreCaseAndStatus(filterRequest.getSearchString(), true, pagination);
        }
        return controlUnitRepository.findAllByStatus(true, of);
    }

    @Override
    public ControlUnit getControlUnitsById(String id) {
        Optional<ControlUnit> optionalControlUnit = controlUnitRepository.findById(id);
        if (!optionalControlUnit.isPresent()) {
            throw new ResourceNotFoundExeception(Message.INVALID_CONTROLUNIT);
        }
        return optionalControlUnit.get();
    }

    @Override
    public String addControlUnit(CreateControlUnitRequest createControlUnitRequest) {
        // create a control unit
        log.info("create a new control unit");

        if (controlUnitRepository.existsByTypeAndBranchAndValueIgnoreCase(createControlUnitRequest.getType().getdepartmentType(),
                new Branch(createControlUnitRequest.getHospitalId()),
                createControlUnitRequest.getValue())) {
            ControlUnit c = controlUnitRepository.findByTypeAndValueIgnoreCase(createControlUnitRequest.getType().getdepartmentType(),
                    createControlUnitRequest.getValue());
            if (!c.isStatus()) {
                c.setStatus(true);
                controlUnitRepository.save(c);
                return c.getId();
            }
            throw new EntityAlreadyExistsException("Combination Already exists");
        }
        String uniqueId = HealthCareUtils
                .createUniqueId(createControlUnitRequest.getValue() + new Date() + UUID.randomUUID());
        controlUnitRepository.save(ControlUnit.builder().id(uniqueId)
                .branch(new Branch(createControlUnitRequest.getHospitalId()))
                .type(createControlUnitRequest.getType().getdepartmentType()).value(createControlUnitRequest.getValue())
                .description(createControlUnitRequest.getDescription()).status(true)
                .build());
        return uniqueId;
    }
  @Transactional
    @Override
    public void addMedicineMaster(MedicineMasterRequest medMasterRequest) {
        log.info("create med master");
        if (medMasterRepository.existsByMedicineNameIgnoreCase(medMasterRequest.getMedicineName())) {
            throw new EntityAlreadyExistsException("Medicine Already exists");
        }

      Branch hospital = branchRepository.findById(medMasterRequest.getHospitalId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));
        medMasterRepository.save(MedicineMaster.builder()
                .medicineName(medMasterRequest.getMedicineName()).composition(medMasterRequest.getComposition()).status(true)
                        .hospital(hospital)
                .build());

    }

    @Transactional
    @Override
    public void updateMedicineMaster(MedicineMasterRequest medMasterRequest) {
        log.info("update med master");
        Optional<MedicineMaster> optionalMed = medMasterRepository.findById(medMasterRequest.getId());
        if (optionalMed.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.INVALID_MEDICINE);
        }
        MedicineMaster medicineMaster = optionalMed.get();
        medicineMaster.setMedicineName(medMasterRequest.getMedicineName());
        medicineMaster.setComposition(medMasterRequest.getComposition());
        medMasterRepository.save(medicineMaster);
    }

    @Transactional
    @Override
    public String deleteMedicineMaster(UUID medicineId) {
        Optional<MedicineMaster> optionalMedicineMaster=medMasterRepository.findById(medicineId);
        if(optionalMedicineMaster.isEmpty())
        {
            throw new ResourceNotFoundExeception(Message.INVALID_MEDICINE);
        }
        medMasterRepository.updateMedStatus(medicineId);

        return null;
    }

    @Override
    public MedicineResponse getMedicineMasterById(UUID medicineId) {
        Optional<MedicineMaster> optionalMedicineMaster = medMasterRepository.findById(medicineId);
        if(optionalMedicineMaster.isEmpty())
        {
            throw new ResourceNotFoundExeception(Message.INVALID_MEDICINE);
        }

        return new MedicineResponse(optionalMedicineMaster.get());
    }

    @Override
    public Map<String, List<Features>> getFeaturesGroupByModules() {
        Map<String, List<Features>> featureGroupByModuleMap = new HashMap<>();
        List<Module> modules = moduleRepository.findAllByTypeAndStatus(ModuleType.SERVICE, true);
        for (Module module : modules) {
            List<Features> features = featureRepository.findByModuleModuleIdAndStatus(module.getModuleId(), true);
            featureGroupByModuleMap.put(module.getName(), features);
        }
        return featureGroupByModuleMap;
    }

    @Override
    public List<ControlUnit> getControlListByType(String type, String hospitalId) {
        return controlUnitRepository.findAllByStatusAndTypeAndBranchId(Boolean.TRUE, type, hospitalId);
    }

    @Override
    public List<ControlUnit> getAllControlUnits(String hospitalId) {
        return controlUnitRepository.findByBranchAndStatus(new Branch(hospitalId), Boolean.TRUE);
    }
    @Override
    public  List<MedicineMaster> getAllMedicineList(String hospitalId)
    {
        return  medMasterRepository.findByHospitalIdAndStatus(hospitalId,Boolean.TRUE);
    }

    /**
     * @param controlUnitId
     * @return void
     * @apiNote Soft delete the control unit by id
     */
    @Transactional
    @Override
    public void deleteControlUnit(String controlUnitId) throws ResourceNotFoundExeception {
        if (controlUnitRepository.existsById(controlUnitId)) {
            controlUnitRepository.updateControlUnitStatus(controlUnitId);
            return;
        }

        throw new ResourceNotFoundExeception("Control unit id does not exist.");
    }

    /**
     * @param controlUnit
     * @throws ResourceNotFoundExeception
     * @apiNote Update control unit
     */
    @Transactional
    @Override
    public void updateControlUnit(ControlUnitRequestDTO controlUnit) throws ResourceNotFoundExeception {
        if (!controlUnitRepository.existsById(controlUnit.getId())) {
            throw new ResourceNotFoundExeception("Control unit id does not exist.");
        }

        controlUnitRepository.save(controlUnitDtoToEntity(controlUnit));
    }

    public ControlUnit controlUnitDtoToEntity(ControlUnitRequestDTO controlUnitDTO) {
        return ControlUnit.builder()
                .id(controlUnitDTO.getId())
                .type(controlUnitDTO.getType())
                .branch(new Branch(controlUnitDTO.getHospitalId()))
                .value(controlUnitDTO.getValue())
                .description(controlUnitDTO.getDescription())
                .status(controlUnitDTO.isStatus())
                .build();
    }

    Module convertModuleToEntity(ModuleDto moduleDto) {
        String id = HealthCareUtils.createUniqueId(moduleDto.getName() + new Date() + UUID.randomUUID());
        return Module.builder()
                .price(moduleDto.getPrice())
                .icon(moduleDto.getLogo())
                .name(moduleDto.getName())
                .description(moduleDto.getDescription())
                .type(moduleDto.getModuleType())
                .status(Boolean.TRUE)
                .moduleId(id)
                .build();
    }

    Features convertFeatureToEntity(FeatureDto featureDto, String moduleId) {
        String id = HealthCareUtils.createUniqueId(featureDto.getName() + new Date() + UUID.randomUUID());
        return Features.builder()
                .logo(featureDto.getLogo())
                .name(featureDto.getName())
                .description(featureDto.getDescription())
                .status(Boolean.TRUE)
                .module(moduleId != null ? new Module(moduleId) : new Module(featureDto.getModuleId()))
                .featureId(id)
                .build();
    }

    Permission convertPermissionToEntity(PermissionDto permissionDto, String featureId) {
        String id = HealthCareUtils.createUniqueId(permissionDto.getName() + new Date() + UUID.randomUUID());
        return Permission.builder()
                .name(permissionDto.getName())
                .description(permissionDto.getDescription())
                .status(Boolean.TRUE)
                .feature(featureId != null ? new Features(featureId) : new Features(permissionDto.getFeatureId()))
                .identifier(permissionDto.getIdentifier())
                .id(id)
                .build();
    }

    @Override
    public void saveFromCSV(MultipartFile file, String hospitalId) {
        if (!hospitalRepository.existsById(hospitalId)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        try {
            List<ControlUnit> controlUnits = CsvUtils.csvToControlUnit(file.getInputStream());
            controlUnitRepository.saveAll(controlUnits.stream().map(controlUnit -> {
                controlUnit.setBranch(new Branch(hospitalId));
                return controlUnit;
            }).collect(Collectors.toList()));
        } catch (IOException e) {
            throw new RuntimeException("fail to store csv data: " + e.getMessage());
        }
    }

    @Override
    public void saveFromCSVService(MultipartFile file, String hospitalId, String organisationId) {
        if (!hospitalRepository.existsById(hospitalId)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }
        try {
            List<com.nexdew.sum.healthcare.entity.Service> serviceMaster = CsvUtils.csvToServiceMaster(file.getInputStream());
            serviceRepository.saveAll(serviceMaster.stream().map(service -> {
                service.setHospital(new Branch(hospitalId));
                service.setOrganisation(new Organisation(organisationId));
                return service;
            }).collect(Collectors.toList()));
        } catch (IOException e) {
            throw new RuntimeException("fail to store csv data: " + e.getMessage());
        }
    }

    @Override
    public Page<MedicineResponse> getListOfMedicines(MedicineSearchRequest filterRequest) {
        PageRequest pagination = PageRequest.of(filterRequest.getPageNumber(), filterRequest.getPageSize());

        if (filterRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(filterRequest.getSortDirection().toUpperCase()), filterRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if(filterRequest.getHospitalId() == null) {
            throw new ResourceNotFoundExeception("Please add a valid hospital id.");
        }


        return medMasterRepository.findMedicines(filterRequest.getHospitalId(), pagination);

    }
}
