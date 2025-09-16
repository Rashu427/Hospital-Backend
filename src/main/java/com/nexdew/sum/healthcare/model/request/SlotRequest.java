package com.nexdew.sum.healthcare.model.request;


import com.nexdew.sum.healthcare.constants.WeekDay;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import javax.validation.constraints.NotNull;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlotRequest {

    private String id;

    private WeekDay weekDay;

    @NotNull(message = "timingStart cannot be null")
    private String timingStart;

    @NotNull(message = "timingEnd cannot be null")
    private String timingEnd;

    private String breakStart;

    private String breakEnd;

    private Boolean isOffDay;

}
