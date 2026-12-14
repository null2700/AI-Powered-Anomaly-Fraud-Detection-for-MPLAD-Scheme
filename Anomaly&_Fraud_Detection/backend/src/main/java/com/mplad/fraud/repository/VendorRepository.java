package com.mplad.fraud.repository;

import com.mplad.fraud.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
    Optional<Vendor> findByGstNumberIgnoreCase(String gstNumber);
}
