package com.nexdew.sum.healthcare.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.HospitalForm;
import com.nexdew.sum.healthcare.entity.IpdBed;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.response.AddressResponseDTO;
import com.nexdew.sum.healthcare.model.response.OrderDto;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.DocumentService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.LinkedHashMap;

@Service
@AllArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final IpdDetailRepository ipdDetailRepository;

    private final AddressRepository addressRepository;

    private final HospitalFormRepository hospitalFormRepository;

    private final OrderRepository orderRepository;

    private final IpdBedRepository ipdBedRepository;

    private final LineSeparator lineSeparator = new LineSeparator(1F, 100F, Color.BLACK, Element.ALIGN_CENTER, -1);

    private  static  final String DATE_TIME ="Date/Time";
    private  static  final String AGESEX="Age/Sex";
    private  static  final String ADDRESSDET ="Address";

    @Override
    public ByteArrayInputStream createIpdConsentPdf(String ipdId) {
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdId).orElseThrow(()-> new ResourceNotFoundExeception("Ipd Detail Does not exists"));
        IpdBed bed = ipdBedRepository.findWardIdByIpdDetailIdAndExitDateNull(ipdDetail.getId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.BED_NOT_EXISTS));
        AddressResponseDTO address = addressRepository.findByUserProfile(ipdDetail.getPatient().getPersonalDetails().getId());
        HospitalForm hospitalForm = hospitalFormRepository.findByHospitalId(ipdDetail.getHospital().getId()).orElseThrow(()->new ResourceNotFoundExeception("Hospital Data does not exists"));

        //Initializing important Objects
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, outputStream);
        document.open();

        //Initializing headers - For Line Separator use Blank -> ""
        String [] headers = {"Consent Form","Patient Agreement to Investigation or Treatment","","Patient Details", ""};
        createHeader(headers, document);

        //Initializing Key Value Pair for Table
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        values.put("UHID", ipdDetail.getPatient().getUhid());
        values.put(DATE_TIME, ipdDetail.getCreatedDate().toString());
        values.put("Name", ipdDetail.getPatient().getPersonalDetails().getFullName());
        values.put("Ward Detail", bed.getWard().getDescription());
        values.put(AGESEX, ipdDetail.getPatient().getPersonalDetails().getGender().name());
        values.put("Mobile number", ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber());
        values.put(ADDRESSDET, (!ObjectUtils.isEmpty(address) ? address.getAddress() : "-"));

        createTableData(values,document, 2, new float[]{10f,10f}, font);

        Paragraph paragraph3 = new Paragraph(hospitalForm.getDescription1(), font);
        document.add(paragraph3);

        document.close();

        return new ByteArrayInputStream(outputStream.toByteArray());

    }

    @Override
    public ByteArrayInputStream createIpdClearancePdf(String ipdId) {
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdId).orElseThrow(()-> new ResourceNotFoundExeception("Ipd Detail Does not exists"));
        AddressResponseDTO address = addressRepository.findByUserProfile(ipdDetail.getPatient().getPersonalDetails().getId());
        //Initializing important Objects
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, outputStream);
        document.open();

        //Initializing headers - For Line Separator use Blank -> ""
        String [] headers = {"CLEARANCE CARD OF PATIENT",ipdDetail.getHospital().getName(), ipdDetail.getHospital().getEmail(), ""};
        createHeader(headers, document);

        //Initializing Key Value Pair for Table
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        values.put("UHID", ipdDetail.getPatient().getUhid());
        values.put(DATE_TIME, ipdDetail.getCreatedDate().toString());
        values.put("Name", ipdDetail.getPatient().getPersonalDetails().getFullName());
        values.put("Ward Detail", ipdDetail.getBedDetails());
        values.put(AGESEX, ipdDetail.getPatient().getPersonalDetails().getGender().name());
        values.put("Mobile number", ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber());
        values.put(ADDRESSDET, (!ObjectUtils.isEmpty(address) ? address.getAddress() : "-"));

        createTableData(values,document, 2, new float[]{10f,10f}, font);
        document.add(new Chunk());
        Paragraph paragraph3 = new Paragraph("I herbly declared that All my dues are cleared", font);
        document.add(paragraph3);
        document.close();
        return new ByteArrayInputStream(outputStream.toByteArray());
    }

    @Override
    public ByteArrayInputStream createIPDReceiptPdf(String ipdId){
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdId).orElseThrow(()-> new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST));
        AddressResponseDTO address = addressRepository.findByUserProfile(ipdDetail.getPatient().getPersonalDetails().getId());
        OrderDto orderDto = orderRepository.findByEntity(ipdId);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 10, 10);
        Font font = FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        String [] headers = {ipdDetail.getHospital().getName(), ipdDetail.getHospital().getContactNo(), ipdDetail.getHospital().getEmail(),"","Against Bill Receipt",""};
        PdfWriter.getInstance(document, out);
        document.open();
        createHeader(headers,document);
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        values.put("UHID", ipdDetail.getPatient().getUhid());
        values.put(DATE_TIME, ipdDetail.getCreatedDate().toString());
        values.put("Name", ipdDetail.getPatient().getPersonalDetails().getFullName());
        values.put(AGESEX, ipdDetail.getPatient().getPersonalDetails().getGender().name());
        values.put("Total Amount",  String.valueOf(orderDto.getTotalAmount()));
        values.put("Paid Amount", String.valueOf(orderDto.getPaidAmount()));
        values.put("Category", ipdDetail.getPatient().getPersonalDetails().getCategory().getValue());
        values.put("Receipt Number", ipdDetail.getIpdNumber());
        values.put("Receipt Mode", "CASH");
        values.put(ADDRESSDET, (!ObjectUtils.isEmpty(address) ? address.getAddress() : "-"));
        createTableData(values, document, 2, new float[]{10f, 10f}, font);
        document.add(new Chunk(new LineSeparator(1F, 100F, Color.WHITE, Element.ALIGN_CENTER, -1)));
        LinkedHashMap<String, String> value2 = new LinkedHashMap<>();
        value2.put("Admin","");
        value2.put("Received with thanks from",ipdDetail.getPatient().getPersonalDetails().getFirstName());
        value2.put("Authorized signatory","");
        createTableData(value2, document, 2, new float[]{10f, 10f}, font);
        document.add(lineSeparator);
        document.close();
        return new ByteArrayInputStream(out.toByteArray());
    }

    public void createHeader(String []headers, Document document) {
        Font font = FontFactory.getFont(FontFactory.TIMES, 18);
        for(String text : headers){
            if(text.equals("")) {
                document.add(new Chunk(lineSeparator));
                continue;
            }
            Paragraph paragraph = new Paragraph(text, font);
            paragraph.setAlignment(Element.ALIGN_CENTER);
            document.add(paragraph);
        }
    }

    public void createTableData(LinkedHashMap<String, String> values, Document document, Integer numOfColumns, float [] tableWidths, Font font){
        if(ObjectUtils.isEmpty(font)) font =  FontFactory.getFont(FontFactory.COURIER_BOLD, 11);
        PdfPTable table = new PdfPTable(numOfColumns);
        table.setWidthPercentage(100);
        table.setWidths(tableWidths);
        PdfPCell cell = new PdfPCell();

        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5f);

        Font finalFont = font;
        values.forEach((k, v)->{
            cell.setPhrase(new Phrase(k+" : " + v, finalFont));
            table.addCell(cell);
        });
        int leftCol = 0;
        if(values.size()%numOfColumns != 0)
         leftCol = numOfColumns - (values.size()%numOfColumns);
        while(leftCol>0){
            cell.setPhrase(new Phrase("",font));
            table.addCell(cell);
            leftCol--;
        }

        document.add(table);
    }

}
