package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.CategoryTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "category_details" ,schema = "organisation")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category implements Serializable {

    @Id
    @Column(name = "category_id")
    private String id;

    private CategoryTypeEnum type;

    @Column(name = "description")
    private String desc;

    private String code;

    @Column(name = "status")
    private boolean status;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    public Category(String id){
        this.id=id;
    }
}
