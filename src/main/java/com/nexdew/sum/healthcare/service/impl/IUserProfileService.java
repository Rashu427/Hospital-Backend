package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.entity.User;
import com.nexdew.sum.healthcare.entity.UserProfile;
import com.nexdew.sum.healthcare.model.request.UserProfileRequest;

public interface IUserProfileService {

    public UserProfile saveUserProfile(UserProfileRequest userProfileRequest, User user);
}
