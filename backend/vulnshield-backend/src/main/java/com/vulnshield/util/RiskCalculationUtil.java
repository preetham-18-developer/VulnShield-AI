package com.vulnshield.util;

/**
 * Reserved deterministic risk-calculation utility.
 *
 * <p>No calculation algorithm or risk thresholds are implemented because the
 * repository contains no approved CVSS/EPSS/KEV formula or missing-value rules.
 * Implementing weights here would invent security business policy.</p>
 *
 * <p>The future contract must require the project-approved representation of
 * CVSS, EPSS, KEV, missing values, snapshot dates, and risk thresholds. It must
 * return deterministic, authoritative-preserving results and must not use AI.</p>
 */
public final class RiskCalculationUtil {

    private RiskCalculationUtil() {
    }
}
