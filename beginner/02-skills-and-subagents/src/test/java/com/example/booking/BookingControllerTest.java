package com.example.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {
    @Autowired MockMvc mvc;
    @Autowired com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Test
    void createsBooking() throws Exception {
        mvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"customerName":"Ada"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.customerName").value("Ada"))
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void returnsConfirmedBooking() throws Exception {
        var response = mvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"customerName":"Ada"}
                    """))
            .andExpect(status().isCreated())
            .andReturn().getResponse();
        var id = objectMapper.readTree(response.getContentAsString()).get("id").asText();

        mvc.perform(get("/api/bookings/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.customerName").value("Ada"))
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void rejectsBlankCustomer() throws Exception {
        mvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"customerName":" "}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void cancelsBookingAndRepeatedRequestReturns200() throws Exception {
        var response = mvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"customerName":"Ada"}
                    """))
            .andExpect(status().isCreated())
            .andReturn().getResponse();
        var id = objectMapper.readTree(response.getContentAsString()).get("id").asText();

        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/api/bookings/{id}/cancel", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.customerName").value("Ada"))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        }
        mvc.perform(get("/api/bookings/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.customerName").value("Ada"))
            .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void returns404ForUnknownCancellation() throws Exception {
        mvc.perform(post("/api/bookings/{id}/cancel", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    @Test
    void returns404ForMissingBooking() throws Exception {
        mvc.perform(get("/api/bookings/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }
}
