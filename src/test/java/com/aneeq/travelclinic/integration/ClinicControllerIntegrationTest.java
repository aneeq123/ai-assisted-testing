package com.aneeq.travelclinic.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ClinicControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getClinics_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/clinics"))
                .andExpect(status().isOk());
    }

    @Test
    void getClinicById_shouldReturnNotFoundWhenMissing() throws Exception {
        mockMvc.perform(get("/clinics/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createClinic_shouldReturnCreated() throws Exception {

        String requestBody = """
                {
                  "name": "New Clinic",
                  "address": "12 Eyre Square",
                  "phone": "091123999",
                  "email": "newclinic@clinic.ie"
                }
                """;

        mockMvc.perform(post("/clinics")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Clinic"));
    }
}