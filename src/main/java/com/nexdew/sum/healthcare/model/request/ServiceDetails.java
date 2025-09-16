package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServiceDetails {


    private List<String> services;
    private List<String> additionalDoctors;


}
