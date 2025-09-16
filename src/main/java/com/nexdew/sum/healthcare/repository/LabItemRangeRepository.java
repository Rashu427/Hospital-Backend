package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.LabItemRange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LabItemRangeRepository extends JpaRepository<LabItemRange, String> {

    List<LabItemRange> findByLabItemIdAndStatus(String labItemId, boolean status);

    @Modifying
    @Query(value = "update LabItemRange l set l.status = false where l.labItem.id=:labItemId")
    void deleteAllByLabItemId(String labItemId);
}