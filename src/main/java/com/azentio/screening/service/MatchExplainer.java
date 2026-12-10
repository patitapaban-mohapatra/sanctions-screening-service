package com.azentio.screening.service;

import com.azentio.screening.domain.ScreenResponse;

public interface MatchExplainer {
    String explain(ScreenResponse result);
}
