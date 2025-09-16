package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdCareTakerDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CareTakerRepository extends JpaRepository<IpdCareTakerDetail, String> {


    Optional<IpdCareTakerDetail> findByIpdDetailId(String ipdId);
    List<IpdCareTakerDetail> findAllByIpdDetailId(String ipdId);

    @Modifying
    @Query("update IpdCareTakerDetail b set b.status=false where b.id=:id")
    void updateCareTakerStatus(@Param(value = "id") String id);



}
