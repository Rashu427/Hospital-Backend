package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.model.request.TpagetRequest;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.CreateTPARequest;
import com.nexdew.sum.healthcare.model.response.TPAResponse;
import com.nexdew.sum.healthcare.repository.BranchRepository;
import com.nexdew.sum.healthcare.repository.OrganisationRepository;
import com.nexdew.sum.healthcare.repository.ControlUnitRepository;
import com.nexdew.sum.healthcare.repository.TPARepository;
import com.nexdew.sum.healthcare.service.ITPAService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
@Slf4j
public class TPAService implements ITPAService {

    private final TPARepository tpaRepository;
    private final OrganisationRepository organisationRepository;
    private final BranchRepository hospitalRepository;

    private final ControlUnitRepository controlUnitRepository;

    @Override
    public String createOrUpdateTPA(CreateTPARequest createTPARequest, String tpaId, boolean createMode) {
        try {

            Branch hospitalOpt = this.hospitalRepository.findById(createTPARequest.getHospitalId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));
            ControlUnit agent = controlUnitRepository.findById(createTPARequest.getAgent()).orElseThrow(() -> new ResourceNotFoundExeception(Message.AGENT_NOT_EXIST));
            log.info("after upper validations");
            TPA prevtpa = null;
            if (!createMode) {
                log.info("Update TPA");
                prevtpa = tpaRepository.findById(tpaId).orElseThrow(() -> new ResourceNotFoundExeception(Message.TPA_NOT_EXISTS));

            }

            String uuid = null;
            if (ObjectUtils.isEmpty(createTPARequest.getId())) {
                uuid = HealthCareUtils.createUniqueId(createTPARequest.getId() + new Date() + UUID.randomUUID());
            } else {
                uuid = createTPARequest.getId();
            }

            TPA tpa = null;
            if (createMode) {
                log.info("inside create mode");

                Optional<TPA> nameDupl = tpaRepository.findByNameAndStatusTrue(createTPARequest.getName());
                if (nameDupl.isPresent()) {
                    throw new EntityAlreadyExistsException(Message.DUPLICATE_NAME_TPA);
                }
                tpa = TPA.builder()
                        .id(uuid)
                        .name(createTPARequest.getName())
                        .agent(agent)
                        .contactPerson(createTPARequest.getContactPerson())
                        .address(createTPARequest.getAddress())
                        .telephone(createTPARequest.getTelephone())
                        .state(createTPARequest.getState())
                        .city(createTPARequest.getCity())
                        .email(createTPARequest.getEmail())
                        .mobile(createTPARequest.getMobile())
                        .pincode(createTPARequest.getPincode())
                        .saleTaxNo(createTPARequest.getSaleTaxNo())
                        .payTermsNo(createTPARequest.getPayTermsNo())
                        .creditLimit(createTPARequest.getCreditLimit())
                        .holdDispatchDays(createTPARequest.getHoldDispatchDays())
                        .dealingPerson(createTPARequest.getDealingPerson())
                        .dealingPersonMobile(createTPARequest.getDealingPersonMobile())
                        .nameBank(createTPARequest.getNameBank())
                        .dealOtherCompany(createTPARequest.getDealOtherCompany())
                        .customerRemarks(createTPARequest.getCustomerRemarks())
                        .saleExecutiveRemarks(createTPARequest.getCustomerRemarks())
                        .otherRemarks(createTPARequest.getOtherRemarks())
                        .hospital(hospitalOpt)
                        .status(true)
                        .build();

            } else {
                log.info("inside update node");
                tpa = prevtpa;
//
                tpa.setName(createTPARequest.getName());
                tpa.setAgent(ControlUnit.builder().id(createTPARequest.getAgent()).build());
                tpa.setContactPerson(createTPARequest.getContactPerson());
                tpa.setAddress(createTPARequest.getAddress());
                tpa.setTelephone(createTPARequest.getTelephone());
                tpa.setState(createTPARequest.getState());
                tpa.setCity(createTPARequest.getCity());
                tpa.setEmail(createTPARequest.getEmail());
                tpa.setMobile(createTPARequest.getMobile());
                tpa.setPincode(createTPARequest.getPincode());
                tpa.setSaleTaxNo(createTPARequest.getSaleTaxNo());
                tpa.setPayTermsNo(createTPARequest.getPayTermsNo());
                tpa.setCreditLimit(createTPARequest.getCreditLimit());
                tpa.setHoldDispatchDays(createTPARequest.getHoldDispatchDays());
                tpa.setDealingPerson(createTPARequest.getDealingPerson());
                tpa.setDealingPersonMobile(createTPARequest.getDealingPersonMobile());
                tpa.setNameBank(createTPARequest.getNameBank());
                tpa.setDealOtherCompany(createTPARequest.getDealOtherCompany());
                tpa.setCustomerRemarks(createTPARequest.getCustomerRemarks());
                tpa.setSaleExecutiveRemarks(createTPARequest.getSaleExecutiveRemarks());
                tpa.setOtherRemarks(createTPARequest.getOtherRemarks());
                tpa.setHospital(Branch.builder().id(createTPARequest.getHospitalId()).build());


            }

            tpaRepository.save(tpa);
            log.info("tpa saved");
            return tpa.getName();
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    @Override
    @Transactional
    public String deleteTpaById(String tpaId) {

        Optional<TPA> optionalTPA = tpaRepository.findById(tpaId);
        if (optionalTPA.isPresent()) {
            TPA tpa = optionalTPA.get();
            tpaRepository.updateTPAStatus(tpa.getId());
            log.info("tpa status updated");
            return tpaId;
        }
        log.info("TPA not found with id" + tpaId);
        throw new ResourceNotFoundExeception("TPA not found");
    }


    @Override
    public TPAResponse getTpaById(String tpaId) {
        Optional<TPA> optionalTPA = tpaRepository.findById(tpaId);
        if (optionalTPA.isPresent()) {
            TPA tpa = optionalTPA.get();
            return TPAResponse.builder()
                    .id(tpa.getId())
                    .name(tpa.getName())
                    .agent(tpa.getAgent())
                    .email(tpa.getEmail())
                    .mobile(tpa.getMobile())
                    .address(tpa.getAddress())
                    .payTermsNo(tpa.getPayTermsNo())
                    .creditLimit(tpa.getCreditLimit())
                    .dealingPerson(tpa.getDealingPerson())
                    .nameBank(tpa.getNameBank())
                    .customerRemarks(tpa.getCustomerRemarks())
                    .otherRemarks(tpa.getOtherRemarks())
                    .holdDispatchDays(tpa.getHoldDispatchDays())
                    .dealOtherCompany(tpa.getDealOtherCompany())
                    .saleExecutiveRemarks(tpa.getSaleExecutiveRemarks())
                    .contactPerson(tpa.getContactPerson())
                    .telephone(tpa.getTelephone())
                    .state(tpa.getState())
                    .city(tpa.getCity())
                    .mobile(tpa.getMobile())
                    .pincode(tpa.getPincode())
                    .saleTaxNo(tpa.getSaleTaxNo())
                    .build();
        }
        throw new ResourceNotFoundExeception("Tpa not found");
    }

    @Override
    public Page<TPAResponse> getAllTpas(TpagetRequest filterRequest) {
        log.info("inside service method");
        PageRequest pagination = PageRequest.of(filterRequest.getPageNumber(), filterRequest.getPageSize());

        if (filterRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(filterRequest.getSortDirection().toUpperCase()), filterRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if (filterRequest.getHospitalId() == null)   {
            throw new ResourceNotFoundExeception("Please add a valid hospital id.");
        }
        return tpaRepository.findTpa(filterRequest.getHospitalId(), filterRequest.getName(), pagination);


    }


}
