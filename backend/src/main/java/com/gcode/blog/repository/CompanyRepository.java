package com.gcode.blog.repository;

import com.gcode.blog.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByName(String name);

    @Query("SELECT c FROM Company c WHERE :keyword IS NULL " +
            "OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.aliases) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.industry) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Company> search(@Param("keyword") String keyword, Pageable pageable);
}
