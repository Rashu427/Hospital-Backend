package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.LabTestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LabTestItemRepository extends BaseRepository<LabTestItem, String> {

    List<LabTestItem> findAllByLabTestIdAndStatus(String labId, boolean status);

    @Modifying
    @Query("update LabTestItem labTestItem set labTestItem.status = false where labTestItem.id in :ids")
    void deleteAllByIds(@Param("ids") List<String> ids);
}