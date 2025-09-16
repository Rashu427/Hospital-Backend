package com.nexdew.sum.healthcare.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class OpdCreateResponse {
    private String orderId;
    private String opdId;
}
