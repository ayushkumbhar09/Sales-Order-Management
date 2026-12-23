package com.autoparts.orderManagement;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the real application against H2, from HTTP request to database. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ordertest;MODE=MySQL;DATABASE_TO_UPPER=FALSE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1",
        "app.admin-password=test-admin-password"})
class OrderFlowTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void dashboardIsPublicButOrdersAreNot() throws Exception {
        mvc.perform(get("/api/dashboard")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(4))
                .andExpect(jsonPath("$.monthlyRevenue.length()").value(6));
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        send("/api/auth/login", null, "{\"username\":\"demo\",\"password\":\"wrong\"}")
                .andExpect(status().isUnauthorized());
    }

    @Test
    void orderCanBeConfirmedAndInvoicedOnce() throws Exception {
        String token = login("demo", "demo1234");
        int id = createOrder(token, 5);

        send("/api/orders/" + id + "/invoice", token, "").andExpect(status().isConflict());
        send("/api/orders/" + id + "/confirm", token, "").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
        send("/api/orders/" + id + "/invoice", token, "").andExpect(status().isCreated())
                .andExpect(jsonPath("$.items.length()").value(1));
        send("/api/orders/" + id + "/invoice", token, "").andExpect(status().isConflict());
        send("/api/orders/" + id + "/cancel", token, "").andExpect(status().isConflict());
    }

    @Test
    void orderCannotBeConfirmedWithoutStock() throws Exception {
        String token = login("demo", "demo1234");
        int id = createOrder(token, 100000);
        send("/api/orders/" + id + "/confirm", token, "").andExpect(status().isConflict());
    }

    @Test
    void onlyAdminCanAddParts() throws Exception {
        String part = "{\"partNumber\":\"T-1\",\"name\":\"Test part\",\"hsnCode\":\"8708\",\"unitPrice\":10.00,\"gstRate\":18,\"reorderLevel\":5}";
        send("/api/parts", login("demo", "demo1234"), part).andExpect(status().isForbidden());
        send("/api/parts", login("admin", "test-admin-password"), part).andExpect(status().isCreated());
    }

    @Test
    void invalidGstinIsRejected() throws Exception {
        send("/api/customers", login("demo", "demo1234"), "{\"name\":\"X\",\"gstin\":\"123\",\"address\":\"Pune\"}")
                .andExpect(status().isBadRequest());
    }

    private ResultActions send(String url, String token, String body) throws Exception {
        var request = post(url).contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(request);
    }

    private String login(String username, String password) throws Exception {
        String json = send("/api/auth/login", null, "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    private int createOrder(String token, int quantity) throws Exception {
        String customers = mvc.perform(get("/api/customers").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        String parts = mvc.perform(get("/api/parts").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        int customerId = JsonPath.read(customers, "$.content[0].id");
        int partId = JsonPath.read(parts, "$.content[0].id");
        String json = send("/api/orders", token, "{\"customerId\":" + customerId + ",\"items\":[{\"partId\":" + partId
                + ",\"quantity\":" + quantity + "}]}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.id");
    }
}
