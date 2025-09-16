package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.ReportPreferences;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportPreferenceResponse {

    private String reportName;
    private PreferenceReportType reportType;
    private boolean headerVisible;
    private  boolean customStyling;
    private String marginRight;
    private String marginLeft;
    private String marginTop;
    private String marginBottom;
    private String hospitalId;

    public ReportPreferenceResponse(ReportPreferences reportPreferences)
    {
        this.reportName=reportPreferences.getReportName();
        this.reportType=reportPreferences.getReportType();
        this.headerVisible=reportPreferences.isHeaderVisible();
        this.customStyling = reportPreferences.isCustomStyling();
        this.marginBottom=reportPreferences.getMarginBottom() + reportPreferences.getMeasuringUnit().name().toLowerCase();
        this.marginLeft=reportPreferences.getMarginLeft() + reportPreferences.getMeasuringUnit().name().toLowerCase();
        this.marginRight=reportPreferences.getMarginRight() + reportPreferences.getMeasuringUnit().name().toLowerCase();
        this.marginTop=reportPreferences.getMarginTop() + reportPreferences.getMeasuringUnit().name().toLowerCase();


    }
}
