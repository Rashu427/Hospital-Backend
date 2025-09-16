package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;


@Entity
@Table(name = "states",schema = "master")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class State {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "name", nullable = false)
    private  String name;

    @Column(name = "country_id", nullable = false)
    private Long countryId;

    @Column(columnDefinition = "boolean default true")
    private  boolean status;

    public  State(long id)
    {
        this.id=id;
    }
}
