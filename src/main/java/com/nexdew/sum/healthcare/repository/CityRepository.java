package com.nexdew.sum.healthcare.repository;


import com.nexdew.sum.healthcare.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CityRepository extends BaseRepository<City,Long> {

    @Query("select c from City c where c.stateId = ?1")
    List<City> findAllCityOfAState(Long stateId);
   

    Optional<City> findByPincode(String pincode);
}
