
package org.equipmentrental.client.model;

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

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public BigDecimal getDailyPrice() {
        return dailyPrice;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setInventoryNumber(String inventoryNumber) {
        this.inventoryNumber = inventoryNumber;
    }

    public void setDailyPrice(BigDecimal dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
}
