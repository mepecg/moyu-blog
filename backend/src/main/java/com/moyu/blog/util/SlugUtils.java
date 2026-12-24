package com.moyu.blog.util;

import java.text.Normalizer;
import java.util.Locale;

public final class SlugUtils {

    private SlugUtils() {
    }

    /**
     * Keeps Unicode letters and digits, so Chinese titles also produce stable, readable slugs.
     */
    public static String slugify(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input.trim(), Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();
        boolean pendingDash = false;
        for (int i = 0; i < normalized.length(); i++) {
            char ch = normalized.charAt(i);
            if (Character.isLetterOrDigit(ch)) {
                if (pendingDash && builder.length() > 0) {
                    builder.append('-');
                }
                builder.append(ch);
                pendingDash = false;
            } else if (Character.isWhitespace(ch) || ch == '-' || ch == '_') {
                pendingDash = true;
            }
        }
        String result = builder.toString();
        return result.length() > 120 ? result.substring(0, 120) : result;
    }

    public static String uniqueSlug(String base, java.util.function.Predicate<String> alreadyExists) {
        String root = base == null || base.isBlank() ? "item" : base;
        String candidate = root;
        int suffix = 2;
        while (alreadyExists.test(candidate)) {
            candidate = root + "-" + suffix;
            suffix++;
        }
        return candidate;
    }
}
