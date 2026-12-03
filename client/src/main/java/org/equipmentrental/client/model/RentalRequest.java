
package org.equipmentrental.client.model;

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

    public Long getId() { return id; }
    public Long getClientId() { return clientId; }
    public Long getEquipmentId() { return equipmentId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public Integer getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public Double getF1() { return f1; }
    public Double getF2() { return f2; }
    public Double getF3() { return f3; }
    public Double getPriorityIndex() { return priorityIndex; }

    public void setId(Long id) { this.id = id; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public void setEquipmentId(Long equipmentId) { this.equipmentId = equipmentId; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setStatus(String status) { this.status = status; }
    public void setF1(Double f1) { this.f1 = f1; }
    public void setF2(Double f2) { this.f2 = f2; }
    public void setF3(Double f3) { this.f3 = f3; }
    public void setPriorityIndex(Double priorityIndex) {
        this.priorityIndex = priorityIndex;
    }
}
