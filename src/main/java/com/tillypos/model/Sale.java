package com.tillypos.model;

import com.tillypos.model.enums.SaleStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cashier_id", nullable = false)
    private Long cashierId;

    @Column(name = "subtotal_minor", nullable = false)
    private Integer subtotalMinor;

    @Column(name = "discount_minor", nullable = false)
    private Integer discountMinor;

    @Column(name = "tax_minor", nullable = false)
    private Integer taxMinor;

    @Column(name = "total_minor", nullable = false)
    private Integer totalMinor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SaleStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "sale", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "sale", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<>();

    protected Sale() {
    }

    public Sale(Long id, Long cashierId, Integer subtotalMinor, Integer discountMinor,
                Integer taxMinor, Integer totalMinor, SaleStatus status, LocalDateTime createdAt,
                List<SaleItem> items, List<Payment> payments) {
        this.id = id;
        this.cashierId = cashierId;
        this.subtotalMinor = subtotalMinor;
        this.discountMinor = discountMinor;
        this.taxMinor = taxMinor;
        this.totalMinor = totalMinor;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items != null ? items : new ArrayList<>();
        this.payments = payments != null ? payments : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCashierId() {
        return cashierId;
    }

    public void setCashierId(Long cashierId) {
        this.cashierId = cashierId;
    }

    public Integer getSubtotalMinor() {
        return subtotalMinor;
    }

    public void setSubtotalMinor(Integer subtotalMinor) {
        this.subtotalMinor = subtotalMinor;
    }

    public Integer getDiscountMinor() {
        return discountMinor;
    }

    public void setDiscountMinor(Integer discountMinor) {
        this.discountMinor = discountMinor;
    }

    public Integer getTaxMinor() {
        return taxMinor;
    }

    public void setTaxMinor(Integer taxMinor) {
        this.taxMinor = taxMinor;
    }

    public Integer getTotalMinor() {
        return totalMinor;
    }

    public void setTotalMinor(Integer totalMinor) {
        this.totalMinor = totalMinor;
    }

    public SaleStatus getStatus() {
        return status;
    }

    public void setStatus(SaleStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sale sale = (Sale) o;
        return id != null && Objects.equals(id, sale.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "Sale{" +
                "id=" + id +
                ", cashierId=" + cashierId +
                ", totalMinor=" + totalMinor +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
