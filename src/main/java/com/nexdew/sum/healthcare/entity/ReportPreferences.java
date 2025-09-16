package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.DischargeSummaryType;
import com.nexdew.sum.healthcare.constants.MeasuringUnit;
import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.UUID;

@Entity
@Table(name="report_preferences",schema="organisation")
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportPreferences extends Auditable {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    private UUID id;

    @Column(name = "report_name")
    private String reportName;

    @Column(name = "report_type")
    @Enumerated(EnumType.STRING)
    private PreferenceReportType reportType;

    @Column(name = "header_visible")
    private boolean headerVisible;

    @Column(name = "custom_styling")
    private  boolean customStyling;

    @Column(name = "margin_right")
    private int marginRight;

    @Column(name = "margin_left")
    private int marginLeft;

    @Column(name = "margin_top")
    private  int marginTop;

    @Column(name = "margin_bottom")
    private  int marginBottom;

    @Column(name = "measuring_unit")
    @Enumerated(EnumType.STRING)
    private MeasuringUnit measuringUnit;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    private Boolean status;


}
