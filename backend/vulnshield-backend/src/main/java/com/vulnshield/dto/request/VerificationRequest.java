package com.vulnshield.dto.request;

import com.vulnshield.entity.VerificationResult;

/** Evidence submitted after a remediation action has been applied. */
public record VerificationRequest(
        Long remediationTaskId,
        Long findingId,
        VerificationResult result,
        String evidenceReference,
        String verificationNotes,
        String verifiedBy
) {
}
