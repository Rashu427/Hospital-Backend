package com.nexdew.sum.healthcare.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SigninDto implements Serializable {

    private static final long SERIAL_VERSION_ID = 1L;

    private String username;
    private String password;

}
