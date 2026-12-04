package com.tomazbr9.bfinance.investments.presentation;

import com.tomazbr9.bfinance.investments.application.InvestmentMovementResponse;
import com.tomazbr9.bfinance.investments.application.InvestmentResponse;
import com.tomazbr9.bfinance.investments.application.InvestmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/investments")
@RequiredArgsConstructor
public class InvestmentController {

    private final InvestmentService service;

    @PostMapping
    public ResponseEntity<InvestmentResponse> create(
            @RequestBody @Valid CreateInvestmentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request.name(), request.initialAmount()));
    }

    @GetMapping
    public ResponseEntity<List<InvestmentResponse>> list(
            @RequestParam(required = false) LocalDate date
    ) {
        return ResponseEntity.ok(service.list(referenceDate(date)));
    }

    @GetMapping("/{investmentId}")
    public ResponseEntity<InvestmentResponse> get(
            @PathVariable UUID investmentId,
            @RequestParam(required = false) LocalDate date
    ) {
        return ResponseEntity.ok(service.get(investmentId, referenceDate(date)));
    }

    @GetMapping("/{investmentId}/movements")
    public ResponseEntity<List<InvestmentMovementResponse>> movements(
            @PathVariable UUID investmentId
    ) {
        return ResponseEntity.ok(service.movements(investmentId));
    }

    @PostMapping("/{investmentId}/movements")
    public ResponseEntity<InvestmentMovementResponse> registerMovement(
            @PathVariable UUID investmentId,
            @RequestBody @Valid CreateInvestmentMovementRequest request
    ) {
        var response = service.registerMovement(
                investmentId,
                request.accountId(),
                request.type(),
                request.amount(),
                request.date()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private LocalDate referenceDate(LocalDate date) {
        return date == null ? LocalDate.now() : date;
    }
}
