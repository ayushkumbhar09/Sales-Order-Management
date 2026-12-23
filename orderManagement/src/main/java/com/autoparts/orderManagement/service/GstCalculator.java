package com.autoparts.orderManagement.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * GST rule: same state means CGST + SGST (half each), different states means IGST.
 * The first two digits of a GSTIN are the state code.
 */
@Component
public class GstCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    public record Gst(BigDecimal cgst, BigDecimal sgst, BigDecimal igst) {

        public BigDecimal total() {
            return cgst.add(sgst).add(igst);
        }
    }

    public Gst calculate(BigDecimal taxableAmount, BigDecimal gstRate, String sellerGstin, String buyerGstin) {
        BigDecimal none = BigDecimal.ZERO.setScale(2);
        boolean sameState = sellerGstin.substring(0, 2).equals(buyerGstin.substring(0, 2));
        if (sameState) {
            BigDecimal half = percent(taxableAmount, gstRate.divide(TWO));
            return new Gst(half, half, none);
        }
        return new Gst(none, none, percent(taxableAmount, gstRate));
    }

    private BigDecimal percent(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
