package com.nexdew.sum.healthcare.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String mobileNumber;
        if(principal instanceof User) {
            mobileNumber = ((User) principal).getUsername();
        } else {
            mobileNumber = principal.toString();
        }
        return Optional.ofNullable(mobileNumber);
    }
}
