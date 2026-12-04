package com.vulnshield.dto.request;

import com.vulnshield.entity.AssetCriticality;

/** Request payload used to create or update an organization asset. */
public record AssetRequest(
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
        Long businessServiceId
) {
}
