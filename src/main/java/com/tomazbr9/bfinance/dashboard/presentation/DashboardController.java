package com.tomazbr9.bfinance.dashboard.presentation;

import com.tomazbr9.bfinance.dashboard.application.DashboardResponse;
import com.tomazbr9.bfinance.dashboard.application.GetDashboardUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final GetDashboardUseCase getDashboardUseCase;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @RequestParam(required = false) LocalDate date
    ) {
        LocalDate referenceDate = date != null ? date : LocalDate.now();

        return ResponseEntity.ok(getDashboardUseCase.execute(referenceDate));
    }
}
