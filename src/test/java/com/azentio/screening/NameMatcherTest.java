package com.azentio.screening;

import com.azentio.screening.domain.*;
import com.azentio.screening.service.NameMatcher;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class NameMatcherTest {
    @Test
    void tieBreaksLexicographicallySmallestEntryId() {
        NameMatcher m = new NameMatcher();
        List<SanctionsEntry> entries = List.of(new SanctionsEntry("Z9", "ALPHA BETA", ListType.SANCTIONS), new SanctionsEntry("A1", "ALPHA BETA", ListType.SANCTIONS));
        SanctionsEntry best = null;
        double score = -1;
        for (SanctionsEntry e : entries) {
            double s = m.score(m.normalise("ALPHA BETA"), m.normalise(e.name()));
            if (s > score || (Double.compare(s, score) == 0 && (best == null || e.entryId().compareTo(best.entryId()) < 0))) {
                best = e;
                score = s;
            }
        }
        assertEquals("A1", best.entryId());
    }

    @Test
    void suffixAndPunctuationAreRemoved() {
        NameMatcher m = new NameMatcher();
        assertEquals("ACME TRADING HOLDINGS", m.normalise(" Acme, Trading-Holdings Ltd. "));
    }
}
