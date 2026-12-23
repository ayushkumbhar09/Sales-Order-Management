package com.autoparts.orderManagement.dto;

import com.autoparts.orderManagement.entity.Invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** seller and items are null in list results and filled in for a single invoice. */
public record InvoiceResponse(Long id, String invoiceNumber, LocalDate invoiceDate, String orderNumber,
                              String customerName, String customerGstin, String customerAddress,
                              BigDecimal taxableAmount, BigDecimal cgstAmount, BigDecimal sgstAmount,
                              BigDecimal igstAmount, BigDecimal totalAmount, Seller seller, List<Item> items) {

    public record Seller(String name, String gstin, String address) {
    }

    public record Item(String partNumber, String partName, String hsnCode, int quantity, BigDecimal unitPrice,
                       BigDecimal gstRate, BigDecimal taxableAmount, BigDecimal taxAmount) {
    }

    public static InvoiceResponse summary(Invoice i) {
        return build(i, null, null);
    }

    public static InvoiceResponse detail(Invoice i, Seller seller) {
        List<Item> items = i.getItems().stream()
                .map(x -> new Item(x.getPartNumber(), x.getPartName(), x.getHsnCode(), x.getQuantity(),
                        x.getUnitPrice(), x.getGstRate(), x.getTaxableAmount(), x.getTaxAmount()))
                .toList();
        return build(i, seller, items);
    }

    private static InvoiceResponse build(Invoice i, Seller seller, List<Item> items) {
        return new InvoiceResponse(i.getId(), i.getInvoiceNumber(), i.getInvoiceDate(),
                i.getSalesOrder().getOrderNumber(), i.getCustomerName(), i.getCustomerGstin(), i.getCustomerAddress(),
                i.getTaxableAmount(), i.getCgstAmount(), i.getSgstAmount(), i.getIgstAmount(), i.getTotalAmount(),
                seller, items);
    }
}
