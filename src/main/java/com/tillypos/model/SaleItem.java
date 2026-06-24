package com.tillypos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "sale_items")
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "name_snapshot", nullable = false)
    private String nameSnapshot;

    @Column(name = "unit_price_minor", nullable = false)
    private Integer unitPriceMinor;

    @Column(name = "qty", nullable = false)
    private Integer qty;

    @Column(name = "line_total_minor", nullable = false)
    private Integer lineTotalMinor;

    protected SaleItem() {
    }

    public SaleItem(Long id, Sale sale, Long productId, String nameSnapshot,
                    Integer unitPriceMinor, Integer qty, Integer lineTotalMinor) {
        this.id = id;
        this.sale = sale;
        this.productId = productId;
        this.nameSnapshot = nameSnapshot;
        this.unitPriceMinor = unitPriceMinor;
        this.qty = qty;
        this.lineTotalMinor = lineTotalMinor;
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

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getNameSnapshot() {
        return nameSnapshot;
    }

    public void setNameSnapshot(String nameSnapshot) {
        this.nameSnapshot = nameSnapshot;
    }

    public Integer getUnitPriceMinor() {
        return unitPriceMinor;
    }

    public void setUnitPriceMinor(Integer unitPriceMinor) {
        this.unitPriceMinor = unitPriceMinor;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public Integer getLineTotalMinor() {
        return lineTotalMinor;
    }

    public void setLineTotalMinor(Integer lineTotalMinor) {
        this.lineTotalMinor = lineTotalMinor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SaleItem saleItem = (SaleItem) o;
        return id != null && Objects.equals(id, saleItem.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "SaleItem{" +
                "id=" + id +
                ", productId=" + productId +
                ", nameSnapshot='" + nameSnapshot + '\'' +
                ", qty=" + qty +
                ", lineTotalMinor=" + lineTotalMinor +
                '}';
    }
}
