package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.MeasuringUnit;
import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportPreferenceRequest {

   private UUID id;
   private String reportName;
   private PreferenceReportType reportType;
   private boolean headerVisible;
   private  boolean customStyling;
   private int marginRight;
   private int marginLeft;
   private  int marginTop;
   private  int marginBottom;
   private MeasuringUnit measuringUnit;
   private String hospitalId;
}
