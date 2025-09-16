package com.nexdew.sum.healthcare.service.impl;
import com.nexdew.sum.healthcare.constants.IpdServiceType;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.IpdDocVisitGetRequest;
import com.nexdew.sum.healthcare.model.request.IpdDoctorVisitRequest;
import com.nexdew.sum.healthcare.model.response.IpdDoctorVisitResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IIpdDoctorVisitService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class IpdDoctorVisitService  implements IIpdDoctorVisitService {
    private final BranchRepository hospitalRepository;
    private final IpdDetailRepository ipdDetailRepository;
    private  final IpdBedRepository ipdBedRepository;
    private  final DoctorRepository doctorRepository;
    private final  IpdServiceRepository ipdServiceRepository;

    private final IpdDoctorVisitRepository ipdDoctorVisitRepository;
    private  final PatientRepository patientRepository;
    private final UserProfileRepository userProfileRepository;

    @Override
    @Transactional
    public String saveIpdDoctorVisit(IpdDoctorVisitRequest ipdDoctorVisitRequest,boolean createMode,String uuidNo) {

        try {
            String uuid = null;
            log.info("inside method");
            Branch hospitalOpt = this.hospitalRepository.findById(ipdDoctorVisitRequest.getHospitalId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));
            log.info("validated branch");
            Doctor docDet = doctorRepository.findByIdAndStatusTrue(ipdDoctorVisitRequest.getVisitingDoctor()).orElseThrow(() -> new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST));
            IpdDetail ipdDet = ipdDetailRepository.findById(ipdDoctorVisitRequest.getIpdId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.INVALID_IPD_DETAILS));
            log.info("validated ipd");
//            IpdBed ipdBedOptional = ipdBedRepository.findWardIdByIpdDetailIdAndExitDateNull(ipdDet.getId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST));
//            log.info("after ipdbed repo");
            IpdDoctorVisit prevDoctorVisit = null;
            IpdServiceRecord preIpdServiceRecord=null;
            if (!createMode) {
                log.info("update ipdDoctorVisit Detail");
                prevDoctorVisit = ipdDoctorVisitRepository.findById(uuidNo).orElseThrow(() -> new ResourceNotFoundExeception(Message.INVALID_DOCTOR_VISIT_ID));
                preIpdServiceRecord=ipdServiceRepository.findByIpdDetailIdAndIpdServiceType(ipdDoctorVisitRequest.getIpdId(),IpdServiceType.VISITDETAIL).orElseThrow(() -> new ResourceNotFoundExeception(Message.INVALID_DOCTOR_VISIT_ID));
            }

            if (ObjectUtils.isEmpty(ipdDoctorVisitRequest.getId())) {
                uuid = HealthCareUtils.createUniqueId(ipdDoctorVisitRequest.getId() + new Date() + UUID.randomUUID());
            } else {
                uuid = ipdDoctorVisitRequest.getId();
            }
            double charges = ipdDoctorVisitRequest.getChargesPerVisit();
            double visit = ipdDoctorVisitRequest.getNoOfVisit();
            double chargeApplicable = charges * visit;
            IpdDoctorVisit ipdDoctorVisit = null;
            IpdServiceRecord  ipdServiceRecord=null;
            if (createMode) {
                ipdDoctorVisit = IpdDoctorVisit.builder()
                        .id(uuid)
                        .isVisitedDoctor(true)
                        .ipdDetail(ipdDet)
                        .noOfVisit(ipdDoctorVisitRequest.getNoOfVisit())
                        .chargesApplicable(chargeApplicable)
                        .description(ipdDoctorVisitRequest.getDescription())
                        .visitDate(new Date())
                        .hospital(hospitalOpt)
                        .chargesPerVisit(charges)
                        .visitingDoctor(docDet)
                        .patient(ipdDet.getPatient())
                        .status(true)
                        .build();
            } else {
                ipdDoctorVisit = prevDoctorVisit;
                ipdDoctorVisit.setIsVisitedDoctor(true);
                ipdDoctorVisit.setIpdDetail(ipdDet);
                ipdDoctorVisit.setNoOfVisit(ipdDoctorVisitRequest.getNoOfVisit());
                ipdDoctorVisit.setChargesPerVisit(ipdDoctorVisitRequest.getChargesPerVisit());
                ipdDoctorVisit.setChargesApplicable(chargeApplicable);
                ipdDoctorVisit.setVisitDate(new Date());
                ipdDoctorVisit.setPatient(ipdDet.getPatient());
                ipdDoctorVisit.setVisitingDoctor(docDet);


            }
            ipdDoctorVisitRepository.save(ipdDoctorVisit);
            saveDocVisit(ipdDoctorVisitRequest,ipdDet,createMode);
            return uuid;
        }
        catch (Exception ex)
        {
           return ex.getMessage();
        }


    }

   @Transactional
    public void saveDocVisit(IpdDoctorVisitRequest ipdDoctorVisitRequest,IpdDetail ipdDetail,boolean createMode) {
        IpdServiceRecord ipdServiceRecord=null;
        IpdServiceRecord preIpdServiceRecord=null;
        if(createMode) {
            ipdServiceRecord = IpdServiceRecord.builder().
                    id(UUID.randomUUID().toString())
                    .entityId(ipdDoctorVisitRequest.getVisitingDoctor())
                    .startDate(new Date())
                    .endDate(new Date())
                    .frequency(ipdDoctorVisitRequest.getNoOfVisit())
                    .defaultService(false)
                    .status(true)
                    .charges(ipdDoctorVisitRequest.getChargesPerVisit())
                    .ipdDetail(IpdDetail.builder().id(ipdDetail.getId()).build())
                    .ipdServiceType(IpdServiceType.VISITDETAIL)
                    .build();
        }
        else
        {
            preIpdServiceRecord=ipdServiceRepository.findByIpdDetailIdAndIpdServiceType(ipdDoctorVisitRequest.getIpdId(),IpdServiceType.VISITDETAIL).orElseThrow(() -> new ResourceNotFoundExeception(Message.INVALID_DOCTOR_VISIT_ID));
            ipdServiceRecord=preIpdServiceRecord;
            ipdServiceRecord=preIpdServiceRecord;
            ipdServiceRecord.setEntityId(ipdDoctorVisitRequest.getVisitingDoctor());
            ipdServiceRecord.setFrequency(ipdDoctorVisitRequest.getNoOfVisit());
            ipdServiceRecord.setStartDate(new Date());
            ipdServiceRecord.setEndDate(new Date());
            ipdServiceRecord.setCharges(ipdDoctorVisitRequest.getNoOfVisit());
        }
        ipdServiceRepository.save(ipdServiceRecord);

    }

    @Override
    @Transactional
    public String deleteDocVisitById(String docVisitId) {
        Optional<IpdDoctorVisit> optionalIpdDoctorVisit=ipdDoctorVisitRepository.findById(docVisitId);
        if(optionalIpdDoctorVisit.isPresent())
        {
            IpdDoctorVisit ipdDoctorVisit=optionalIpdDoctorVisit.get();
            ipdDoctorVisitRepository.updateDoctorVisitStatus(ipdDoctorVisit.getId());
            log.info("Doc Visit Status Updated");
        }
        return  docVisitId;

    }

    @Override
    public IpdDoctorVisitResponse getDoctorVisitById(String id) {
        Optional<IpdDoctorVisit> optionalIpdDoctorVisit=ipdDoctorVisitRepository.findById(id);
        if(optionalIpdDoctorVisit.isPresent())
        {
            IpdDoctorVisit ipdDoctorVisit=optionalIpdDoctorVisit.get();
            return  IpdDoctorVisitResponse.builder()
                    .chargesApplicable(ipdDoctorVisit.getChargesApplicable())
                    .noOfVisit(ipdDoctorVisit.getNoOfVisit())
                    .visitingDoctor(ipdDoctorVisit.getVisitingDoctor().getPersonalDetail().getFirstName())
                    .patientName(ipdDoctorVisit.getIpdDetail().getPatient().getPersonalDetails().getFirstName())
                    .chargesPerVisit(ipdDoctorVisit.getChargesPerVisit())
                    .visitDate(ipdDoctorVisit.getVisitDate())
                    .build();
        }

        return  null;
    }


    @Override
    public List<IpdDoctorVisitResponse> getDoctorVisitListByIpdId(String ipdId) {

        return ipdDoctorVisitRepository.findByIpdDetailId(ipdId);
    }

    @Override
    public Page<IpdDoctorVisitResponse> getAllByIpd(IpdDocVisitGetRequest baseRequest) {

        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if (baseRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(baseRequest.getSortDirection().toUpperCase()), baseRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        if (baseRequest.getHospitalId() == null) {
            throw new ResourceNotFoundExeception("Please add a valid hospital id.");
        }
        return ipdDoctorVisitRepository.findAll(baseRequest.getIpdId(),baseRequest.getHospitalId(), pagination);
    }
}
