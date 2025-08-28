package com.pvt.dto;

public class PaymentRequestDTO {
    
    private String payeePaymentReference;
    private String callbackUrl;
    private String payerAlias;
    private String payeeAlias;
    private double amount;
    private String currency;
    private String message;
    private String status;
    private String errorMessage;

    public PaymentRequestDTO(String payeePaymentReference, String callbackUrl, String payerAlias, String payeeAlias,
            Double amount, String currency, String message) {
        this.payeePaymentReference = payeePaymentReference;
        this.callbackUrl = callbackUrl;
        this.payerAlias = payerAlias;
        this.payeeAlias = payeeAlias;
        this.amount = amount;
        this.currency = currency;
        this.message = message;
    }

    public PaymentRequestDTO() {
    }

    public String getPayeePaymentReference() {
        return payeePaymentReference;
    }

    public void setPayeePaymentReference(String payeePaymentReference) {
        this.payeePaymentReference = payeePaymentReference;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getPayerAlias() {
        return payerAlias;
    }

    public void setPayerAlias(String payerAlias) {
        this.payerAlias = payerAlias;
    }

    public String getPayeeAlias() {
        return payeeAlias;
    }

    public void setPayeeAlias(String payeeAlias) {
        this.payeeAlias = payeeAlias;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

}
