package com.autoparts.orderManagement.service;

import com.autoparts.orderManagement.config.AppProperties;
import com.autoparts.orderManagement.dto.InvoiceResponse;
import com.autoparts.orderManagement.dto.PageResponse;
import com.autoparts.orderManagement.entity.Customer;
import com.autoparts.orderManagement.entity.Invoice;
import com.autoparts.orderManagement.entity.InvoiceItem;
import com.autoparts.orderManagement.entity.OrderStatus;
import com.autoparts.orderManagement.entity.Part;
import com.autoparts.orderManagement.entity.SalesOrder;
import com.autoparts.orderManagement.entity.SalesOrderItem;
import com.autoparts.orderManagement.exception.BusinessRuleException;
import com.autoparts.orderManagement.exception.ResourceNotFoundException;
import com.autoparts.orderManagement.repository.InvoiceRepository;
import com.autoparts.orderManagement.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvoiceService {

    private final InvoiceRepository invoices;
    private final SalesOrderRepository orders;
    private final GstCalculator gstCalculator;
    private final AppProperties properties;

    public PageResponse<InvoiceResponse> search(String search, int page, int size) {
        return PageResponse.from(invoices.search(search.trim(), PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))
                .map(InvoiceResponse::summary));
    }

    public InvoiceResponse get(Long id) {
        return invoices.findWithItemsById(id).map(this::toDetail)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
    }

    @Transactional
    public InvoiceResponse createFromOrder(Long orderId, LocalDate invoiceDate) {
        SalesOrder order = orders.findWithItemsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BusinessRuleException("Only a confirmed order can be invoiced. This order is " + order.getStatus());
        }

        Customer customer = order.getCustomer();
        Invoice invoice = new Invoice();
        invoice.setSalesOrder(order);
        invoice.setInvoiceDate(invoiceDate);
        invoice.setCustomerName(customer.getName());
        invoice.setCustomerGstin(customer.getGstin());
        invoice.setCustomerAddress(customer.getAddress());

        BigDecimal taxable = BigDecimal.ZERO;
        BigDecimal cgst = BigDecimal.ZERO;
        BigDecimal sgst = BigDecimal.ZERO;
        BigDecimal igst = BigDecimal.ZERO;
        for (SalesOrderItem line : order.getItems()) {
            Part part = line.getPart();
            GstCalculator.Gst gst = gstCalculator.calculate(line.getLineTotal(), part.getGstRate(),
                    properties.company().gstin(), customer.getGstin());
            InvoiceItem item = new InvoiceItem();
            item.setPartNumber(part.getPartNumber());
            item.setPartName(part.getName());
            item.setHsnCode(part.getHsnCode());
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(line.getUnitPrice());
            item.setGstRate(part.getGstRate());
            item.setTaxableAmount(line.getLineTotal());
            item.setTaxAmount(gst.total());
            invoice.addItem(item);
            taxable = taxable.add(line.getLineTotal());
            cgst = cgst.add(gst.cgst());
            sgst = sgst.add(gst.sgst());
            igst = igst.add(gst.igst());
        }
        invoice.setTaxableAmount(taxable);
        invoice.setCgstAmount(cgst);
        invoice.setSgstAmount(sgst);
        invoice.setIgstAmount(igst);
        invoice.setTotalAmount(taxable.add(cgst).add(sgst).add(igst));

        invoices.save(invoice);
        invoice.setInvoiceNumber(String.format("INV/%s/%05d", financialYear(invoiceDate), invoice.getId()));
        order.setStatus(OrderStatus.INVOICED);
        return toDetail(invoice);
    }

    /** The Indian financial year runs April to March, so December 2026 gives 26-27. */
    static String financialYear(LocalDate date) {
        int start = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
        return String.format("%02d-%02d", start % 100, (start + 1) % 100);
    }

    private InvoiceResponse toDetail(Invoice invoice) {
        AppProperties.Company company = properties.company();
        return InvoiceResponse.detail(invoice,
                new InvoiceResponse.Seller(company.name(), company.gstin(), company.address()));
    }
}
