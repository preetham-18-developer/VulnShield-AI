package com.vulnshield.util;

/**
 * Reserved software-version comparison utility.
 *
 * <p>No comparison behavior is implemented because the repository has no
 * established semantic-version or vendor-version contract. This class must not
 * assume SemVer, infer vulnerability status, or invent affected/fixed ranges.</p>
 *
 * <p>The approved future API should distinguish equal, older, newer, invalid,
 * and unsupported formats. It should compare numeric components independently,
 * define trailing-zero behavior, and only handle prereleases if the established
 * format supports them.</p>
 */
public final class VersionUtil {

    private VersionUtil() {
    }
}
