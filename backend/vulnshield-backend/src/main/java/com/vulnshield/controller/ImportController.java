package com.vulnshield.controller;

import com.vulnshield.dto.response.ImportJobResponse;
import com.vulnshield.entity.ImportSource;
import com.vulnshield.service.CsvImportService;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/imports")
public class ImportController {
    private final CsvImportService csvImportService;
    public ImportController(CsvImportService csvImportService) { this.csvImportService = csvImportService; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ImportJobResponse createImportJob(@RequestParam ImportSource source,
                                             @RequestPart("file") MultipartFile file,
                                             @RequestParam(defaultValue = "false") boolean validateOnly) {
        return csvImportService.createImportJob(source, file, validateOnly);
    }
    @GetMapping("/{jobId}") public ImportJobResponse getJob(@PathVariable Long jobId) {
        return csvImportService.getJob(jobId);
    }
}
