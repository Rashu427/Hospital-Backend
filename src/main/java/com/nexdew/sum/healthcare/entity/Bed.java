package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.BedStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Builder
@Table(name = "bed", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Bed extends Auditable implements Serializable {
    @Id
    private String id;

    private String bedNumber;
    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;
    private boolean status;

    @Column(name = "bed_status")
    @Enumerated(EnumType.STRING)
    private BedStatus bedStatus;
    public  Bed(String id)
     {
        this.id=id;
    }
}
