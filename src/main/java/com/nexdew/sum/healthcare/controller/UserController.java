package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.config.SessionUtil;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.OrganisationStaffDto;
import com.nexdew.sum.healthcare.model.dto.SigninDto;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.UserDetailResponse;
import com.nexdew.sum.healthcare.service.UserService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.security.Principal;
import java.util.List;

@Slf4j
@RequestMapping("/user/")
@RestController
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping(value = "password/change")
    public ResponseEntity<ApiResponse> changePassword(@RequestBody @Valid ChangePasswordRequest changePasswordRequest, Principal principal) throws Exception {
        log.info("change password");
        String changePassword = userService.changePassword(changePasswordRequest, principal);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "change password", changePassword),
                HttpStatus.CREATED);
    }

    @PostMapping(value = "create")
    public ResponseEntity<ApiResponse> createUser(@RequestBody @Valid NomalUserRequest nomalUserRequest) {
        log.info("Create user");
        String userId = userService.createUser(nomalUserRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "User create successfully", userId),
                HttpStatus.CREATED);
    }

    @PostMapping(value = "staff/create")
    public ResponseEntity<ApiResponse> createStaffUser(@RequestBody @Valid NormalStaffUserRequest normalUserRequest) {
        log.info("Create user");
        String userId = userService.createStaffUser(normalUserRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Staff User create successfully", userId),
                HttpStatus.CREATED);
    }

    @PostMapping(value = "staff")
    public ResponseEntity<ApiResponse> getStaffUser(@RequestBody BaseRequest baseRequest) {
        log.info("get users");
        List<OrganisationStaffDto> organisationStaffs = userService.getAllStaffUser(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "User fetched successfully", organisationStaffs),
                HttpStatus.OK);
    }

    @PostMapping(value = "staff/dropdown")
    public ResponseEntity<ApiResponse> getStaffUserDropDown(@RequestBody BaseRequest baseRequest) {
        log.info("get users Dropdown");
        List<StaffDTO> organisationStaffs = userService.getStaffForDropDown(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "User Dropdown fetched successfully", organisationStaffs),
                HttpStatus.OK);
    }

    @PutMapping(value = "staff/update")
    public ResponseEntity<ApiResponse> updateStaffUser(@RequestBody NormalStaffUserRequest baseRequest) {
        log.info("Update User");
        String  message = userService.updateStaffUser(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, message ),
                HttpStatus.OK);
    }

    @DeleteMapping(value = "staff/delete/{id}")
    public ResponseEntity<ApiResponse> deleteStaffUser(@PathVariable("id") String id) {
        log.info("delete staff user");
        String  message = userService.deleteStaffUser(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, message ),
                HttpStatus.OK);
    }

    @GetMapping(value = "/getUserDetails")
    public ResponseEntity<ApiResponse> getUserDetails(HttpSession session) throws Exception {
        log.info("get user called for id: " + SessionUtil.getCurrentUserId(session));
        UserDetailResponse loginUser = userService.getLoginUser(SessionUtil.getCurrentUserId(session));
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "User fetched successfully", loginUser),
                HttpStatus.CREATED);
    }

    @PostMapping(value = "signIn")
    public ResponseEntity<ApiResponse> signIn(@RequestBody @Valid SigninDto signinDto,  HttpServletRequest httpServletRequest) {
        ApiResponse response = userService.signin(signinDto, httpServletRequest);
        if(response.getData() == null){
            throw  new ResourceNotFoundExeception(Message.UNAUTHORIZED_ACCESS);
        }
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping(value="signOut")
    public ResponseEntity<Void> logout(HttpServletRequest httpServletRequest){
        try{
            httpServletRequest.getSession().invalidate();
            log.error("Session is invalidated");
        }catch (IllegalStateException ex){
            log.error("Session is already invalidated", ex);
        }
       return ResponseEntity.ok().build();
    }

    @PutMapping(value = "update")
    public ResponseEntity<ApiResponse> updateUserDetails(@RequestBody @Valid UserDetailRequestDTO userRequest) throws  Exception {
        log.info("user update is called for " + userRequest.getId());
        userService.updateUser(userRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "User updated successfully.", null),
                HttpStatus.CREATED);
    }

    @GetMapping(value = "password/otp/sendOtp/{mobileNumber}")
    public ResponseEntity<ApiResponse> forgetPassword(@PathVariable String mobileNumber) throws Exception {
        log.info("forget password " + mobileNumber);
        userService.forgetPassword(mobileNumber);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Successfully send the OTP to the register mobile number.", null),
                HttpStatus.OK);
    }

    @PostMapping(value = "password/otp/verify")
    public ResponseEntity<ApiResponse> verifyOtp(@RequestBody @Valid VerifyOtpRequest verifyOtpRequest) throws Exception {
        log.info("verify otp");
        userService.verifyOTP(verifyOtpRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Successfully send the OTP to the register mobile number.", null),
                HttpStatus.OK);
    }

    @PostMapping(value = "password/forget")
    public ResponseEntity<ApiResponse> forgetPassword(@RequestBody @Valid ChangePasswordViaMobileNumberRequest changePasswordViaMobileNumberRequest)  {
        log.info("forget password change");
        userService.changePasswordWithoutToken(changePasswordViaMobileNumberRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Successfully changed the password.", null),
                HttpStatus.OK);
    }

    @PostMapping(value = "referred/create")
    public ResponseEntity<ApiResponse> createReferredUser(@RequestBody @Valid CreateReferredRequest createReferredRequest) {
        log.info("referred user created");
        userService.createReferredUser(createReferredRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "user created.", null),
                HttpStatus.OK);
    }

    @PutMapping(value = "referred/update")
    public ResponseEntity<ApiResponse> updateReferredUser(@RequestBody @Valid CreateReferredRequest createReferredRequest) {
        log.info("referred user update");
        userService.createReferredUser(createReferredRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "user updated.", null),
                HttpStatus.OK);
    }

    @PostMapping(value = "referred/get")
    public ResponseEntity<ApiResponse> getReferredUsers(@RequestBody @Valid GetReferredUserRequest getReferredUserRequest) {
        log.info("get referred user");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "user fetched successfully.", userService.getReferredUsers(getReferredUserRequest)),
                HttpStatus.OK);
    }

    @GetMapping(value = "referred/{hospitalId}/{userId}")
    public ResponseEntity<ApiResponse> getReferredUser(@PathVariable("hospitalId") String hospitalId, @PathVariable("userId") String userId) {
        log.info("get referred user");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "user fetched successfully.", userService.getReferredUser(hospitalId, userId)),
                HttpStatus.OK);
    }

    @DeleteMapping(value = "referred/{id}")
    public ResponseEntity<ApiResponse> deleteReferredUser(@PathVariable("id") String userId) {
        log.info("delete referred user");
        userService.deleteReferredUser(userId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Referred User Deleted Successfully.", null),
                HttpStatus.OK);
    }

    @GetMapping(value = "referred/dropdown/{hospitalId}")
    public ResponseEntity<ApiResponse> getReferredUserAsDropDown(@PathVariable("hospitalId") String hospitalId) {
        log.info("delete referred user");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Referred User Fetched Successfully.", userService.getReferredUserAsDropDown(hospitalId)),
                HttpStatus.OK);
    }


}
