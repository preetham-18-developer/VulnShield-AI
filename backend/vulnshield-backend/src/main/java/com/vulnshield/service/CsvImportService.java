package com.vulnshield.service;

import com.vulnshield.dto.response.ImportJobResponse;
import com.vulnshield.entity.ImportJob;
import com.vulnshield.entity.ImportSource;
import com.vulnshield.entity.ImportStatus;
import com.vulnshield.repository.ImportJobRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
@Transactional
public class CsvImportService {
    private final ImportJobRepository importJobRepository;

    public CsvImportService(ImportJobRepository importJobRepository) {
        this.importJobRepository = importJobRepository;
    }

    /** Creates an import-job record. CSV parsing and batch persistence are a separate implementation step. */
    public ImportJobResponse createImportJob(ImportSource source, MultipartFile file, boolean validateOnly) {
        if (source == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Import source is required");
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV file is required");
        String filename = file.getOriginalFilename() == null ? "upload.csv" : file.getOriginalFilename();
        if (!filename.toLowerCase().endsWith(".csv")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only CSV files are accepted");
        }

        ImportJob job = new ImportJob();
        job.setSource(source);
        job.setFileName(filename);
        job.setStatus(ImportStatus.QUEUED);
        job.setStartedAt(Instant.now());
        job.setErrorSummary(validateOnly
                ? "Queued for validation. CSV parsing is not connected yet."
                : "Queued for import. CSV parsing and batch persistence are not connected yet.");
        return toResponse(importJobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public ImportJobResponse getJob(Long id) {
        ImportJob job = importJobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Import job not found: " + id));
        return toResponse(job);
    }

    private ImportJobResponse toResponse(ImportJob job) {
        return new ImportJobResponse(job.getId(), job.getSource(), job.getFileName(), job.getStatus(),
                job.getTotalRecords(), job.getProcessedRecords(), job.getSuccessfulRecords(),
                job.getFailedRecords(), job.getErrorSummary(), job.getStartedAt(), job.getCompletedAt());
    }
}
