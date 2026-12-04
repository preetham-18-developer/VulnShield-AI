package com.vulnshield.integration;

import com.vulnshield.client.ServiceNowClient;
import com.vulnshield.exception.IntegrationException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Orchestration layer for retry-safe ServiceNow synchronization.
 *
 * <p>This service prepares Table API records, calls the low-level client, captures
 * returned sys_id values, and converts integration failures into a local result.
 * A locally stored plan remains authoritative and record creation is never treated
 * as workflow approval or remediation completion.</p>
 */
@Service
public class ServiceNowService {

    private static final Logger log = LoggerFactory.getLogger(ServiceNowService.class);

    private final ServiceNowClient serviceNowClient;

    public ServiceNowService(ServiceNowClient serviceNowClient) {
        this.serviceNowClient = serviceNowClient;
    }

    /**
     * Creates or updates a ServiceNow record while preserving retry identity.
     *
     * @param request connection, table, record, and retry details
     * @return synchronization result with returned sys_id or a local not-synced status
     */
    public ServiceNowSyncResult synchronize(SyncRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("ServiceNow sync request is required.");
        }
        try {
            ServiceNowClient.ServiceNowRecordResponse response;
            if (request.existingSysId() != null && !request.existingSysId().isBlank()) {
                response = serviceNowClient.updateRecord(
                        request.baseUrl(), request.username(), request.password(),
                        request.tableName(), request.existingSysId(),
                        request.record(), request.correlationId());
                return ServiceNowSyncResult.synced(
                        response.sysId() != null ? response.sysId() : request.existingSysId(),
                        request.correlationId());
            }

            // No local sys_id means this is an initial retryable create. Callers should
            // persist the returned sys_id and reuse it on subsequent attempts.
            response = serviceNowClient.createRecord(
                    request.baseUrl(), request.username(), request.password(),
                    request.tableName(), request.record(), request.correlationId());
            if (response.sysId() == null || response.sysId().isBlank()) {
                throw new IntegrationException("ServiceNow create response did not include sys_id.");
            }
            return ServiceNowSyncResult.synced(response.sysId(), request.correlationId());
        } catch (IntegrationException exception) {
            log.warn("ServiceNow synchronization failed; preserving local plan and correlation {}.",
                    request.correlationId());
            return ServiceNowSyncResult.notSynced(
                    "ServiceNow synchronization failed.",
                    request.correlationId());
        } catch (IllegalArgumentException exception) {
            log.warn("ServiceNow synchronization request is invalid.");
            return ServiceNowSyncResult.notSynced(
                    "ServiceNow synchronization configuration is invalid.",
                    request.correlationId());
        }
    }

    public record SyncRequest(
            String baseUrl,
            String username,
            String password,
            String tableName,
            Map<String, Object> record,
            String correlationId,
            String existingSysId) {
    }

    public record ServiceNowSyncResult(
            SyncStatus status,
            String sysId,
            String correlationId,
            String message) {

        public static ServiceNowSyncResult synced(String sysId, String correlationId) {
            return new ServiceNowSyncResult(SyncStatus.SYNCED, sysId, correlationId,
                    "ServiceNow record was synchronized.");
        }

        public static ServiceNowSyncResult notSynced(String message, String correlationId) {
            return new ServiceNowSyncResult(SyncStatus.NOT_SYNCED, null, correlationId, message);
        }
    }

    public enum SyncStatus {
        SYNCED,
        NOT_SYNCED
    }
}
