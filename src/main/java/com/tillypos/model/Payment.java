package com.tillypos.model;

import com.tillypos.model.enums.PaymentMethod;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private PaymentMethod method;

    @Column(name = "amount_minor", nullable = false)
    private Integer amountMinor;

    @Column(name = "change_minor", nullable = false)
    private Integer changeMinor;

    protected Payment() {
    }

    public Payment(Long id, Sale sale, PaymentMethod method, Integer amountMinor, Integer changeMinor) {
        this.id = id;
        this.sale = sale;
        this.method = method;
        this.amountMinor = amountMinor;
        this.changeMinor = changeMinor;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Sale getSale() {
        return sale;
    }

    public void setSale(Sale sale) {
        this.sale = sale;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public Integer getAmountMinor() {
        return amountMinor;
    }

    public void setAmountMinor(Integer amountMinor) {
        this.amountMinor = amountMinor;
    }

    public Integer getChangeMinor() {
        return changeMinor;
    }

    public void setChangeMinor(Integer changeMinor) {
        this.changeMinor = changeMinor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return id != null && Objects.equals(id, payment.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", method=" + method +
                ", amountMinor=" + amountMinor +
                ", changeMinor=" + changeMinor +
                '}';
    }
}
