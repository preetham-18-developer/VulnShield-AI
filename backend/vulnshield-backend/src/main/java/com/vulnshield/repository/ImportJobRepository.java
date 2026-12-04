package com.vulnshield.repository;

import com.vulnshield.entity.ImportJob;
import com.vulnshield.entity.ImportSource;
import com.vulnshield.entity.ImportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportJobRepository extends JpaRepository<ImportJob, Long> {

    List<ImportJob> findByStatusOrderByIdDesc(ImportStatus status);

    List<ImportJob> findBySourceOrderByIdDesc(ImportSource source);
}
