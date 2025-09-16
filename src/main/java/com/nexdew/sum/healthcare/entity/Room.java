package com.nexdew.sum.healthcare.entity;

import java.io.Serializable;

import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@Table(name = "room", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Room extends Auditable implements Serializable {
    @Id
    private String id;
    @ManyToOne
    @JoinColumn(name = "ward")
    private ControlUnit ward;
    @Column(name = "room_number")
    private String roomNumber;
    private double charges;
    private boolean status;
    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch branch;
    public  Room(String id)
    {
        this.id=id;
    }
}
