package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.model.request.SignupForm;
import com.nexdew.sum.healthcare.service.UserService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/auth/")
public class AuthController {

    private final UserService userService;

    private final ModelMapper modelMapper;
    
    @PostMapping("signup")
    public ResponseEntity<ApiResponse> signup(@RequestBody @Valid SignupForm signupForm) throws IOException {
        log.info("Signing up user");
     
        userService.signUp(signupForm);

         return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, Message.SIGN_UP_SUCCESS),
                HttpStatus.OK);
    }
}

