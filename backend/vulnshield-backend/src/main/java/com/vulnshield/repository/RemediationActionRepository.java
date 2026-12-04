package com.vulnshield.repository;

import com.vulnshield.entity.RemediationAction;
import com.vulnshield.entity.RemediationActionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RemediationActionRepository extends JpaRepository<RemediationAction, Long> {

    Optional<RemediationAction> findByActionCode(String actionCode);

    boolean existsByActionCode(String actionCode);

    List<RemediationAction> findByActionType(RemediationActionType actionType);

    List<RemediationAction> findByVendorIgnoreCaseAndProductIgnoreCase(String vendor, String product);
}
