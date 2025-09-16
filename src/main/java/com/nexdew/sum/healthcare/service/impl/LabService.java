package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.LabItemFormat;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;

import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.LabResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.ILabService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LabService implements ILabService {

    private final LabTestRepository labTestRepository;
    private final BranchRepository branchRepository;
    private final ControlUnitRepository controlUnitRepository;
    private final LabItemRepository labItemRepository;
    private final LabItemRangeRepository labItemRangeRepository;
    private final LabTestItemRepository labTestItemRepository;

    @Override
    @Transactional
    public String createLab(LabRequest labRequest) throws ResourceNotFoundExeception, EntityAlreadyExistsException {
        boolean isEdit = !ObjectUtils.isEmpty(labRequest.getId());

        if(isEdit && !labTestRepository.existsByIdAndStatus(labRequest.getId(), Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.INVALID_LAB_TEST);
        }

        if(!isEdit && labTestRepository.existsByCodeIgnoreCaseAndHospitalIdAndStatusTrue(labRequest.getCode(),labRequest.getHospitalId())){
            throw new EntityAlreadyExistsException("Lab already exists for that code");
        }

        if(labRequest.getLabTestItems().size() == 0) {
            throw new ResourceNotFoundExeception("Please Add at-least one lab item to create lab test.");
        }

        Branch branch=branchRepository.findById(labRequest.getHospitalId()).orElse(null);
        if(branch==null){
            throw new ResourceNotFoundExeception("Hospital does not exists");
        }

        ControlUnit controlUnit = controlUnitRepository.findById(labRequest.getMainGroupId()).orElse(null);
        if(controlUnit==null){
            throw new ResourceNotFoundExeception("Main group does not exists");
        }
        String uuid=UUID.randomUUID().toString();

        LabTest labTest = LabTest.builder()
                .id(isEdit ? labRequest.getId() : uuid)
                .testName(labRequest.getTestName())
                .status(true)
                .code(labRequest.getCode())
                .orderSequence(labRequest.getOrder())
                .testMethod(labRequest.getTestMethod())
                .cghsAmount(labRequest.getCghsAmount())
                .mrpAmount(labRequest.getMrpAmount())
                .splAmount(labRequest.getSplAmount())
                .hospital(branch)
                .mainGroup(controlUnit)
                .build();

        LabTest finalLabTest = labTestRepository.save(labTest);

        // delete removed record from the list
        if(isEdit) {
            List<String> existingLabItemIds = labTestItemRepository.findAllByLabTestIdAndStatus(labTest.getId(), Boolean.TRUE)
                            .stream()
                            .map(LabTestItem::getId)
                            .collect(Collectors.toList());
            labTestItemRepository.deleteAllByIds(existingLabItemIds);
        }

        List<LabTestItem> labTestItems = labRequest.getLabTestItems()
                .stream().map(labTestItemRequest -> LabTestItem.builder()
                        .id(
                                ObjectUtils.isEmpty(labTestItemRequest.getId()) ?
                                        HealthCareUtils.createUniqueId(finalLabTest.getId() + new Date() + UUID.randomUUID()) :
                                        labTestItemRequest.getId()
                        )
                        .labTest(finalLabTest)
                        .labItem(LabItem.builder().id(labTestItemRequest.getLabTestItemId()).build())
                        .order(labTestItemRequest.getDisplayOrder())
                        .status(ObjectUtils.isEmpty(labTestItemRequest.getId()) ? true : labTestItemRequest.isStatus())
                        .build()
                ).collect(Collectors.toList());

        labTestItemRepository.saveAll(labTestItems);


        return finalLabTest.getId();
    }

    @Override
    public Page<LabResponse> getAllLabs(LabGetRequest labGetRequest) {
        if(labGetRequest.getHospitalId() == null) {
            throw  new ResourceNotFoundExeception("Please add a hospital Id");
        }
        if(!branchRepository.existsById(labGetRequest.getHospitalId())){
            throw new ResourceNotFoundExeception("Hospital Id required");
        }
        PageRequest pagination = PageRequest.of(labGetRequest.getPageNumber(), labGetRequest.getPageSize());

        if(labGetRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(labGetRequest.getSortDirection().toUpperCase()), labGetRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if(!ObjectUtils.isEmpty(labGetRequest.getSearchString())) {
            labGetRequest.setSearchString(labGetRequest.getSearchString().toLowerCase());
        } else {
            labGetRequest.setSearchString("");
        }

        if(!ObjectUtils.isEmpty(labGetRequest.getLabCode())) {
            labGetRequest.setLabCode(labGetRequest.getLabCode().toLowerCase());
        } else {
            labGetRequest.setLabCode(null);
        }

        return labTestRepository.findByHospitalIdAndStatus(labGetRequest.getHospitalId(), labGetRequest.getSearchString(), labGetRequest.getLabCode(), pagination);
    }

    @Override
    public LabRequest getLabById(String labId) {
        if(!labTestRepository.existsByIdAndStatus(labId, Boolean.TRUE)) {
            throw new ResourceNotFoundExeception(Message.INVALID_LAB_TEST);
        }
        LabRequest labResponse = labTestRepository.findLabById(labId);

        List<LabTestItemRequest> labTestItems = labTestItemRepository.findAllByLabTestIdAndStatus(labId, Boolean.TRUE)
                .stream()
                .map(labTestItem -> LabTestItemRequest.builder()
                        .labTestItemId(labTestItem.getLabItem().getId())
                        .labTestId(labTestItem.getLabTest().getId())
                        .id(labTestItem.getId())
                        .status(Boolean.TRUE)
                        .displayOrder(labTestItem.getOrder())
                        .build())
                .collect(Collectors.toList());

        labResponse.setLabTestItems(labTestItems);
        return labResponse;
    }

    @Override
    @Transactional
    public void deleteLab(String labId) {
        if(!labTestRepository.existsById(labId)){
            throw new ResourceNotFoundExeception("Lab does not exists");
        }
        labTestRepository.deleteLab(labId);
    }

    @Override
    @Transactional
    public String createLabItem(LabItemRequestResponse labItemRequestResponse) throws ResourceNotFoundExeception {
        if(!branchRepository.existsByIdAndStatus(labItemRequestResponse.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }

        if(
            (!ObjectUtils.isEmpty(labItemRequestResponse.getGroup()) && !controlUnitRepository.existsByIdAndStatus(labItemRequestResponse.getGroup(), true)) ||
            (!ObjectUtils.isEmpty(labItemRequestResponse.getUnit()) && !controlUnitRepository.existsByIdAndStatus(labItemRequestResponse.getUnit(), true)) ||
            (!ObjectUtils.isEmpty(labItemRequestResponse.getDefaultValue()) && !controlUnitRepository.existsByIdAndStatus(labItemRequestResponse.getDefaultValue(), true)) ||
            (!ObjectUtils.isEmpty(labItemRequestResponse.getMethod()) && !controlUnitRepository.existsByIdAndStatus(labItemRequestResponse.getMethod(), true))
        ) {
            throw new ResourceNotFoundExeception(Message.INVALID_ID);
        }

        if(
            (labItemRequestResponse.getLabItemFormat() == LabItemFormat.FORMULA ||
            labItemRequestResponse.getLabItemFormat() == LabItemFormat.NUMERIC) &&
            labItemRequestResponse.getLabItemRanges().size() == 0
        ) {
                throw new ResourceNotFoundExeception("Please add at-least one range parameter.");
        }

        String id;
        if(ObjectUtils.isEmpty(labItemRequestResponse.getId())) {
            id = HealthCareUtils.createUniqueId(labItemRequestResponse.getLabItemCode() + new Date() + UUID.randomUUID());
        } else {
            if(labItemRepository.existsById(labItemRequestResponse.getId())) {
                id = labItemRequestResponse.getId();
            } else {
                throw new ResourceNotFoundExeception("Lab Item does not exist with this id.");
            }
        }

        LabItem labItem = LabItem.builder()
                .id(id)
                .name(labItemRequestResponse.getLabItemName())
                .code(labItemRequestResponse.getLabItemCode())
                .group(ControlUnit.builder().id(labItemRequestResponse.getGroup()).build())
                .unit(ControlUnit.builder().id(labItemRequestResponse.getUnit()).build())
                .format(labItemRequestResponse.getLabItemFormat())
                .guidelines(labItemRequestResponse.getGuidelines())
                .hospital(Branch.builder().id(labItemRequestResponse.getHospitalId()).build())
                .defaultValue(ControlUnit.builder().id(labItemRequestResponse.getDefaultValue()).build())
                .method(ControlUnit.builder().id(labItemRequestResponse.getMethod()).build())
                .status(true)
                .build();

        labItemRepository.save(labItem);

        List<LabItemRange> labItemRanges = new ArrayList<>();

        if(
            labItemRequestResponse.getLabItemFormat() == LabItemFormat.FORMULA ||
            labItemRequestResponse.getLabItemFormat() == LabItemFormat.NUMERIC
        ) {
            labItemRequestResponse.getLabItemRanges().forEach(labItemRangeRequest -> {
                labItemRanges.add(LabItemRange.builder()
                                .id(
                                    ObjectUtils.isEmpty(labItemRangeRequest.getLabItemRangeId()) ?
                                    HealthCareUtils.createUniqueId(labItem.getId() + new Date() + UUID.randomUUID()) :
                                    labItemRangeRequest.getLabItemRangeId()
                                )
                                .ageTo(labItemRangeRequest.getAgeTo())
                                .ageFrom(labItemRangeRequest.getAgeFrom())
                                .labItem(labItem)
                                .rangeFrom(labItemRangeRequest.getRangeFrom())
                                .rangeTo(labItemRangeRequest.getRangeTo())
                                .patientType(labItemRangeRequest.getLabItemRangePatientType())
                                .status(ObjectUtils.isEmpty(labItemRangeRequest.getLabItemRangeId()) ? true : labItemRangeRequest.isStatus())
                        .build());
            });

            labItemRangeRepository.saveAll(labItemRanges);
        }

        return labItem.getId();
    }

    @Override
    public LabItemRequestResponse getLabItemById(String labItemId) throws ResourceNotFoundExeception {
        if(!labItemRepository.existsByIdAndStatus(labItemId, true)) {
            throw new ResourceNotFoundExeception("LabItem with id " + labItemId + " does not exist");
        }

        LabItem labItem = labItemRepository.findById(labItemId).get();
        LabItemRequestResponse labItemRequestResponse = LabItemRequestResponse.builder()
                .id(labItem.getId())
                .labItemCode(labItem.getCode())
                .labItemName(labItem.getName())
                .labItemFormat(labItem.getFormat())
                .hospitalId(labItem.getHospital().getId())
                .defaultValue(labItem.getDefaultValue().getId())
                .group(labItem.getGroup().getId())
                .unit(labItem.getUnit().getId())
                .guidelines(labItem.getGuidelines())
                .method(labItem.getMethod().getId())
                .build();

        List<LabItemRangeRequestResponse> labItemRangeRequestResponses;
        labItemRangeRequestResponses = labItemRangeRepository.findByLabItemIdAndStatus(labItem.getId(), true)
                .stream().map(labItemRange -> LabItemRangeRequestResponse.builder()
                    .labItemRangeId(labItemRange.getId())
                    .labItemRangePatientType(labItemRange.getPatientType())
                    .status(labItemRange.isStatus())
                    .ageTo(labItemRange.getAgeTo())
                    .ageFrom(labItemRange.getAgeFrom())
                    .rangeTo(labItemRange.getRangeTo())
                    .rangeFrom(labItemRange.getRangeFrom())
                    .build()
        ).collect(Collectors.toList());
        labItemRequestResponse.setLabItemRanges(labItemRangeRequestResponses);

        return labItemRequestResponse;
    }

    @Override
    public List<LabItemRequestResponse> getAllLabItemsDropDown(GetLabItemRequest getLabItemRequest) {
        return labItemRepository.getAllLabItem(getLabItemRequest.getHospitalId(), true)
                .stream().map(labItem -> LabItemRequestResponse.builder()
                        .id(labItem.getId())
                        .labItemName(labItem.getName())
                        .labItemCode(labItem.getCode())
                        .build()
                ).collect(Collectors.toList());
    }

    @Override
    public Page<LabItemRequestResponse> getAllLabItems(GetLabItemRequest getLabItemRequest) {
        PageRequest pagination = PageRequest.of(getLabItemRequest.getPageNumber(), getLabItemRequest.getPageSize());
        if(getLabItemRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(getLabItemRequest.getSortDirection().toUpperCase()), getLabItemRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        return labItemRepository.getLabItems(getLabItemRequest.getHospitalId(), true, pagination);

    }

    @Override
    @Transactional
    public void deleteLabItem(String labItemId) {
        labItemRepository.deleteLabItem(labItemId);
        labItemRangeRepository.deleteAllByLabItemId(labItemId);
    }


}
