package com.nexdew.sum.healthcare.service;


import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.User;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.ExpenseDTO;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.DiscountAuthorityDto;
import com.nexdew.sum.healthcare.model.response.HospitalResonse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IHospitalService {
	
	 String createHospital(CreateHospitalRequest createHospitalRequest);

     Page<Branch> getAllHospitalByOrganisationId(BaseRequest baseRequest);

    List<User> getAllUsersForHospitalByNameAndMobileNumber(AvailablePatientDTO requestParam);

    void deleteHospital(String hospitalId) throws ResourceNotFoundExeception;

    List<DiscountAuthorityDto> getAllDiscountAuthority(String hospitalId);

    String createDiscountAuthority(DiscountAuthorityRequest discountAuthorityRequest);

    void updateDiscountAuthority(DiscountAuthorityUpdateRequest discountAuthorityRequest);

    void deleteDiscountAuthority(String discountAuthorityId) throws ResourceNotFoundExeception;

    void createExpense(SaveExpenseRequest saveExpenseRequest);

    Page<ExpenseDTO> getExpense(ExpenseRequestDTO expenseRequestDTO);

    void deleteExpense(String expenseId);

    ExpenseDTO getExpenseById(String expenseId);

    List<StaffDTO> getAllUsersByHospital(BaseRequest baseRequest);
    String updateHospital(CreateHospitalRequest createHospitalRequest);

    HospitalResonse getHospitalById(String hospitalId);
}
