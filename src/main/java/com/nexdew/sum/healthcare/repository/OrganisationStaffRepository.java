package com.nexdew.sum.healthcare.repository;


import com.nexdew.sum.healthcare.entity.OrganisationStaff;
import com.nexdew.sum.healthcare.entity.User;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganisationStaffRepository extends JpaRepository<OrganisationStaff, String> {

    List<OrganisationStaff> findAllByPersonalDetailsUserOrganisationId(String id);

    List<OrganisationStaff> findAllByOrganisationIdAndHospitalIdNull(String id);

    List<OrganisationStaff> findAllByOrganisationIdAndHospitalId(String id, String branchId);

    OrganisationStaff findByPersonalDetailsId(String userProfileId);

    OrganisationStaff findByPersonalDetailsUser(User user);

    void deleteByPersonalDetailsUserId(String id);

    boolean existsByIdAndStatus(String id, Boolean status);

}
