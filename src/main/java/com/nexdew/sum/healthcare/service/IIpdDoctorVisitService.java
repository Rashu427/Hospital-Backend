package com.nexdew.sum.healthcare.service;
import com.nexdew.sum.healthcare.model.request.IpdDocVisitGetRequest;
import com.nexdew.sum.healthcare.model.request.IpdDoctorVisitRequest;
import com.nexdew.sum.healthcare.model.response.IpdDoctorVisitResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public interface IIpdDoctorVisitService {

    String saveIpdDoctorVisit(IpdDoctorVisitRequest ipdDoctorVisitRequest,boolean createMode,String uuid);
    String deleteDocVisitById(String docVisitId);
    IpdDoctorVisitResponse getDoctorVisitById(String id);

   List<IpdDoctorVisitResponse> getDoctorVisitListByIpdId(String ipdId);
    Page<IpdDoctorVisitResponse> getAllByIpd(IpdDocVisitGetRequest baseRequest);


}
