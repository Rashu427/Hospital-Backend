package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdAdvance;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IpdAdvanceRepository extends BaseRepository<IpdAdvance, UUID> {
    List<IpdAdvance> findAllByIpdDetailAndStatus(IpdDetail ipd, boolean status);

    @Query("Select SUM(a.amount) from IpdAdvance a where status=true and a.ipdDetail.id=:ipdId")
    Double getSumOfAdvanceByIpdId(@Param("ipdId") String ipdId);
}
