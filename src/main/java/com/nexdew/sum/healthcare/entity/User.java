package com.nexdew.sum.healthcare.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nexdew.sum.healthcare.constants.UserType;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Table(name = "user", schema = "organisation", uniqueConstraints = {@UniqueConstraint(columnNames = "mobile_number")})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends Auditable {

    @Id
    @Column(name="user_id")
    private String id;

    private String username;

    @Column(name = "mobile_number")
    private String mobileNumber;

    @JsonIgnore
    @ToString.Exclude
    private String password;

    @Column(name = "last_login")
    private Date lastLogin;
    
	private Boolean status;

    private Boolean profileCompleted;

    @Column(name = "next_step")
    private String nextStep;

    @Column(name = "otp")
    private String otp;

    @Column(name = "otp_expired_time")
    private Long otpExpiredTime;

    @Column(name = "is_blocked")
    private Boolean isBlocked;

    @OneToOne
    @JsonIgnore
    private Organisation organisation;
}
