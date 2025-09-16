package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;


import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StateRepository extends BaseRepository<State,Long> {
    List<State> findByCountryId(String countryId);
    List<State> findByStatus(boolean status);

}
