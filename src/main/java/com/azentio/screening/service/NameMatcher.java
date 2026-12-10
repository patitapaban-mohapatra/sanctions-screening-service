package com.azentio.screening.service;

import com.azentio.screening.config.ScreeningProperties;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class NameMatcher {
    private final Set<String> suffixes;

    public NameMatcher(ScreeningProperties properties) {
        this.suffixes = properties.getSuffixes()
                .stream()
                .filter(Objects::nonNull)
                .map(s -> s.toUpperCase(Locale.ROOT).trim())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    public String normalise(String raw) {
        if (raw == null) return "";
        String s = raw.toUpperCase(Locale.ROOT).trim().replaceAll("[.,\\-'`]", " ").replaceAll("\\s+", " ").trim();
        List<String> tokens = new ArrayList<>(Arrays.asList(s.split(" ")));
        while (!tokens.isEmpty() && suffixes.contains(tokens.get(tokens.size() - 1))) tokens.remove(tokens.size() - 1);
        return String.join(" ", tokens).replaceAll("\\s+", " ").trim();
    }

    public double score(String a, String b) {
        if (a.equals(b)) return 1.0;
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        int d = levenshtein(a, b);
        return Math.round((1.0 - (double) d / Math.max(a.length(), b.length())) * 100.0) / 100.0;
    }

    private int levenshtein(String a, String b) {
        int[] prev = new int[b.length() + 1], cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++)
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[b.length()];
    }
}
