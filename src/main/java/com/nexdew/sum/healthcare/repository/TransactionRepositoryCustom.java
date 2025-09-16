package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.OrderItem;
import com.nexdew.sum.healthcare.model.request.OpdReportRequest;

import java.util.List;

public interface TransactionRepositoryCustom {

    List<OrderItem> getAllTransactionsByDate(OpdReportRequest opdReportRequest);

}
