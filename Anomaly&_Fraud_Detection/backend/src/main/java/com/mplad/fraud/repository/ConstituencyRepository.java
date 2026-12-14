package com.mplad.fraud.repository;

import com.mplad.fraud.entity.Constituency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConstituencyRepository extends JpaRepository<Constituency, Long> {
    Optional<Constituency> findByNameIgnoreCase(String name);
}
