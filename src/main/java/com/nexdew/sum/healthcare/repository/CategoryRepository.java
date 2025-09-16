package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Category;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface CategoryRepository extends PagingAndSortingRepository<Category,String> {

    @Query("update Category c set c.status = false where c.id=:categoryId")
    @Modifying
    public int softDelete(@Param("categoryId") String categoryId);

    List<Category> findAllByStatus(Boolean status);
    

}
