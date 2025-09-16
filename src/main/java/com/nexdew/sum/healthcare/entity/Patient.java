package com.nexdew.sum.healthcare.entity;

import com.launchdarkly.shaded.org.checkerframework.common.aliasing.qual.Unique;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;


@Entity
@Data
@Table(name = "patient", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient extends Auditable implements Serializable {

    @Id
   // @Column(name = "id", nullable = false)
    private String id;

    @OneToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile personalDetails;
    private Boolean status;


    private String uhid;

    @ManyToOne
    private Branch branch;

    public Patient(String id){
        this.id = id;
    }
}
