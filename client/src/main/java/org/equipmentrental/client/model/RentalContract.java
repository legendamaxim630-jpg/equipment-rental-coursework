
package org.equipmentrental.client.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RentalContract {

    private Long id;
    private Long requestId;
    private String contractNumber;
    private LocalDate contractDate;
    private BigDecimal totalPrice;

    public RentalContract() {
    }

    public Long getId() { return id; }
    public Long getRequestId() { return requestId; }
    public String getContractNumber() { return contractNumber; }
    public LocalDate getContractDate() { return contractDate; }
    public BigDecimal getTotalPrice() { return totalPrice; }

    public void setId(Long id) { this.id = id; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }
    public void setContractDate(LocalDate contractDate) {
        this.contractDate = contractDate;
    }
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}
