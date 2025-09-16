package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Expense;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseDTO {

    private String id;
    private ControlUnit type;
    private StaffDTO approvedBy;
    private StaffDTO receivedByStaff;
    private String receivedBy;
    private boolean isReceivedByFromStaff;

    private double amount;
    private Date createdDate;

    public ExpenseDTO(Expense e) {
        this.id = e.getId();
        this.type = e.getType();
        this.approvedBy = new StaffDTO(e.getApprovedBy());
        this.isReceivedByFromStaff = e.isReceiverStaff();
        this.createdDate = e.getCreatedDate();
        this.amount = e.getAmount();
        this.receivedBy = !this.isReceivedByFromStaff ? e.getReceiverOutSideStaff() : null;
        this.receivedByStaff = this.isReceivedByFromStaff ? new StaffDTO(e.getReceiverFromStaff()) : null;

    }
}
