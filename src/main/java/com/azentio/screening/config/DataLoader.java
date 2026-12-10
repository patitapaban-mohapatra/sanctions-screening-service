package com.azentio.screening.config;

import com.azentio.screening.domain.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class DataLoader {
    private final List<SanctionsEntry> entries;

    public DataLoader() throws IOException {
        List<SanctionsEntry> loaded = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new ClassPathResource("data/sanctions.csv").getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = r.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (line.isBlank()) continue;
                String[] p = line.split(",", -1);
                if (p.length != 3) throw new IllegalStateException("Invalid sanctions CSV row: " + line);
                loaded.add(new SanctionsEntry(p[0].trim(), p[1].trim(), ListType.valueOf(p[2].trim())));
            }
        }
        if (loaded.size() < 40) throw new IllegalStateException("sanctions.csv must contain at least 40 entries");
        entries = List.copyOf(loaded);
    }

    public List<SanctionsEntry> entries() {
        return entries;
    }
}
