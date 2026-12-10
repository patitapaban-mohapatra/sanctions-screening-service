package com.azentio.screening;

import com.azentio.screening.domain.*;
import com.azentio.screening.service.ScreeningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {"screening.thresholds.block=0.95", "screening.thresholds.review=0.70"})
class ThresholdOverrideTest {
    @Autowired
    ScreeningService service;

    @Test
    void configurableBlockThresholdCanMoveMatchToReview() {
        ScreenResponse r = service.screen(new ScreenRequest("VLADIMIR IVANOX", "THRESH-1", null));
        assertTrue(r.score() >= 0.90 && r.score() < 0.95);
        assertEquals(Decision.REVIEW, r.decision());
    }
}
