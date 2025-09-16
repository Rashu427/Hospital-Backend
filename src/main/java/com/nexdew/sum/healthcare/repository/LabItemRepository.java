package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.LabItem;
import com.nexdew.sum.healthcare.model.request.LabItemRequestResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LabItemRepository extends JpaRepository<LabItem, String> {
    boolean existsByIdAndStatus(String labItemId, boolean status);

    @Query(value = "Select l from LabItem l where l.hospital.id = :hospitalId and l.status = :status")
    List<LabItem> getAllLabItem(@Param("hospitalId") String hospitalId, @Param("status") boolean status);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.request.LabItemRequestResponse(l) from LabItem l where l.hospital.id = :hospitalId and l.status = :status")
    Page<LabItemRequestResponse> getLabItems(@Param("hospitalId") String hospitalId, @Param("status") boolean status, PageRequest pagination);

    @Modifying
    @Query(value = "update LabItem l set l.status = false where l.id=:labItemId")
    void deleteLabItem(String labItemId);
}
