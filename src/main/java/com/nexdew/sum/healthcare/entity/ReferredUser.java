package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name="hospital_referred_by",schema="organisation")
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferredUser extends Auditable {

    @Id
    private String id;
    private String name;
    @Column(name = "mobile_number")
    private String mobileNumber;
    @ManyToOne
    private ControlUnit type;
    private boolean status;
    @Column(name = "user_status")
    private UserStatus userStatus;
    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Branch hospital;

    public ReferredUser(String id){
        this.id = id;
    }

}
