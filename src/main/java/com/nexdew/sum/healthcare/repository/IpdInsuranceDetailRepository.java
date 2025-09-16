package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdInsuranceDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IpdInsuranceDetailRepository extends BaseRepository<IpdInsuranceDetail, String> {

    Optional<IpdInsuranceDetail> findByIpdDetailIdAndStatus(String ipdId, boolean status);
}
