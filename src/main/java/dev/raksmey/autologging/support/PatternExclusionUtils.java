package dev.raksmey.autologging.support;

import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;

import java.util.Arrays;

public class PatternExclusionUtils {
    private static final PathMatcher pathMatcher = new AntPathMatcher();

    public static boolean isExcluded(String path, String[] excludePatterns) {
        if (excludePatterns == null || excludePatterns.length == 0) {
            return false;
        }

        return Arrays.stream(excludePatterns)
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}