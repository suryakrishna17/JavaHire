package com.javahire.repository;

import com.javahire.domain.Company;
import com.javahire.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByOwner(User owner);
    Optional<Company> findByOwnerId(Long ownerId);
}
