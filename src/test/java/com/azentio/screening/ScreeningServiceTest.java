
package com.azentio.screening;

import com.azentio.screening.config.DataLoader;
import com.azentio.screening.config.ScreeningProperties;
import com.azentio.screening.domain.*;
import com.azentio.screening.service.FakeMatchExplainer;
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

    @Test
    void explanationIsNullWhenExplainerIsDisabled() {

        DataLoader dataLoader = mock(DataLoader.class);
        MatchExplainer explainer = mock(MatchExplainer.class);

        when(dataLoader.entries()).thenReturn(List.of(
                new SanctionsEntry("S001", "IVAN PETROV SOKOLOV", ListType.SANCTIONS)
        ));

        ScreeningProperties properties = new ScreeningProperties();
        properties.getExplainer().setEnabled(false);

        NameMatcher matcher = new NameMatcher(properties);

        ScreeningService service = new ScreeningService(
                dataLoader, matcher, properties, explainer
        );

        ScreenResponse response = service.screen(
                new ScreenRequest("IVAN PETROV SOKOLOV", "PAY-T3-001", null)
        );

        assertEquals(Decision.BLOCK, response.decision());
        assertNull(response.explanation());
        verifyNoInteractions(explainer);
    }

    @Test
    void fakeExplainerAddsExplanationWithoutChangingScreeningResult() {

        DataLoader dataLoader = mock(DataLoader.class);

        when(dataLoader.entries()).thenReturn(List.of(
                new SanctionsEntry("S001", "IVAN PETROV SOKOLOV", ListType.SANCTIONS)
        ));

        // First run: explanation disabled
        ScreeningProperties disabledProperties = new ScreeningProperties();
        disabledProperties.getExplainer().setEnabled(false);

        ScreeningService disabledService = new ScreeningService(
                dataLoader,
                new NameMatcher(disabledProperties),
                disabledProperties,
                new FakeMatchExplainer()
        );

        ScreenResponse withoutExplanation = disabledService.screen(
                new ScreenRequest("IVAN PETROV SOKOLOV", "PAY-T3-002", null)
        );

        // Second run: explanation enabled
        ScreeningProperties enabledProperties = new ScreeningProperties();
        enabledProperties.getExplainer().setEnabled(true);

        FakeMatchExplainer fakeExplainer = spy(new FakeMatchExplainer());

        ScreeningService enabledService = new ScreeningService(
                dataLoader,
                new NameMatcher(enabledProperties),
                enabledProperties,
                fakeExplainer
        );

        ScreenResponse withExplanation = enabledService.screen(
                new ScreenRequest("IVAN PETROV SOKOLOV", "PAY-T3-003", null)
        );

        // Explanation must not change the screening decision
        assertEquals(withoutExplanation.decision(), withExplanation.decision());
        assertEquals(withoutExplanation.score(), withExplanation.score());
        assertEquals(withoutExplanation.matchedEntryId(), withExplanation.matchedEntryId());

        // Fake explanation must be present and non-empty
        assertNotNull(withExplanation.explanation());
        assertFalse(withExplanation.explanation().isBlank());

        // Confirm the fake explainer was actually invoked
        verify(fakeExplainer, times(1)).explain(any(ScreenResponse.class));
    }
}
