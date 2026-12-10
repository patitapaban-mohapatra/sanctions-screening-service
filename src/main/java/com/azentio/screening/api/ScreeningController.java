package com.azentio.screening.api;

import com.azentio.screening.domain.*;
import com.azentio.screening.service.ScreeningService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class ScreeningController {
    private final ScreeningService service;

    public ScreeningController(ScreeningService s) {
        service = s;
    }

    @PostMapping("/screen")
    public ScreenResponse screen(@Valid @RequestBody ScreenRequest request) {
        return service.screen(request);
    }

    @PostMapping("/screen/batch")
    public BatchResponse batch(@RequestBody List<@Valid ScreenRequest> requests) {
        if (requests == null || requests.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Batch must contain at least one item");
        if (requests.size() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Batch may contain at most 100 items");
        for (int i = 0; i < requests.size(); i++) {
            ScreenRequest r = requests.get(i);
            if (r == null || r.counterpartyName() == null || r.counterpartyName().isBlank() || r.paymentId() == null || r.paymentId().isBlank())
                throw new BatchValidationException("Invalid item at index " + i + ": counterpartyName and paymentId are required");
            if (r.listTypes() != null) for (ListType t : r.listTypes())
                if (t == null) throw new BatchValidationException("Invalid listTypes at index " + i);
        }
        return service.batch(requests);
    }

    @GetMapping("/audit")
    public List<AuditRecord> audit(@RequestParam(required = false) String paymentId) {
        return service.audit(paymentId);
    }
}
