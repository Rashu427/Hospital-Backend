package com.nexdew.sum.healthcare.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardCardResponse {

    private String title;

    private String countLabel;

    private Long count;

    private String amountLabel;

    private Double amount;

    private String type;
}
