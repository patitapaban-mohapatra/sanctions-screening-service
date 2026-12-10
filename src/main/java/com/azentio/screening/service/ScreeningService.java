package com.azentio.screening.service;

import com.azentio.screening.config.DataLoader;
import com.azentio.screening.config.ScreeningProperties;
import com.azentio.screening.domain.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ScreeningService {
    private final DataLoader data;
    private final NameMatcher matcher;
    private final ScreeningProperties props;
    private final MatchExplainer explainer;
    private final List<AuditRecord> audit = new CopyOnWriteArrayList<>();

    public ScreeningService(DataLoader d, NameMatcher m, ScreeningProperties p, MatchExplainer e) {
        data = d;
        matcher = m;
        props = p;
        explainer = e;
    }

    public String normalise(String s) {
        return matcher.normalise(s);
    }

    public ScreenResponse screen(ScreenRequest req) {
        String normalized = matcher.normalise(req.counterpartyName());
        Set<ListType> filter = req.listTypes() == null || req.listTypes().isEmpty() ? EnumSet.allOf(ListType.class) : EnumSet.copyOf(req.listTypes());
        SanctionsEntry best = null;
        double bestScore = -1;
        for (SanctionsEntry entry : data.entries()) {
            if (!filter.contains(entry.listType())) continue;
            double score = matcher.score(normalized, matcher.normalise(entry.name()));
            if (score > bestScore || (Double.compare(score, bestScore) == 0 && (best == null || entry.entryId().compareTo(best.entryId()) < 0))) {
                best = entry;
                bestScore = score;
            }
        }
        double score = Math.max(0, bestScore);
        Decision decision = score >= props.getThresholds().getBlock() ? Decision.BLOCK : score >= props.getThresholds().getReview() ? Decision.REVIEW : Decision.CLEAR;
        String id = decision == Decision.CLEAR ? null : best.entryId(), name = decision == Decision.CLEAR ? null : best.name();
        String reason = decision == Decision.CLEAR ? "No sufficiently similar list entry found" : decision + " because best normalised-name similarity is " + String.format(Locale.ROOT, "%.2f", score) + " against " + best.entryId();
        ScreenResponse result = new ScreenResponse(req.paymentId(), decision, score, id, name, reason);
        audit.add(new AuditRecord(req.paymentId(), req.counterpartyName(), normalized, decision, score, id, Instant.now()));
        if (props.getExplainer().isEnabled())
            result = new ScreenResponse(result.paymentId(), result.decision(), result.score(), result.matchedEntryId(), result.matchedName(), result.reason(), explainer.explain(result));
        return result;
    }

    public List<AuditRecord> audit(String paymentId) {
        return audit.stream().filter(a -> paymentId == null || paymentId.equals(a.paymentId())).toList();
    }

    public BatchResponse batch(List<ScreenRequest> requests) {
        int b = 0, r = 0, c = 0;
        List<ScreenResponse> results = new ArrayList<>();
        for (ScreenRequest req : requests) {
            ScreenResponse x = screen(req);
            results.add(x);
            switch (x.decision()) {
                case BLOCK -> b++;
                case REVIEW -> r++;
                case CLEAR -> c++;
            }
        }
        return new BatchResponse(results.size(), b, r, c, results);
    }
}
