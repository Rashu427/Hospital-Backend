package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.UserType;
import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.User;
import com.nexdew.sum.healthcare.entity.UserProfile;
import com.nexdew.sum.healthcare.model.request.UserProfileRequest;
import com.nexdew.sum.healthcare.repository.UserProfileRepository;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;

import java.util.Date;
import java.util.UUID;

@RequiredArgsConstructor
public class UserProfileService implements IUserProfileService {
    private  final UserProfileRepository userProfileRepository;

    @Override
    public UserProfile saveUserProfile(UserProfileRequest userProfileRequest, User user) {
        String id = HealthCareUtils
                .createUniqueId( user.getMobileNumber() + new Date() + UUID.randomUUID());
        ControlUnit opdCategory = new ControlUnit();
        opdCategory.setId(userProfileRequest.getCategoryId());
        UserProfile personalDetails = UserProfile.builder()
                .id(id)
                .aadharNumber(userProfileRequest.getAadharNumber())
                .userType(UserType.PATIENT)
                .category(opdCategory)
                .email(userProfileRequest.getEmail())
                .dob(userProfileRequest.getDob())
                .gender(userProfileRequest.getGender())
                .salutation(userProfileRequest.getSalutation())
                .status(true)
                .user(user)
                .fatherOrSpouseName(userProfileRequest.getFatherOrSpouseName())
                .firstName(userProfileRequest.getFirstName())
                .lastName(userProfileRequest.getLastName())
                .avatar(userProfileRequest.getAvatar())
                .maritalStatus(userProfileRequest.getMaritalStatus())
                .build();
         return userProfileRepository.save(personalDetails);


    }
}
