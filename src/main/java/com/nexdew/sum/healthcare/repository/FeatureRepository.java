package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Features;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeatureRepository extends JpaRepository<Features,String> {

    List<Features> findByModuleModuleId(String moduleId);
    List<Features> findByModuleModuleIdAndStatus(String moduleId,boolean status);
    List<Features> findByModuleModuleIdIn(List<String> modulesIds);

}
