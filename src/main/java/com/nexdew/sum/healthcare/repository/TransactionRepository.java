package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Transaction;
import com.nexdew.sum.healthcare.model.response.TransactionDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction,String>, TransactionRepositoryCustom  {


    @Query("select new com.nexdew.sum.healthcare.model.response.TransactionDto(t) from Transaction t where t.order.id=:orderId order by createdDate desc")
    List<TransactionDto> getAllTransactionOfOrder(@Param("orderId") String orderId);

    @Query("select new com.nexdew.sum.healthcare.model.response.TransactionDto(t) from Transaction t where t.order.id IN :orderIds order by createdDate desc")
    List<TransactionDto> getAllTransactionOfOrderIn(@Param("orderIds") List<String> orderId);

    @Query("select new com.nexdew.sum.healthcare.model.response.TransactionDto(t) from Transaction t where t.order.entityId=:entityId order by createdDate desc")
    List<TransactionDto> getAllTransactionOfEntity(@Param("entityId") String entityId);
    Optional<List<Transaction>> findByOrderId(String orderId);
}
