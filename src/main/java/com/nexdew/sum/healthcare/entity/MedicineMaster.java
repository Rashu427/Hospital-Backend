package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.UUID;

@Entity
@Data
@Builder
@Table(name = "med_master", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class MedicineMaster extends  Auditable {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    private UUID id;

    private String medicineName;
    private String composition;
    private boolean status;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    public MedicineMaster(String medicineId) {
        this.id=id;
    }
}
