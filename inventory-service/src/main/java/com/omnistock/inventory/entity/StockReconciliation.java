package com.omnistock.inventory.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "stock_reconciliation")
public class StockReconciliation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "warehouse_name", nullable = false)
    private String warehouseName;

    @Column(name = "system_quantity", nullable = false)
    private Integer systemQuantity;

    @Column(name = "physical_quantity", nullable = false)
    private Integer physicalQuantity;

    @Column(nullable = false)
    private Integer difference;

    @Column(nullable = false)
    private String reason;

    @Column(name = "reconciled_by", nullable = false)
    private String reconciledBy;

    @Column(name = "reconciled_at", nullable = false)
    private LocalDateTime reconciledAt;

    public StockReconciliation() {
    }

    public StockReconciliation(
            Long productId,
            String warehouseName,
            Integer systemQuantity,
            Integer physicalQuantity,
            Integer difference,
            String reason,
            String reconciledBy,
            LocalDateTime reconciledAt) {

        this.productId = productId;
        this.warehouseName = warehouseName;
        this.systemQuantity = systemQuantity;
        this.physicalQuantity = physicalQuantity;
        this.difference = difference;
        this.reason = reason;
        this.reconciledBy = reconciledBy;
        this.reconciledAt = reconciledAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public Integer getSystemQuantity() {
        return systemQuantity;
    }

    public void setSystemQuantity(Integer systemQuantity) {
        this.systemQuantity = systemQuantity;
    }

    public Integer getPhysicalQuantity() {
        return physicalQuantity;
    }

    public void setPhysicalQuantity(Integer physicalQuantity) {
        this.physicalQuantity = physicalQuantity;
    }

    public Integer getDifference() {
        return difference;
    }

    public void setDifference(Integer difference) {
        this.difference = difference;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getReconciledBy() {
        return reconciledBy;
    }

    public void setReconciledBy(String reconciledBy) {
        this.reconciledBy = reconciledBy;
    }

    public LocalDateTime getReconciledAt() {
        return reconciledAt;
    }

    public void setReconciledAt(LocalDateTime reconciledAt) {
        this.reconciledAt = reconciledAt;
    }
}