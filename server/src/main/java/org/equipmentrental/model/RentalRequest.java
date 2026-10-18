package org.equipmentrental.model;

import java.time.LocalDate;

public class RentalRequest {
    private Long id;
    private Long clientId;
    private Long equipmentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer quantity;
    private String status;
    private Double f1;
    private Double f2;
    private Double f3;
    private Double priorityIndex;

    public RentalRequest() {
    }

    public RentalRequest(Long id, Long clientId, Long equipmentId,
                         LocalDate startDate, LocalDate endDate,
                         Integer quantity, String status,
                         Double f1, Double f2, Double f3,
                         Double priorityIndex) {
        this.id = id;
        this.clientId = clientId;
        this.equipmentId = equipmentId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.quantity = quantity;
        this.status = status;
        this.f1 = f1;
        this.f2 = f2;
        this.f3 = f3;
        this.priorityIndex = priorityIndex;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getF1() {
        return f1;
    }

    public void setF1(Double f1) {
        this.f1 = f1;
    }

    public Double getF2() {
        return f2;
    }

    public void setF2(Double f2) {
        this.f2 = f2;
    }

    public Double getF3() {
        return f3;
    }

    public void setF3(Double f3) {
        this.f3 = f3;
    }

    public Double getPriorityIndex() {
        return priorityIndex;
    }

    public void setPriorityIndex(Double priorityIndex) {
        this.priorityIndex = priorityIndex;
    }
}
