package org.equipmentrental.model;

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

    public RentalContract(Long id, Long requestId, String contractNumber,
                          LocalDate contractDate, BigDecimal totalPrice) {
        this.id = id;
        this.requestId = requestId;
        this.contractNumber = contractNumber;
        this.contractDate = contractDate;
        this.totalPrice = totalPrice;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public LocalDate getContractDate() {
        return contractDate;
    }

    public void setContractDate(LocalDate contractDate) {
        this.contractDate = contractDate;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}
