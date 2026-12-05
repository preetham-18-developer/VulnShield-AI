package com.vulnshield.controller;

import com.vulnshield.dto.request.VerificationRequest;
import com.vulnshield.entity.VerificationRecord;
import com.vulnshield.service.VerificationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/verification")
public class VerificationController {
    private final VerificationService verificationService;
    public VerificationController(VerificationService verificationService) { this.verificationService = verificationService; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public VerificationRecord submit(@RequestBody VerificationRequest request) { return verificationService.submit(request); }
    @GetMapping("/tasks/{taskId}") public List<VerificationRecord> getByTask(@PathVariable Long taskId) {
        return verificationService.getByTask(taskId);
    }
}
