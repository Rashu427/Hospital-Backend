package com.nexdew.sum.healthcare.repository.impl;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.OrderItem;
import com.nexdew.sum.healthcare.model.request.OpdReportRequest;
import com.nexdew.sum.healthcare.repository.TransactionRepositoryCustom;
import com.nexdew.sum.healthcare.util.DateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.Date;
import java.util.List;

@Repository
public class TransactionRepositoryCustomImpl implements TransactionRepositoryCustom {

    @PersistenceContext
    EntityManager entityManager;

    @Autowired
    private DateService dateService;
    @Override
    public List<OrderItem> getAllTransactionsByDate(OpdReportRequest specification) {
        String whereClause = " WHERE (1=1)";
        String query = "SELECT t FROM OrderItem t ";
        String orderBy = " ORDER BY t.createdDate DESC";

        if(!ObjectUtils.isEmpty(specification.getFromDate())){
            whereClause += " AND t.createdDate BETWEEN :fromDate AND :toDate";
        }

        if(!ObjectUtils.isEmpty(specification.getServicesType()) && !specification.getServicesType().equals(PatientServiceType.ALL)){
            whereClause += " AND t.serviceType = :serviceType ";
        }

        whereClause += " AND t.status =true ";
        if(!ObjectUtils.isEmpty(specification.getHospitalId() )){
            query += " JOIN Order o ON t.order.id = o.id";
            whereClause += " AND o.hospital.id = :hospitalId";
        }

        if(!ObjectUtils.isEmpty(specification.getUserId())){
            whereClause += " AND o.userProfileId = :userId";
        }

          query += whereClause += orderBy;

        TypedQuery<OrderItem> typedQuery = entityManager.createQuery(query, OrderItem.class);

        if(!ObjectUtils.isEmpty(specification.getFromDate() ) ){
            typedQuery.setParameter("fromDate", dateService.atStartOfDay(specification.getFromDate()));
            typedQuery.setParameter("toDate", specification.getToDate()!=null ? specification.getToDate() : new Date());
        }

        if(!ObjectUtils.isEmpty(specification.getUserId())){
            typedQuery.setParameter("userId", specification.getUserId());
        }

       if(!ObjectUtils.isEmpty(specification.getServicesType()) && !specification.getServicesType().equals(PatientServiceType.ALL)){
            typedQuery.setParameter("serviceType", specification.getServicesType());
        }

        if(!ObjectUtils.isEmpty(specification.getHospitalId())){
            typedQuery.setParameter("hospitalId", specification.getHospitalId());
        }

        return typedQuery.getResultList();
    }
}
