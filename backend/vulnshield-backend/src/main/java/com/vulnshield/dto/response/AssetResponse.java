package com.vulnshield.dto.response;

import com.vulnshield.entity.AssetCriticality;

/** API representation of an organization's asset. */
public record AssetResponse(
        Long id,
        String assetTag,
        String assetName,
        String hostname,
        String vendor,
        String product,
        String version,
        AssetCriticality criticality,
        boolean internetExposed,
        String environment,
        String ownerTeam,
        String assetStatus,
        Long businessServiceId,
        String businessServiceName
) {
}
