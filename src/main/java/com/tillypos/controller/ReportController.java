package com.tillypos.controller;

import com.tillypos.model.dto.DailyReportResponse;
import com.tillypos.service.SaleService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;

@Controller
public class ReportController {

    private final SaleService saleService;

    public ReportController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping(value = "/reports/daily", produces = "application/json")
    @ResponseBody
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<DailyReportResponse> dailyReportJson(
            @RequestParam(required = false) String date) {
        LocalDate parsedDate = parseDate(date);
        DailyReportResponse report = saleService.generateDailyReport(parsedDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping(value = "/reports/daily", produces = "text/html")
    @PreAuthorize("hasRole('OWNER')")
    public String dailyReportHtml(@RequestParam(required = false) String date,
                                  Model model) {
        LocalDate parsedDate = parseDate(date);
        DailyReportResponse report = saleService.generateDailyReport(parsedDate);
        model.addAttribute("report", report);
        return "reports/daily";
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return LocalDate.now();
        }
        return LocalDate.parse(date);
    }
}
