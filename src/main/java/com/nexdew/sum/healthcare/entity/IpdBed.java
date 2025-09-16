package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.model.dto.IpdBedDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Table(name = "ipd_bed",schema = "organisation")
public class IpdBed {

    @Id
    private String id;

    @Column(name = "book_date")
    private Date bookDate;

    @Column(name = "exit_date")
    private Date exitDate;

    @ManyToOne
    private Patient patient;


    @ManyToOne
    @JoinColumn(name="bed_id")
    private  Bed bed;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;

    private Double dayCharge;
    @OneToOne
    @JoinColumn(name = "ward")
    private ControlUnit ward;

    @ManyToOne
    @JoinColumn(name = "ipd_detail")
    private IpdDetail ipdDetail;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private Organisation organisation;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    @Column(columnDefinition = "boolean default false")
    private boolean status;

    public IpdBed(IpdBedDto ipdBedDto,Patient patient,Branch branch,Organisation organization,IpdDetail ipdDetail,ControlUnit ward,Bed bed,Room room){
        this.id = ipdBedDto.getId();
        this.bookDate = ipdBedDto.getBookDate();
        this.exitDate = ipdBedDto.getExitDate();
        this.patient = patient;
        this.bed = bed;
        this.ipdDetail=ipdDetail;
        this.organisation=organization;
        this.ward= ControlUnit.builder().id(ipdBedDto.getWardId()).build();
        this.room=room;
        this.hospital=branch;
        this.dayCharge = room.getCharges();
    }


    public  IpdBed(String id)
    {
        this.id=id;
    }



}
