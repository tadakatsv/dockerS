package org.example.model;

import java.time.LocalDate;

public class Invoice {
    private int id;
    private int contractId;
    private double amountDue;
    private LocalDate issuedDate;
    private boolean isPaid;

    public Invoice() {}

    public Invoice(int contractId, double amountDue, LocalDate issuedDate, boolean isPaid) {
        this.contractId = contractId;
        this.amountDue = amountDue;
        this.issuedDate = issuedDate;
        this.isPaid = isPaid;
    }

    public Invoice(int id, int contractId, double amountDue, LocalDate issuedDate, boolean isPaid) {
        this.id = id;
        this.contractId = contractId;
        this.amountDue = amountDue;
        this.issuedDate = issuedDate;
        this.isPaid = isPaid;
    }

    // Геттери та сеттери

    public int getId() { return id; }
    public int getContractId() { return contractId; }
    public double getAmountDue() { return amountDue; }
    public LocalDate getIssuedDate() { return issuedDate; }
    public boolean isPaid() { return isPaid; }

    public void setId(int id) { this.id = id; }
    public void setContractId(int contractId) { this.contractId = contractId; }
    public void setAmountDue(double amountDue) { this.amountDue = amountDue; }
    public void setIssuedDate(LocalDate issuedDate) { this.issuedDate = issuedDate; }
    public void setPaid(boolean paid) { isPaid = paid; }

    @Override
    public String toString() {
        return "Invoice{" +
                "id=" + id +
                ", contractId=" + contractId +
                ", amountDue=" + amountDue +
                ", issuedDate=" + issuedDate +
                ", isPaid=" + isPaid +
                '}';
    }
}
