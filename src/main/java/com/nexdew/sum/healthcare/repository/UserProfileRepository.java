package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.entity.UserProfile;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, String> {

    List<UserProfile> findByUserIdAndUserType(String userId, UserType type);

    boolean existsByIdAndStatus(String id, boolean status);

    Optional<UserProfile> findById(String userId);

    Optional<UserProfile> findByIdAndStatus(String profileId, boolean status);

    @Query("Select up from User u inner join UserProfile up on u=up.user where u.organisation.id = :organisationId and up.userType in (:userTypes) and up.status = true")
    List<UserProfile> getAllOrganisationUser(@Param("organisationId") String organisationId, @Param("userTypes") List<UserType> userTypes);

    void deleteAllByUserId(String userId);

    boolean existsByUserTypeAndUserMobileNumber(UserType userType,String mobileNumber);
    boolean existsByUserTypeAndUserMobileNumberAndFirstName(UserType userType,String mobileNumber,String firstName);

    UserProfile findByUserTypeAndUserMobileNumber(String name, String mobileNumber);
    UserProfile findByUserTypeAndUserMobileNumberAndFirstName(UserType userType, String mobileNumber,String firstName);

    @Query(value = "select new com.nexdew.sum.healthcare.model.dto.StaffDTO(u) from UserProfile u " +
            "where exists (select 1 from Doctor d where d.personalDetail.id = u.id and d.hospital.id=:hospitalId) " +
            "or exists (select 1 from OrganisationStaff s where s.personalDetails.id = u.id and s.hospital.id=:hospitalId) " +
            "and u.userType IN('STAFF', 'DOCTOR') and u.status=true"
    )
    List<StaffDTO> getStaffForDropDown(@Param("hospitalId") String hospitalId);
}
