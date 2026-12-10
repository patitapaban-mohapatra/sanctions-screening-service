package com.azentio.screening.service;

import com.azentio.screening.domain.ScreenResponse;
import org.springframework.stereotype.Component;

@Component
public class FakeMatchExplainer implements MatchExplainer {
    public String explain(ScreenResponse r) {
        return "Deterministic name similarity produced score " + String.format(java.util.Locale.ROOT, "%.2f", r.score()) + " and decision " + r.decision() + ".";
    }
}
