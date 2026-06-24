package com.tillypos.controller;

import com.tillypos.model.User;
import com.tillypos.model.dto.CartResponse;
import com.tillypos.model.dto.CartUpdateRequest;
import com.tillypos.model.dto.PaymentRequest;
import com.tillypos.model.dto.RefundRequest;
import com.tillypos.model.dto.SaleResponse;
import com.tillypos.service.SaleService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping("/cart/calculate")
    public ResponseEntity<CartResponse> calculateCart(@RequestBody @Valid CartUpdateRequest request) {
        return ResponseEntity.ok(saleService.calculateCart(request));
    }

    @PostMapping("")
    public ResponseEntity<SaleResponse> createSale(@RequestBody @Valid CartUpdateRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        Long cashierId = user.getId();
        SaleResponse response = saleService.createSale(request, cashierId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<SaleResponse> completeSale(@PathVariable Long id,
                                                     @RequestBody @Valid PaymentRequest paymentRequest) {
        return ResponseEntity.ok(saleService.completeSale(id, paymentRequest));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<SaleResponse> refundSale(@PathVariable Long id,
                                                   @RequestBody @Valid RefundRequest request) {
        return ResponseEntity.ok(saleService.refundSale(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponse> getSale(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.getSale(id));
    }
}
