package com.nexora.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "inventory_stock")
public class InventoryStock {
    @Id
    @Column(name = "product_id")
    private Long productId;
    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;
    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;
    @Column(name = "sold_quantity", nullable = false)
    private int soldQuantity;
    @Version
    private long version;

    protected InventoryStock() { }
    public InventoryStock(Long productId, int availableQuantity) { this.productId = productId; this.availableQuantity = availableQuantity; }
    public Long getProductId() { return productId; }
    public int getAvailableQuantity() { return availableQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
    public int getSoldQuantity() { return soldQuantity; }
    public void reserve(int quantity) { availableQuantity -= quantity; reservedQuantity += quantity; }
    public void release(int quantity) { reservedQuantity -= quantity; availableQuantity += quantity; }
    public void commit(int quantity) { reservedQuantity -= quantity; soldQuantity += quantity; }
}
