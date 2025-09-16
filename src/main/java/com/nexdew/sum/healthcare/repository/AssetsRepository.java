package com.nexdew.sum.healthcare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.Assets;

@Repository
public interface AssetsRepository extends JpaRepository<Assets, String> {

}
