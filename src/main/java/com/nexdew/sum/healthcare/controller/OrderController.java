package com.nexdew.sum.healthcare.controller;

import com.lowagie.text.DocumentException;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.OrderDto;
import com.nexdew.sum.healthcare.model.response.TransactionDto;
import com.nexdew.sum.healthcare.service.IOrderService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {


    private final IOrderService orderService;

    @PostMapping("/clear/{orderId}")
    public ResponseEntity<ApiResponse> clearOrder(@RequestBody List<PaymentDto> paymentDtoList, @PathVariable String orderId){
        log.info("get Active Order of patient");
        String  id = orderService.clearOrder(orderId,paymentDtoList);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Order cleared", id),
                HttpStatus.OK);
    }

    @PostMapping("/deposit/{orderId}")
    public ResponseEntity<ApiResponse> depositWithdrawAmount(@RequestBody List<PaymentDto> paymentDtoList, @PathVariable String orderId){
        log.info("get Active Order of patient");
        String  id = orderService.depositWithdrawAmount(orderId,paymentDtoList);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Order Deposit", id),
                HttpStatus.OK);
    }

    @GetMapping("/transaction/{orderId}")
    public ResponseEntity<ApiResponse> getAllTransactionOfOrder( @PathVariable String orderId){
        log.info("Get all transaction of order");
        List<TransactionDto> transactionDtos = orderService.getAllTransactionOfOrder(orderId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Fetched All Transactions", transactionDtos),
                HttpStatus.OK);
    }

    @GetMapping("/transaction/entity/{entityId}")
    public ResponseEntity<ApiResponse> getAllTransactionOfEntity( @PathVariable String entityId){
        log.info("Get all transaction of order");
        List<TransactionDto> transactionDtos = orderService.getAllTransactionOfEntity(entityId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Fetched All Transactions", transactionDtos),
                HttpStatus.OK);
    }

    @GetMapping("/{entityId}")
    public ResponseEntity<ApiResponse> getOrderForEntity(@PathVariable String entityId){
        log.info("fetch orderDto by entity id");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "new order created", orderService.getOrderDetailsForEntity(entityId)),
                HttpStatus.OK);
    }

    @PutMapping("/updateOrderItem/{orderItemId}")
    public ResponseEntity<ApiResponse> updateOrderItem(@PathVariable String orderItemId,@RequestBody OrderItemRequest orderItemRequest){
        log.info("fetch orderDto by entity id");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "order item update", orderService.updateOrderItem(orderItemId,orderItemRequest)),
                HttpStatus.OK);
    }

    @PostMapping("/get")
    public ResponseEntity<ApiResponse> getAllOrders(@RequestBody BaseRequest baseRequest) throws Exception {

        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Order fetched Succcessfullly.", orderService.getOrders(baseRequest)), HttpStatus.OK);
    }


    @GetMapping("get/{id}")
    public ResponseEntity<ApiResponse> getOrderById(@PathVariable String id) {
        log.info("get order by order id");
        OrderDto getOrderDetails = orderService.getOrderDetails(id);
       // return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Order fetch successfully", null), HttpStatus.CREATED);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Order fetch successfully", getOrderDetails), HttpStatus.CREATED);
    }



    @PostMapping("delete")
    public ResponseEntity<ApiResponse> deleteOrderById(@RequestBody @Valid DeleteRequest deleteRequest) {
        log.info("delete order by order id");
        Order order=orderService.deleteOrder(deleteRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Order Delete successfully", order.getId()), HttpStatus.OK);
    }

    @PostMapping(value = "report")
    public void createPdf(@RequestBody OpdReportRequest opdReportRequest,HttpServletResponse response) throws IOException, ParseException {
        response.setContentType("application/pdf");
        String headerkey = "Content-Disposition";
        String headervalue = "attachment; filename=pdf_"+"Collection"+".pdf";
        response.setHeader(headerkey, headervalue);
        orderService.generate(response,opdReportRequest);
    }

    @GetMapping("/pdf/collection")
    public void generator(HttpServletResponse response,OpdReportRequest opdReportRequest) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        String headerkey = "Content-Disposition";
        String headervalue = "attachment; filename=pdf_"+"Collection"+".pdf";
        response.setHeader(headerkey, headervalue);
        orderService.generate(response,opdReportRequest);
    }








}
