package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdAgainstBillReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IpdBillRepository  extends JpaRepository<IpdAgainstBillReceipt,String> {
    Optional<IpdAgainstBillReceipt> findByIpDetailId(String ipdId);


}
