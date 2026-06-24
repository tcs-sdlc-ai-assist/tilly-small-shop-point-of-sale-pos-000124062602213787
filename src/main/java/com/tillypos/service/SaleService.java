package com.tillypos.service;

import com.tillypos.exception.ConflictException;
import com.tillypos.exception.ResourceNotFoundException;
import com.tillypos.exception.ValidationException;
import com.tillypos.model.Payment;
import com.tillypos.model.Product;
import com.tillypos.model.Sale;
import com.tillypos.model.SaleItem;
import com.tillypos.model.dto.CartItemRequest;
import com.tillypos.model.dto.CartItemResponse;
import com.tillypos.model.dto.CartResponse;
import com.tillypos.model.dto.CartUpdateRequest;
import com.tillypos.model.dto.DailyReportResponse;
import com.tillypos.model.dto.PaymentRequest;
import com.tillypos.model.dto.PaymentResponse;
import com.tillypos.model.dto.RefundRequest;
import com.tillypos.model.dto.SaleItemResponse;
import com.tillypos.model.dto.SaleResponse;
import com.tillypos.model.enums.PaymentMethod;
import com.tillypos.model.enums.SaleStatus;
import com.tillypos.repository.PaymentRepository;
import com.tillypos.repository.ProductRepository;
import com.tillypos.repository.SaleItemRepository;
import com.tillypos.repository.SaleRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final double taxRate;

    public SaleService(SaleRepository saleRepository,
                       SaleItemRepository saleItemRepository,
                       PaymentRepository paymentRepository,
                       ProductRepository productRepository,
                       @Value("${tilly.tax-rate:0}") double taxRate) {
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.taxRate = taxRate;
    }

    @Transactional(readOnly = true)
    public CartResponse calculateCart(CartUpdateRequest request) {
        return buildCartResponse(request);
    }

    @Transactional
    public SaleResponse createSale(CartUpdateRequest request, Long cashierId) {
        List<CartItemDetail> details = resolveCartItems(request);

        int subtotalMinor = 0;
        for (CartItemDetail detail : details) {
            subtotalMinor += detail.lineTotalMinor;
        }

        int discountMinor = request.discountMinor() != null ? request.discountMinor() : 0;
        int taxMinor = (int) Math.round((subtotalMinor - discountMinor) * taxRate);
        int totalMinor = subtotalMinor - discountMinor + taxMinor;

        Sale sale = new Sale(null, cashierId, subtotalMinor, discountMinor, taxMinor,
                totalMinor, SaleStatus.PENDING, LocalDateTime.now(), new ArrayList<>(), new ArrayList<>());

        for (CartItemDetail detail : details) {
            SaleItem item = new SaleItem(null, sale, detail.product.getId(),
                    detail.product.getName(), detail.product.getPriceMinor(),
                    detail.qty, detail.lineTotalMinor);
            sale.getItems().add(item);
        }

        Sale saved = saleRepository.save(sale);
        return toSaleResponse(saved);
    }

    @Transactional
    public SaleResponse completeSale(Long saleId, PaymentRequest paymentRequest) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + saleId));

        if (sale.getStatus() != SaleStatus.PENDING) {
            throw new ConflictException("Sale is not in PENDING status");
        }

        PaymentMethod method = PaymentMethod.valueOf(paymentRequest.method().toUpperCase());

        if (paymentRequest.amountMinor() < sale.getTotalMinor()) {
            throw new ValidationException("Payment amount is less than sale total");
        }

        int changeMinor = paymentRequest.amountMinor() - sale.getTotalMinor();

        Payment payment = new Payment(null, sale, method, paymentRequest.amountMinor(), changeMinor);
        sale.getPayments().add(payment);
        sale.setStatus(SaleStatus.COMPLETED);

        for (SaleItem saleItem : sale.getItems()) {
            Product product = productRepository.findById(saleItem.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + saleItem.getProductId()));

            if (product.getStockQty() != null) {
                int newStock = product.getStockQty() - saleItem.getQty();
                if (newStock < 0) {
                    throw new ValidationException("Insufficient stock for product: " + product.getName());
                }
                product.setStockQty(newStock);
                productRepository.save(product);
            }
        }

        Sale saved = saleRepository.save(sale);
        return toSaleResponse(saved);
    }

    @Transactional
    public SaleResponse refundSale(Long saleId, RefundRequest request) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + saleId));

        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new ConflictException("Sale is not in COMPLETED status");
        }

        sale.setStatus(SaleStatus.REFUNDED);

        for (SaleItem saleItem : sale.getItems()) {
            Product product = productRepository.findById(saleItem.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + saleItem.getProductId()));

            if (product.getStockQty() != null) {
                product.setStockQty(product.getStockQty() + saleItem.getQty());
                productRepository.save(product);
            }
        }

        PaymentMethod originalMethod = PaymentMethod.CASH;
        if (!sale.getPayments().isEmpty()) {
            originalMethod = sale.getPayments().get(0).getMethod();
        }

        Payment refundPayment = new Payment(null, sale, originalMethod, sale.getTotalMinor(), 0);
        sale.getPayments().add(refundPayment);

        Sale saved = saleRepository.save(sale);
        return toSaleResponse(saved);
    }

    @Transactional
    public void voidSale(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + saleId));

        if (sale.getStatus() != SaleStatus.PENDING && sale.getStatus() != SaleStatus.COMPLETED) {
            throw new ConflictException("Sale can only be voided when PENDING or COMPLETED");
        }

        boolean wasCompleted = sale.getStatus() == SaleStatus.COMPLETED;

        if (wasCompleted) {
            LocalDate saleDate = sale.getCreatedAt().toLocalDate();
            if (!saleDate.equals(LocalDate.now())) {
                throw new ConflictException("Can only void same-day sales");
            }

            for (SaleItem saleItem : sale.getItems()) {
                Product product = productRepository.findById(saleItem.getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + saleItem.getProductId()));

                if (product.getStockQty() != null) {
                    product.setStockQty(product.getStockQty() + saleItem.getQty());
                    productRepository.save(product);
                }
            }
        }

        sale.setStatus(SaleStatus.VOIDED);
        saleRepository.save(sale);
    }

    @Transactional(readOnly = true)
    public SaleResponse getSale(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + saleId));
        return toSaleResponse(sale);
    }

    @Transactional(readOnly = true)
    public DailyReportResponse generateDailyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<Sale> sales = saleRepository.findByCreatedAtBetweenAndStatus(start, end, SaleStatus.COMPLETED);

        if (sales.isEmpty()) {
            throw new ResourceNotFoundException("No sales found for date: " + date);
        }

        List<Long> saleIds = sales.stream().map(Sale::getId).toList();
        List<Payment> payments = paymentRepository.findBySaleIdIn(saleIds);

        int totalSalesMinor = 0;
        int totalTaxMinor = 0;
        int discountsMinor = 0;

        for (Sale sale : sales) {
            totalSalesMinor += sale.getTotalMinor();
            totalTaxMinor += sale.getTaxMinor();
            discountsMinor += sale.getDiscountMinor();
        }

        Map<String, Integer> paymentBreakdown = new HashMap<>();
        for (Payment payment : payments) {
            String methodName = payment.getMethod().name();
            paymentBreakdown.merge(methodName, payment.getAmountMinor(), Integer::sum);
        }

        int transactionCount = sales.size();

        return new DailyReportResponse(date, totalSalesMinor, totalTaxMinor,
                discountsMinor, paymentBreakdown, transactionCount);
    }

    private CartResponse buildCartResponse(CartUpdateRequest request) {
        List<CartItemDetail> details = resolveCartItems(request);

        List<CartItemResponse> itemResponses = new ArrayList<>();
        int subtotalMinor = 0;

        for (CartItemDetail detail : details) {
            int itemDiscountMinor = detail.itemDiscountMinor;
            CartItemResponse itemResponse = new CartItemResponse(
                    detail.product.getId(),
                    detail.product.getName(),
                    detail.product.getPriceMinor(),
                    detail.qty,
                    itemDiscountMinor,
                    detail.lineTotalMinor
            );
            itemResponses.add(itemResponse);
            subtotalMinor += detail.lineTotalMinor;
        }

        int discountMinor = request.discountMinor() != null ? request.discountMinor() : 0;
        int taxMinor = (int) Math.round((subtotalMinor - discountMinor) * taxRate);
        int totalMinor = subtotalMinor - discountMinor + taxMinor;

        return new CartResponse(itemResponses, subtotalMinor, discountMinor, taxMinor, totalMinor);
    }

    private List<CartItemDetail> resolveCartItems(CartUpdateRequest request) {
        List<CartItemDetail> details = new ArrayList<>();

        for (CartItemRequest cartItem : request.items()) {
            Product product = productRepository.findById(cartItem.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + cartItem.productId()));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new ResourceNotFoundException("Product not found or inactive with id: " + cartItem.productId());
            }

            int itemDiscountMinor = cartItem.discountMinor() != null ? cartItem.discountMinor() : 0;
            int lineTotalMinor = product.getPriceMinor() * cartItem.qty() - itemDiscountMinor;

            details.add(new CartItemDetail(product, cartItem.qty(), itemDiscountMinor, lineTotalMinor));
        }

        return details;
    }

    private SaleResponse toSaleResponse(Sale sale) {
        List<SaleItemResponse> itemResponses = sale.getItems().stream()
                .map(item -> new SaleItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getNameSnapshot(),
                        item.getUnitPriceMinor(),
                        item.getQty(),
                        item.getLineTotalMinor()
                ))
                .toList();

        PaymentResponse paymentResponse = null;
        if (!sale.getPayments().isEmpty()) {
            Payment firstPayment = sale.getPayments().get(0);
            paymentResponse = new PaymentResponse(
                    firstPayment.getId(),
                    firstPayment.getMethod().name(),
                    firstPayment.getAmountMinor(),
                    firstPayment.getChangeMinor()
            );
        }

        return new SaleResponse(
                sale.getId(),
                sale.getCashierId(),
                sale.getSubtotalMinor(),
                sale.getDiscountMinor(),
                sale.getTaxMinor(),
                sale.getTotalMinor(),
                sale.getStatus().name(),
                sale.getCreatedAt(),
                itemResponses,
                paymentResponse
        );
    }

    private static class CartItemDetail {
        final Product product;
        final int qty;
        final int itemDiscountMinor;
        final int lineTotalMinor;

        CartItemDetail(Product product, int qty, int itemDiscountMinor, int lineTotalMinor) {
            this.product = product;
            this.qty = qty;
            this.itemDiscountMinor = itemDiscountMinor;
            this.lineTotalMinor = lineTotalMinor;
        }
    }
}
