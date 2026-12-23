package com.autoparts.orderManagement.config;

import com.autoparts.orderManagement.dto.OrderRequest;
import com.autoparts.orderManagement.entity.AppUser;
import com.autoparts.orderManagement.entity.Customer;
import com.autoparts.orderManagement.entity.Part;
import com.autoparts.orderManagement.entity.Role;
import com.autoparts.orderManagement.repository.AppUserRepository;
import com.autoparts.orderManagement.repository.CustomerRepository;
import com.autoparts.orderManagement.repository.PartRepository;
import com.autoparts.orderManagement.service.InvoiceService;
import com.autoparts.orderManagement.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Creates the admin account and, on an empty database, made-up sample data for the demo. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    /** Shown on the sign-in screen on purpose. It has the SALES role only. */
    private static final String DEMO_USER = "demo";
    private static final String DEMO_PASSWORD = "demo1234";

    private final AppProperties properties;
    private final PasswordEncoder passwordEncoder;
    private final AppUserRepository users;
    private final CustomerRepository customers;
    private final PartRepository parts;
    private final OrderService orderService;
    private final InvoiceService invoiceService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String adminPassword = properties.adminPassword();
        if (adminPassword != null && !adminPassword.isBlank()) {
            addUser("admin", adminPassword, "Administrator", Role.ADMIN);
        }
        if (properties.seedDemoData()) {
            addUser(DEMO_USER, DEMO_PASSWORD, "Demo Sales User", Role.SALES);
            if (customers.count() == 0) {
                seedBusinessData();
            }
        }
    }

    private void addUser(String username, String password, String fullName, Role role) {
        if (users.existsByUsername(username)) {
            return;
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        users.save(user);
    }

    private void seedBusinessData() {
        List<Customer> c = List.of(
                customer("Sahyadri Motors", "27BBBBB1111B1Z4", "Chakan, Pune, Maharashtra"),
                customer("Coastal Vehicles", "33CCCCC2222C1Z3", "Oragadam, Chennai, Tamil Nadu"),
                customer("Deccan Auto Assembly", "29DDDDD3333D1Z2", "Bidadi, Bengaluru, Karnataka"),
                customer("Sabarmati Car Works", "24EEEEE4444E1Z1", "Sanand, Ahmedabad, Gujarat"));
        List<Part> p = List.of(
                part("DR-1001", "Front door panel, left", "87082900", "1840.00", 900, 100),
                part("DR-1002", "Front door panel, right", "87082900", "1840.00", 900, 100),
                part("BR-2001", "Bumper reinforcement bar", "87081090", "965.50", 700, 80),
                part("SM-3001", "Side member, inner", "87089900", "1275.00", 600, 80),
                part("CM-4001", "Cross member, rear", "87089900", "1510.75", 260, 60),
                part("BK-5001", "Seat mounting bracket", "87089900", "148.25", 1500, 400),
                part("HN-6001", "Bonnet hinge set", "83021010", "312.00", 330, 160));

        // Six months of invoiced orders, then a few still in progress.
        int[] ordersPerMonth = {2, 3, 2, 4, 3, 3};
        LocalDate today = LocalDate.now();
        int n = 0;
        for (int m = 0; m < ordersPerMonth.length; m++) {
            LocalDate monthStart = today.withDayOfMonth(1).minusMonths(ordersPerMonth.length - 1L - m);
            for (int k = 0; k < ordersPerMonth[m]; k++) {
                LocalDate date = monthStart.plusDays(3L + k * 7L);
                if (date.isAfter(today)) {
                    date = today;
                }
                Long id = order(c.get(n % c.size()), p, n, date);
                orderService.confirm(id, DEMO_USER);
                invoiceService.createFromOrder(id, date);
                n++;
            }
        }
        orderService.confirm(order(c.get(1), p, n++, today), DEMO_USER);
        orderService.cancel(order(c.get(2), p, n++, today), DEMO_USER);
        order(c.get(0), p, n++, today);
        order(c.get(3), p, n, today);
    }

    private Long order(Customer customer, List<Part> parts, int n, LocalDate date) {
        List<OrderRequest.Item> items = new ArrayList<>();
        for (int i = 0; i < 2 + n % 2; i++) {
            Part part = parts.get((n + i * 2) % parts.size());
            items.add(new OrderRequest.Item(part.getId(), 20 + (n * 7 + i * 11) % 30));
        }
        return orderService.create(new OrderRequest(customer.getId(), items), date, DEMO_USER).id();
    }

    private Customer customer(String name, String gstin, String address) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setGstin(gstin);
        customer.setEmail("purchase@example.com");
        customer.setAddress(address);
        return customers.save(customer);
    }

    private Part part(String number, String name, String hsn, String price, int stock, int reorderLevel) {
        Part part = new Part();
        part.setPartNumber(number);
        part.setName(name);
        part.setHsnCode(hsn);
        part.setUnitPrice(new BigDecimal(price));
        part.setGstRate(new BigDecimal("18.00"));
        part.setStockQuantity(stock);
        part.setReorderLevel(reorderLevel);
        return parts.save(part);
    }
}
