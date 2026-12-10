package com.azentio.screening.domain;

import java.util.List;

public record BatchResponse(int total, int blocked, int review, int clear, List<ScreenResponse> results) {
}
