package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByMobileNumberIgnoreCaseAndStatusTrue(String mobileNumber);
	boolean existsByMobileNumberIgnoreCase(String mobileNumber);

}
