package com.vulnshield.service;

import com.vulnshield.entity.CpeMatch;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VersionMatchingService {
    private static final Pattern VERSION_TOKEN = Pattern.compile("[0-9]+|[A-Za-z]+");

    /** Returns true when an installed version satisfies the CPE exact version or version bounds. */
    public boolean isAffectedVersion(CpeMatch match, String installedVersion) {
        if (match == null || installedVersion == null || installedVersion.isBlank()) return false;
        String exact = match.getVersion();
        boolean hasRange = hasText(match.getVersionStartIncluding()) || hasText(match.getVersionStartExcluding())
                || hasText(match.getVersionEndIncluding()) || hasText(match.getVersionEndExcluding());

        if (hasRange) {
            if (hasText(match.getVersionStartIncluding())
                    && compare(installedVersion, match.getVersionStartIncluding()) < 0) return false;
            if (hasText(match.getVersionStartExcluding())
                    && compare(installedVersion, match.getVersionStartExcluding()) <= 0) return false;
            if (hasText(match.getVersionEndIncluding())
                    && compare(installedVersion, match.getVersionEndIncluding()) > 0) return false;
            if (hasText(match.getVersionEndExcluding())
                    && compare(installedVersion, match.getVersionEndExcluding()) >= 0) return false;
            return true;
        }

        if (!hasText(exact) || "*".equals(exact) || "-".equals(exact)) return true;
        return compare(installedVersion, exact) == 0;
    }

    private int compare(String left, String right) {
        List<String> a = tokens(left);
        List<String> b = tokens(right);
        if (a.isEmpty() || b.isEmpty()) return left.compareToIgnoreCase(right);
        int size = Math.max(a.size(), b.size());
        for (int i = 0; i < size; i++) {
            if (i >= a.size()) return trailingZeroOrLess(a, i, size) ? 0 : -1;
            if (i >= b.size()) return trailingZeroOrLess(b, i, size) ? 0 : 1;
            String x = a.get(i), y = b.get(i);
            int result;
            if (isDigits(x) && isDigits(y)) {
                result = new BigInteger(x).compareTo(new BigInteger(y));
            } else if (isDigits(x) != isDigits(y)) {
                result = isDigits(x) ? 1 : -1;
            } else {
                result = x.compareToIgnoreCase(y);
            }
            if (result != 0) return result;
        }
        return 0;
    }

    private boolean trailingZeroOrLess(List<String> tokens, int start, int end) {
        for (int i = start; i < end; i++) {
            if (isDigits(tokens.get(i)) && new BigInteger(tokens.get(i)).signum() == 0) continue;
            return false;
        }
        return true;
    }

    private List<String> tokens(String value) {
        Matcher matcher = VERSION_TOKEN.matcher(value);
        List<String> result = new ArrayList<>();
        while (matcher.find()) result.add(matcher.group());
        return result;
    }

    private boolean isDigits(String value) { return value.matches("[0-9]+"); }
    private boolean hasText(String value) { return value != null && !value.isBlank(); }
}
