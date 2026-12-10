
package com.azentio.screening;

import com.azentio.screening.config.DataLoader;
import com.azentio.screening.config.ScreeningProperties;
import com.azentio.screening.domain.*;
import com.azentio.screening.service.MatchExplainer;
import com.azentio.screening.service.NameMatcher;
import com.azentio.screening.service.ScreeningService;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScreeningServiceTest {

    @Test
    void selectsLexicographicallySmallestEntryIdWhenScoresTie() {

        DataLoader dataLoader = mock(DataLoader.class);
        MatchExplainer explainer = mock(MatchExplainer.class);

        when(dataLoader.entries()).thenReturn(List.of(
                new SanctionsEntry("Z9", "ALPHA BETA", ListType.SANCTIONS),
                new SanctionsEntry("A1", "ALPHA BETA", ListType.SANCTIONS)
        ));

        ScreeningProperties properties = new ScreeningProperties();
        NameMatcher matcher = new NameMatcher(properties);

        ScreeningService service = new ScreeningService(
                dataLoader, matcher, properties, explainer
        );

        ScreenRequest request = new ScreenRequest(
                "ALPHA BETA",
                "PAY-TIE-001",
                null
        );

        ScreenResponse response = service.screen(request);

        assertEquals(Decision.BLOCK, response.decision());
        assertEquals(1.0, response.score());
        assertEquals("A1", response.matchedEntryId());
    }
}
