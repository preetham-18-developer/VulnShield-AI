package com.vulnshield.repository;

import com.vulnshield.entity.BusinessService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusinessServiceRepository extends JpaRepository<BusinessService, Long> {

    Optional<BusinessService> findByServiceNameIgnoreCase(String serviceName);

    boolean existsByServiceNameIgnoreCase(String serviceName);
}
