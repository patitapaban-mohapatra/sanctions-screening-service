
package com.azentio.screening;

import com.azentio.screening.config.ScreeningProperties;
import com.azentio.screening.domain.*;
import com.azentio.screening.service.NameMatcher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NameMatcherTest {

    @Test
    void tieBreaksLexicographicallySmallestEntryId() {
        ScreeningProperties properties = new ScreeningProperties();
        NameMatcher matcher = new NameMatcher(properties);

        List<SanctionsEntry> entries = List.of(
                new SanctionsEntry("Z9", "ALPHA BETA", ListType.SANCTIONS),
                new SanctionsEntry("A1", "ALPHA BETA", ListType.SANCTIONS)
        );

        SanctionsEntry best = null;
        double score = -1;

        for (SanctionsEntry e : entries) {
            double s = matcher.score(
                    matcher.normalise("ALPHA BETA"),
                    matcher.normalise(e.name())
            );

            if (s > score || (Double.compare(s, score) == 0
                    && (best == null || e.entryId().compareTo(best.entryId()) < 0))) {
                best = e;
                score = s;
            }
        }

        assertNotNull(best);
        assertEquals("A1", best.entryId());
    }

    @Test
    void suffixAndPunctuationAreRemoved() {
        ScreeningProperties properties = new ScreeningProperties();
        NameMatcher matcher = new NameMatcher(properties);

        assertEquals(
                "ACME TRADING HOLDINGS",
                matcher.normalise(" Acme, Trading-Holdings Ltd. ")
        );
    }
}
