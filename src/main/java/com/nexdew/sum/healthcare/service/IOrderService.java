package com.nexdew.sum.healthcare.service;

import com.lowagie.text.DocumentException;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.entity.Opd;
import com.nexdew.sum.healthcare.model.response.OrderDto;
import com.nexdew.sum.healthcare.model.response.OrderListResponse;
import com.nexdew.sum.healthcare.model.response.TransactionDto;
import org.springframework.data.domain.Page;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;

public interface IOrderService {
    void createInvoiceForOpd(Opd opd, OpdRequest paymentInfo);
    void createTransactionsForOrder(Order order, List<PaymentDto> paymentInfo);
    String clearOrder(String orderId, List<PaymentDto> paymentDtoList);
    String depositWithdrawAmount(String orderId, List<PaymentDto> paymentDtoList);
    List<TransactionDto> getAllTransactionOfOrder(String orderId);
    List<TransactionDto> getAllTransactionOfEntity(String entityId);
    OrderDto getOrderDetailsForEntity(String entityId);
    String updateOrderItem(String orderItemId, OrderItemRequest orderItemRequest);
    Order addNewOrderForPatientService(OrderRequest orderRequest);
    Page<OrderListResponse> getOrders(BaseRequest baseRequest);
    OrderDto getOrderDetails(String orderId) throws ResourceNotFoundExeception;
    long getOrderNo(String hospitalId) throws  ResourceNotFoundExeception;

    Order deleteOrder(DeleteRequest deleteRequest) throws ResourceNotFoundExeception;
    ByteArrayInputStream createPdf(OpdReportRequest opdReportRequest) throws FileNotFoundException, ParseException;

    public void generate(HttpServletResponse response, OpdReportRequest opdReportRequest) throws DocumentException, IOException;

    Order generateReceipt(IpdDetail ipd, Double amount);
}
