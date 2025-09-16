package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "country",schema = "master")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Country {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    private String iso ;

    private String name ;

    private String nicename ;

    private String iso3;

    private Long numcode;

    private String phonecode;
    public Country(long id)
    {
        this.id=id;
    }


}
