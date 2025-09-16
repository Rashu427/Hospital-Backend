package com.nexdew.sum.healthcare.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface BaseRepository<T,K> extends JpaRepository<T, K> {

    <S extends T> S findByIdAndStatus(K id, boolean status);
    boolean existsById(K id);
    boolean existsByIdAndStatus(K id, boolean status);
    <S extends T> Page<S> findAllByStatus(Boolean status, Pageable page);
    <S extends T> List<S> findByStatus(Boolean status);
}
