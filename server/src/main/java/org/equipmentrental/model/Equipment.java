package org.equipmentrental.model;

import java.math.BigDecimal;

public class Equipment {
    private Long id;
    private String name;
    private String category;
    private String inventoryNumber;
    private BigDecimal dailyPrice;
    private Integer totalQuantity;
    private Integer availableQuantity;

    public Equipment() {
    }

    public Equipment(Long id, String name, String category,
                     String inventoryNumber, BigDecimal dailyPrice,
                     Integer totalQuantity, Integer availableQuantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.inventoryNumber = inventoryNumber;
        this.dailyPrice = dailyPrice;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(BigDecimal dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public void setInventoryNumber(String inventoryNumber) {
        this.inventoryNumber = inventoryNumber;
    }
}
