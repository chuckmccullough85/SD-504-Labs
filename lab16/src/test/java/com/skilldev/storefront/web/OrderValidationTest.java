package com.skilldev.storefront.web;

import com.skilldev.storefront.service.OrderService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Proves the Lesson 9 constraints actually reject bad input, and that the Lesson
 * 10 handler reports WHICH field was wrong.
 *
 * A 400 that does not name the offending field is a support ticket. Each
 * assertion below is on a specific entry in the `errors` map, so a regression
 * that degrades the message - not just the status - fails the build.
 */
@WebMvcTest(OrderController.class)
class OrderValidationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService orders;

    @Test
    @DisplayName("A malformed SKU is rejected with 400 and names the field")
    void rejectsBadSku() throws Exception {
        String body = """
                {"customerEmail":"buyer@example.com",
                 "lines":[{"sku":"XX-1","quantity":1}]}""";

        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(body))
           .andExpect(status().isBadRequest())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
           .andExpect(jsonPath("$.title").value("Validation failed"))
           .andExpect(jsonPath("$.errors['lines[0].sku']").value("must be a SKU of the form SD-0000"));
    }

    @Test
    @DisplayName("A zero quantity is rejected with 400")
    void rejectsZeroQuantity() throws Exception {
        String body = """
                {"customerEmail":"buyer@example.com",
                 "lines":[{"sku":"SD-1001","quantity":0}]}""";

        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(body))
           .andExpect(status().isBadRequest())
           .andExpect(jsonPath("$.errors['lines[0].quantity']").value("quantity must be at least 1"));
    }

    @Test
    @DisplayName("An order with no lines is rejected with 400")
    void rejectsEmptyOrder() throws Exception {
        String body = """
                {"customerEmail":"buyer@example.com","lines":[]}""";

        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(body))
           .andExpect(status().isBadRequest())
           .andExpect(jsonPath("$.errors.lines").value("an order must have at least one line"));
    }

    @Test
    @DisplayName("A malformed email is rejected with 400")
    void rejectsBadEmail() throws Exception {
        String body = """
                {"customerEmail":"not-an-email",
                 "lines":[{"sku":"SD-1001","quantity":1}]}""";

        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(body))
           .andExpect(status().isBadRequest())
           .andExpect(jsonPath("$.errors.customerEmail").value("must be a well-formed email address"));
    }
}
