package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import com.nexdew.sum.healthcare.constants.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Table(name = "user_personal_detail", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile extends Auditable {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "first_name")
    private String firstName;

    private String avatar;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "aadhar_number")
    private String aadharNumber;

    @Column
    private String email;

    private String salutation;

    private Date dob;

    private Gender gender;

    @Column(name = "marital_status")
    private MaritalStatus maritalStatus;

    @Column(name = "father_spouse_name")
    private String fatherOrSpouseName;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne
    private ControlUnit category;

    @Column(name="user_type")
    @Enumerated(EnumType.STRING)
    private UserType userType;

    private Boolean status;

    public UserProfile(String id){
        this.id=id;
    }

    public String getFullName(){
        return this.salutation + " " + this.firstName + " " + this.getLastName();
    }
}
