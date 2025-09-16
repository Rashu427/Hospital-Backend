package com.nexdew.sum.healthcare.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Builder
@Table(name = "branch",schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Branch extends Auditable implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
    @Column(name = "branch_id")
    private String id;

    private  String name;

    @Column(name = "description")
    private String desc;

    private boolean status;

    private String email;

    @Column(name = "contact_number")
    private String contactNo;

    @Column(name="opd_duration")
    private Integer opdDuration;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    @JsonIgnore
    private Organisation organisation;

    @Column(columnDefinition = "varchar(255) default null")
    private String logo;

    @Column(name = "add_line")
    private String addressLine;

    private String landmark;

    @ManyToOne
    private  City city;

    private String zipcode;

    @ManyToOne
    private State state;

    @ManyToOne
    private Country country;


    public Branch(String id){
        this.id=id;
    }


}
