package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Expense;
import com.nexdew.sum.healthcare.model.dto.AmountCountDto;
import com.nexdew.sum.healthcare.model.dto.ExpenseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface ExpenseRepository extends PagingAndSortingRepository<Expense, String> {

    @Query(value = "Select new com.nexdew.sum.healthcare.model.dto.ExpenseDTO(e) from Expense e where e.hospital.id=:hospitalId " +
            "and (COALESCE(:approvedBy) is null or e.approvedBy.id=:approvedBy) " +
            "and (COALESCE(:startDate) is null or COALESCE(:endDate) is null or e.createdDate BETWEEN cast(cast(:startDate as text) as timestamp) AND cast(cast(:endDate as text) as timestamp))" +
            "and e.status=true"
    )
    Page<ExpenseDTO> findExpense(
            @Param("hospitalId") String hospitalId,
            @Param("approvedBy") String approvedBy,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable
    );

    @Modifying
    @Query("update Expense e set e.status=false where e.id=:expenseId")
    void deleteExpense(@Param("expenseId") String expenseId);
    @Query("select new com.nexdew.sum.healthcare.model.dto.AmountCountDto(count(*),sum(o.amount)) from Expense  o where  (COALESCE(:hospitalId) is null or o.hospital.id=:hospitalId) and  o.createdDate between :startDate and :endDate  ")
    AmountCountDto getExpenseCountAndAmount(@Param("hospitalId") String hospitalId,@Param("startDate") Date startDate,@Param("endDate") Date endDate);
}
