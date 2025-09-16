package com.nexdew.sum.healthcare.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.nexdew.sum.healthcare.constants.*;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.InvalidStateException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.FinancialYear;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IOrderService;
import com.nexdew.sum.healthcare.util.DateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements IOrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final TransactionRepository transactionRepository;
    private final BranchRepository hospitalRepository;
    private final IpdDetailRepository ipdDetailRepository;
    private final UserProfileRepository userProfileRepository;
    private final PatientServiceRepository patientServiceRepository;
    private final PatientRepository patientRepository;
    private final AddressRepository addressRepository;
    private final PatientLabTestRepository patientLabTestRepository;
    private final DateService dateService;
    private final PatientDischargeRepository patientDischargeRepository;
    private  final IpdAdvanceRepository ipdAdvanceRepository;

    private static final String ORDER_NOT_EXISTS = "Order deos not exist";

    @Override
    public void createInvoiceForOpd(Opd opd, OpdRequest opdRequest) {
        if (ObjectUtils.isEmpty(opd.getPatient()) && ObjectUtils.isEmpty(opd.getPatient().getPersonalDetails())) {
            throw new ResourceNotFoundExeception("Patient not found");
        }
        Order order = createOrderForUser(opd);
        createOrderItemForUser(order, opd, opdRequest);
        createTransactionsForOrder(order, opdRequest.getPaymentInfo());
        order.setNetAmount(calculateTotalPaidAmount(order));
        Double total = order.getTotalAmount();
        Double paid = calculateTotalPaidAmount(order);
        if (paid.equals(total)) order.setOrderStatus(OrderStatus.CLOSED);
        else order.setOrderStatus(OrderStatus.INPROGRESS);
        orderRepository.save(order);
        //TODO: send email and other validation

    }

    private Order createOrderForUser(Opd opd) {
        //TODO: check logic and lifecycle for orderStatus
        Order order = Order.builder()
                .orderStatus(OrderStatus.ACTIVE)
                .entityId(opd.getId())
                .organisation(opd.getOrganisation())
                .totalAmount(opd.getRegistrationAmount())
                .hospital(opd.getHospital())
                .status(true)
                .userProfile(opd.getPatient().getPersonalDetails())
                .id(String.valueOf(UUID.randomUUID()))
                .orderDate(new Date())
                .build();
        return orderRepository.save(order);
    }

    //todo: set any default service for OPD and discountAuthorityType
    private OrderItem createOrderItemForUser(Order order, Opd opd, OpdRequest opdRequest) {
        OrderItem orderItem = OrderItem.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .order(order)
                .entityId(opd.getId())
                .doctor(opd.getDoctor())
                .discountAuthority(!ObjectUtils.isEmpty(opdRequest.getDiscountAuthorityId()) ? DiscountAuthority.builder().id(opdRequest.getDiscountAuthorityId()).build() : null)
                .serviceType(PatientServiceType.OPD)
                .finalAmount(opdRequest.getFinalAmount())
                .procedureName("OPD")
                .discount(opdRequest.getDiscount())
                .discount(opdRequest.getDiscount())
                .amount(opd.getRegistrationAmount())
                .quantity(1)
                .status(true)
                //.userProfile(opd.getPatient().getPersonalDetails())
                .build();
        return orderItemRepository.save(orderItem);
    }


    @Override
    public void createTransactionsForOrder(Order order, List<PaymentDto> paymentInfo) {
        if (paymentInfo != null && !paymentInfo.isEmpty()) {
            List<Transaction> transactions = new ArrayList<>();
            paymentInfo.forEach(obj ->
                    transactions.add
                            (Transaction.builder().transactionId(obj.getTransactionId()).transactionType(obj.getTransactionType())
                                    .cardHolderName(obj.getCardHolderName()).cardNumber(obj.getCardNumber()).upiNumber(obj.getUpiNumber())
                                    .userProfile(order.getUserProfile())
                                    .amount(obj.getAmount()).paymentMethod(obj.getPaymentMethod()).order(order).id(String.valueOf(UUID.randomUUID())).build())
            );
            transactionRepository.saveAll(transactions);
        }
    }

    @Transactional
    private void createOrderItemsForPatientService(List<OrderItem> orderItems, Order order) {
        List<OrderItem> finalOrderItems = orderItems
                .stream()
                .map(orderItem -> {
                    orderItem.setId(String.valueOf(UUID.randomUUID()));
                    orderItem.setOrder(order);
                    return orderItem;
                })
                .collect(Collectors.toList());

        orderItemRepository.saveAll(finalOrderItems);
    }


    @Override
    @Transactional
    public String clearOrder(String orderId, List<PaymentDto> paymentDtoList) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isEmpty()) {
            throw new ResourceNotFoundExeception(ORDER_NOT_EXISTS);
        }
        Order order = optionalOrder.get();
        if(order.getOrderStatus().equals(OrderStatus.CLOSED)) {
            throw new InvalidStateException("Order is already closed");
        }

        if(order.getOrderType().equals(OrderType.IPD) && ipdDetailRepository.existsByIdAndStatus(order.getEntityId(), Boolean.TRUE)) {
            IpdDetail ipd = ipdDetailRepository.findByIdAndStatus(order.getEntityId(), Boolean.TRUE);

            if(ipd.getPaymentType().equals(PaymentType.TPA)) {
                order.setOrderStatus(OrderStatus.CLOSED);
                order.setPaidAmount(order.getNetAmount());
                order.setRemark("Paid By TPA");
                orderRepository.save(order);

                ipd.setIpdStatus(IpdStatus.PAID);
                ipdDetailRepository.save(ipd);
                return order.getId();
            }

            ipd.setIpdStatus(IpdStatus.PAID);
            ipdDetailRepository.save(ipd);
        }

        createTransactionsForOrder(order, paymentDtoList);
        Double total = order.getNetAmount() - order.getPaidAmount();
        Double paid = calculateTotalPaidAmount(order);
        if (paid.equals(total)) order.setOrderStatus(OrderStatus.CLOSED);
        else order.setOrderStatus(OrderStatus.INPROGRESS);
        order.setPaidAmount(paid);
        orderRepository.save(order);

        return orderId;
    }

    public double calculateTotalPaidAmount(Order order) {
        List<TransactionDto> paymentDtoList = transactionRepository.getAllTransactionOfOrder(order.getId());
        double totalReceivedAmount = 0;
        double totalGivenAmount = 0;
        //TODO: DISCUSS LOGIC WITH TEAM
        if (paymentDtoList != null && !paymentDtoList.isEmpty()) {

            totalReceivedAmount = paymentDtoList.stream().filter(obj -> obj.getTransactionType().equals(TransactionType.CREDIT.name())).mapToDouble(TransactionDto::getAmount).sum();
            totalGivenAmount = paymentDtoList.stream().filter(obj -> obj.getTransactionType().equals(TransactionType.DEBIT.name())).mapToDouble(TransactionDto::getAmount).sum();
        }
        return totalReceivedAmount - totalGivenAmount;
    }

    //TODO: CHECK TRANSACTION COUNT: PARTIAL PAYMENT SHOULD NOT BE MORE THAN <2> TIMES
    // TODO: add total received amount in Order till now
    @Override
    @Transactional
    public String depositWithdrawAmount(String orderId, List<PaymentDto> paymentDtoList) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isEmpty()) {
            throw new ResourceNotFoundExeception(ORDER_NOT_EXISTS);
        }
        Order order = optionalOrder.get();

        if (order.getOrderStatus().equals(OrderStatus.CLOSED)) {
            return "Order is already closed";
        }
        createTransactionsForOrder(order, paymentDtoList);
        Double paid = calculateTotalPaidAmount(order);
        if (paid.equals(order.getTotalAmount())) order.setOrderStatus(OrderStatus.CLOSED);
        else order.setOrderStatus(OrderStatus.INPROGRESS);
        order.setNetAmount(paid);
        orderRepository.save(order);
        return orderId;
    }

    @Override
    public List<TransactionDto> getAllTransactionOfOrder(String orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundExeception(ORDER_NOT_EXISTS);
        }
        return transactionRepository.getAllTransactionOfOrder(orderId);
    }

    @Override
    public List<TransactionDto> getAllTransactionOfEntity(String entityId) {
        if (!orderRepository.existsByEntityId(entityId)) {
            throw new ResourceNotFoundExeception(ORDER_NOT_EXISTS);
        }
        return transactionRepository.getAllTransactionOfEntity(entityId);
    }

    @Override
    public OrderDto getOrderDetailsForEntity(String entityId) {
        return null;
    }

    @Override
    public String updateOrderItem(String orderItemId, OrderItemRequest orderItemRequest) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId).orElse(null);
        if (orderItem == null) {
            throw new ResourceNotFoundExeception(ORDER_NOT_EXISTS);
        }
        orderItem.setAmount(orderItemRequest.getAmount());
        orderItem.setDiscount(orderItemRequest.getDiscount());
        orderItem.setQuantity(orderItemRequest.getQuantity());
        orderItem.setFinalAmount(orderItemRequest.getFinalAmount());
        orderItem.setDiscountAuthority(orderItemRequest.getDiscountAuthorityId() != null ? DiscountAuthority.builder().id(orderItemRequest.getDiscountAuthorityId()).build() : null);

        orderItem = orderItemRepository.save(orderItem);

        List<OrderItem> orderItemList = orderItemRepository.findByOrderId(orderItem.getOrder().getId());
        double totalAmount = 0;
        if (!ObjectUtils.isEmpty(orderItemList)) {
            totalAmount = orderItemList.stream().mapToDouble(OrderItem::getAmount).sum();
        }
        Order order = orderItem.getOrder();
        Double total = order.getTotalAmount();
        Double paid = calculateTotalPaidAmount(order);
        if (paid.equals(total)) order.setOrderStatus(OrderStatus.CLOSED);
        else order.setOrderStatus(OrderStatus.INPROGRESS);
        order.setTotalAmount(totalAmount);

        order.setNetAmount(calculateTotalPaidAmount(order));
        orderRepository.save(order);
        return orderItemId;
    }

    //public  int getMxNumber()

    @Transactional
    @Override
    public Order addNewOrderForPatientService(OrderRequest orderRequest) {
        Optional<Branch> optionalHospital = hospitalRepository.findById(orderRequest.getBranchId());
        if (optionalHospital.isEmpty()) {
            throw new ResourceNotFoundExeception("Hospital id not found");
        }
        Optional<UserProfile> optionalUserProfile = userProfileRepository.findByIdAndStatus(orderRequest.getUserProfileId(), Boolean.valueOf(true));
        if (optionalUserProfile.isEmpty()) {
            throw new ResourceNotFoundExeception("user not found.");
        }
        Order order = createOrderPatientService(orderRequest);
        createOrderItemsForPatientService(orderRequest.getOrderItems(), order);

        return order;
    }

    @Override
    public Page<OrderListResponse> getOrders(BaseRequest baseRequest) {

        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if (baseRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(baseRequest.getSortDirection().toUpperCase()), baseRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "lastModifiedDate")));
        }

        return orderRepository.getOrders(
                baseRequest.getHospitalId(),
                pagination
        );
    }

    private Order createOrderPatientService(OrderRequest orderRequest) {
        //TODO: check logic and lifecycle for orderStatus
        orderRequest.setId(String.valueOf(UUID.randomUUID()));
//       long recNo= getOrderNo(orderRequest.getBranchId());
//        orderRequest.setReceiptNo(recNo);
        Order order = new Order(orderRequest);

        return orderRepository.save(order);
    }

    @Transactional
    @Override
    public Order deleteOrder(DeleteRequest deleteRequest) throws ResourceNotFoundExeception {
        if (!orderRepository.existsById(deleteRequest.getId())) {
            throw new ResourceNotFoundExeception(Message.ORDER_DOES_NOT_EXIST);
        }
        Order order = null;
        Optional<Order> optionalOrder = orderRepository.findById(deleteRequest.getId());
        if (optionalOrder.isPresent()) {
            order = optionalOrder.get();
        }
        orderRepository.updateOrder(deleteRequest.getId(), OrderStatus.DELETED, deleteRequest.getRemark());
        orderItemRepository.updateOrderItem(deleteRequest.getId());
        return order;
    }


    @Override
    public long getOrderNo(String hospitalId) throws ResourceNotFoundExeception {
        long receiptNo = 0;
        FinancialYear financialYear = dateService.getFinancialYear();
        long receNo = orderRepository.getOrderReceiptNo(hospitalId, financialYear.getStartDate(), financialYear.getEndDate());
        receiptNo = receNo + 1;
        return receiptNo;
    }


    @Override
    public OrderDto getOrderDetails(String orderId) throws ResourceNotFoundExeception {

        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundExeception(Message.ORDER_DOES_NOT_EXIST);
        }
        Order order = null;
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isPresent()) {
            order = optionalOrder.get();
        }
        Optional<Patient> patientOptional = patientRepository.findByPersonalDetailsId(order.getUserProfile().getId());
        if (patientOptional.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST);
        }
        PatientResponse patientResponse = new PatientResponse(patientOptional.get());
        patientResponse.setAddress(addressRepository.findByUserProfile(patientResponse.getUserProfileId()));

        List<PatientServiceRecordDTO> patientServiceRecords = patientServiceRepository.findDetailByOrderId(orderId).stream()
                .map(PatientServiceRecordDTO::new)
                .map(patientServiceRecord -> {
                    if (patientServiceRecord.getPatientServiceType().equals(PatientServiceType.LAB_TEST)) {
                        Optional<PatientLabTest> optionalPatientLabTest = patientLabTestRepository.findById(patientServiceRecord.getEntityId());
                        if (optionalPatientLabTest.isEmpty()) {
                            throw new ResourceNotFoundExeception("Not a valid patient lab.");
                        }
                        PatientLabTest patientLabTest = optionalPatientLabTest.get();
                        patientServiceRecord.setEntityId(patientLabTest.getLabTest().getId());
                    }
                    return patientServiceRecord;
                }).collect(Collectors.toList());


        List<OrderItemDto> orderItems = orderItemRepository.findDetailOrderId(orderId);

        for (OrderItemDto orderItem : orderItems) {
            PatientServiceRecordDTO patientServiceRecord = patientServiceRecords.stream().filter(o -> o.getId().equals(orderItem.getEntityId())).findAny().orElse(null);
            if (patientServiceRecord != null) {
                orderItem.setDepartmentId(patientServiceRecord.getDepartment());
                orderItem.setDepartmentName(patientServiceRecord.getDepartmentName());
            }
        }

        Date dischargeDate = null;
        Double advance = null;
        IpdDetail ipdDetail = ipdDetailRepository.findByIdAndStatus(order.getEntityId(), Boolean.TRUE);
        if(ipdDetail != null) {
            if (!ipdDetail.getIpdStatus().equals(IpdStatus.ACTIVE)) {
                Optional<PatientDischarge> optionalPatientDischarge = patientDischargeRepository.findByIpdDetailsIdAndStatus(ipdDetail.getId(), Boolean.TRUE);
                if (optionalPatientDischarge.isPresent()) {
                    dischargeDate = optionalPatientDischarge.get().getDischargeDate();
                }
            }
            advance = ipdAdvanceRepository.getSumOfAdvanceByIpdId(ipdDetail.getId());
        }

        return OrderDto.builder().
                patientDetails(patientResponse)
                .transactionDto(getAllTransactionOfOrder(orderId))
                .patientActiveServiceRecordDTOList(patientServiceRecords)
                .orderItems(orderItems)
                .id(order.getId())
                .orderDate(order.getOrderDate())
                .createdDate(order.getCreatedDate())
                .createdBy(order.getCreatedBy())
                .entityId(order.getEntityId())
                .totalAmount(order.getTotalAmount())
                .netAmount(!ObjectUtils.isEmpty(order.getNetAmount()) ? order.getNetAmount() : Double.valueOf(0))
                .paidAmount(order.getNetAmount())
                .orderType(order.getOrderType())
                .orderStatus(order.getOrderStatus())
                .receiptNo(order.getReceiptNo())
                .dischargeDate(dischargeDate)
                .discount(!ObjectUtils.isEmpty(order.getDiscount()) ? order.getDiscount() : Double.valueOf(0))
                .advance(!ObjectUtils.isEmpty(advance) ? advance : Double.valueOf(0))
                .build();
    }

    @Override
    public ByteArrayInputStream createPdf(OpdReportRequest opdReportRequest) throws ParseException {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        LineSeparator line = new LineSeparator(2f, 100f, Color.BLACK, Element.ALIGN_CENTER, -1);


        List<OrderItem> orderItems = transactionRepository.getAllTransactionsByDate(opdReportRequest);

        if (orderItems.isEmpty()) {
            throw new ResourceNotFoundExeception("No Transactions found");
        }
        HeaderFooter footer = new HeaderFooter(new Phrase("Sumaitri ", new Font(Element.ALIGN_CENTER)), true);
        document.setFooter(footer);
        document.open();
        createHeader(document, orderItems.get(0).getOrder().getHospital());
        createTableData(document, "Records", orderItems);
        double sum = orderItems.stream().mapToDouble(OrderItem::getFinalAmount).sum();
        document.add(new Chunk(line));
        Paragraph grandTotal = new Paragraph("Grand Total : " + sum, FontFactory.getFont(FontFactory.COURIER_BOLD));
        grandTotal.setAlignment(Element.ALIGN_RIGHT);
        document.add(grandTotal);
        document.close();
        return new ByteArrayInputStream(out.toByteArray());
    }

    public void createHeader(Document document, Branch branch) {
        Font font = FontFactory.getFont(FontFactory.TIMES_BOLD, 12);
        Paragraph paragraphTitle = new Paragraph(branch.getName(), font);
        Paragraph address = new Paragraph(branch.getContactNo(), font);
        Paragraph email = new Paragraph(branch.getEmail(), font);
        email.setAlignment(Element.ALIGN_CENTER);
        address.setAlignment(Element.ALIGN_CENTER);
        paragraphTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraphTitle);
        document.add(address);
        document.add(email);
        document.add(Chunk.NEWLINE);

    }

    public void createHeadeItems(Document document) {
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{3.0f, 6.0f, 5.0f, 5.0f, 4.0f, 4.0f, 4.0f});
        PdfPCell cell = new PdfPCell();
        cell.setPadding(5f);
        cell.setBorder(Rectangle.NO_BORDER);
        // table headers
        cell.setPhrase(new Phrase("Srno", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("UHID", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Proc Name", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Patient", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("S.Amt", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("S.Disc", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Net-Amt", font));
        table.addCell(cell);
        document.add(table);
    }



    public void createTableData(Document document, String title, List<OrderItem> orderItems) {
        Font fontTitle = FontFactory.getFont(FontFactory.TIMES_BOLD, 12);
        Paragraph paragraphTitle = new Paragraph(title, fontTitle);
        paragraphTitle.setSpacingAfter(8f);
        document.add(paragraphTitle);
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{3.0f, 6.0f, 5.0f, 5.0f, 4.0f, 4.0f, 4.0f});
        PdfPCell cell = new PdfPCell();
        cell.setPadding(5f);


        cell.setBorder(Rectangle.NO_BORDER);
        final Font fontCell = FontFactory.getFont(FontFactory.TIMES, 10);
        int index = 0;
        // listing cells
        for (OrderItem orderItem : orderItems) {
            cell.setPhrase(new Phrase(String.valueOf(index + 1), fontCell));
            table.addCell(cell);
            Patient patient = patientRepository.findByPersonalDetailsId(orderItem.getOrder().getUserProfile().getId()).get();
            cell.setPhrase(new Phrase(patient.getUhid(), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(orderItem.getProcedureName(), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(orderItem.getOrder().getUserProfile().getFirstName() + " " + orderItem.getOrder().getUserProfile().getLastName(), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(String.valueOf(orderItem.getAmount()), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(String.valueOf(orderItem.getDiscount()), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(String.valueOf(orderItem.getFinalAmount()), fontCell));
            table.addCell(cell);


            ++index;

        }
        document.add(table);
    }

    @Override
    @Transactional
    public void generate(HttpServletResponse response, OpdReportRequest opdReportRequest) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        LineSeparator line = new LineSeparator(2f, 100f, Color.BLACK, Element.ALIGN_CENTER, -1);
        HeaderFooter footer = new HeaderFooter(new Phrase("Sumaitri ", new Font(Element.ALIGN_CENTER)), true);
        document.setFooter(footer);
        // get the document and write the response to output stream
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();
        List<OrderItem> orderItems = transactionRepository.getAllTransactionsByDate(opdReportRequest);
        if (orderItems.isEmpty()) {
            throw new ResourceNotFoundExeception("No Transactions found");
        }
        createHeader(document, orderItems.get(0).getOrder().getHospital());
        document.add(line);
        createHeadeItems(document);
        document.add(line);
        if(opdReportRequest.getServicesType().equals(PatientServiceType.ALL)) {
            Map<PatientServiceType, List<OrderItem>> result =
                    orderItems.stream().collect(
                            Collectors.groupingBy(OrderItem::getServiceType)
                    );

            for (Map.Entry<PatientServiceType, List<OrderItem>> entry : result.entrySet()) {

                createTableData(document, entry.getKey().toString(), entry.getValue());
            }
        } else {
            createTableData(document, "Records", orderItems);
        }

        double sum = orderItems.stream().mapToDouble(OrderItem::getFinalAmount).sum();
        document.add(new Chunk(line));
        Paragraph grandTotal = new Paragraph("Grand Total : " + sum, FontFactory.getFont(FontFactory.COURIER_BOLD));
        grandTotal.setAlignment(Element.ALIGN_RIGHT);
        document.add(grandTotal);
        document.close();


    }

    @Override
    @Transactional
    public Order generateReceipt(IpdDetail ipd, Double amount) {
        Order order = Order.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .receiptNo(getOrderNo(ipd.getHospital().getId()))
                .orderStatus(OrderStatus.CLOSED)
                .orderDate(new Date())
                .orderType(OrderType.RECEIPT)
                .entityId(ipd.getId())
                .netAmount(amount)
                .status(true)
                .hospital(ipd.getHospital())
                .organisation(ipd.getHospital().getOrganisation())
                .totalAmount(amount)
                .userProfile(ipd.getPatient().getPersonalDetails())
                .build();

        order = orderRepository.save(order);

        Transaction transaction = Transaction.builder()
                .id(String.valueOf(UUID.randomUUID()))
                .amount(amount)
                .transactionType(TransactionType.CREDIT.name())
                .paymentMethod("CASH")
                .order(order)
                .build();

        transactionRepository.save(transaction);
        return order;
    }

    public void createTableDataUsingMap(Document document, String title, List<OrderItem> orderItems) {
        Font fontTitle = FontFactory.getFont(FontFactory.TIMES_BOLD, 12);
        Paragraph paragraphTitle = new Paragraph(title, fontTitle);
        paragraphTitle.setSpacingAfter(8f);
        document.add(paragraphTitle);
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        // setting column widths
        table.setWidths(new float[]{3.0f, 4.0f, 5.0f, 5.0f, 4.0f, 4.0f, 4.0f});
        PdfPCell cell = new PdfPCell();
        cell.setPadding(5f);
        // table headers
        cell.setPhrase(new Phrase("Srno", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("UHID", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Proc Name", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Patient", font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("S.Amt", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("S.Disc", font));
        table.addCell(cell);
        cell.setPhrase(new Phrase("Net-Amt", font));
        table.addCell(cell);


        final Font fontCell = FontFactory.getFont(FontFactory.TIMES, 10);

        int index = 0;
        for (OrderItem orderItem : orderItems) {
            cell.setPhrase(new Phrase(String.valueOf(index + 1), fontCell));
            table.addCell(cell);
            Patient patient = patientRepository.findByPersonalDetailsId(orderItem.getOrder().getUserProfile().getId()).get();
            cell.setPhrase(new Phrase(patient.getUhid(), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(orderItem.getProcedureName(), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(orderItem.getOrder().getUserProfile().getFirstName() + " " + orderItem.getOrder().getUserProfile().getLastName(), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(String.valueOf(orderItem.getAmount()), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(String.valueOf(orderItem.getDiscount()), fontCell));
            table.addCell(cell);
            cell.setPhrase(new Phrase(String.valueOf(orderItem.getFinalAmount()), fontCell));
            table.addCell(cell);


            ++index;

        }
        document.add(table);


    }


}
