package com.autoparts.orderManagement.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GstCalculatorTest {

    private static final String PUNE = "27AAAAA0000A1Z5";
    private static final String CHENNAI = "33CCCCC2222C1Z3";

    private final GstCalculator calculator = new GstCalculator();

    @Test
    void sameStateSplitsIntoCgstAndSgst() {
        GstCalculator.Gst gst = calculator.calculate(new BigDecimal("1000.00"), new BigDecimal("18.00"), PUNE, PUNE);
        assertEquals(new BigDecimal("90.00"), gst.cgst());
        assertEquals(new BigDecimal("90.00"), gst.sgst());
        assertEquals(new BigDecimal("0.00"), gst.igst());
    }

    @Test
    void differentStateUsesIgst() {
        GstCalculator.Gst gst = calculator.calculate(new BigDecimal("148.25"), new BigDecimal("18.00"), PUNE, CHENNAI);
        assertEquals(new BigDecimal("26.69"), gst.igst());
        assertEquals(new BigDecimal("26.69"), gst.total());
    }

    @Test
    void financialYearStartsInApril() {
        assertEquals("25-26", InvoiceService.financialYear(LocalDate.of(2026, 3, 31)));
        assertEquals("26-27", InvoiceService.financialYear(LocalDate.of(2026, 4, 1)));
    }
}
