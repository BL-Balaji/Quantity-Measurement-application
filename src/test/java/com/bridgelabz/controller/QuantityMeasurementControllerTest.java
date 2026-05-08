package com.bridgelabz.controller;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.dto.QuantityInputDTO;
import com.bridgelabz.dto.QuantityMeasurementDTO;
import com.bridgelabz.service.IQuantityMeasurementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UC17 – MockMvc unit tests for {@link QuantityMeasurementController}.
 * Service layer is mocked; only controller logic is tested.
 */
@WebMvcTest(QuantityMeasurementController.class)
@Import(com.bridgelabz.config.SecurityConfig.class)
class QuantityMeasurementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IQuantityMeasurementService service;

    // ----------------------------------------------------------------
    // Compare
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void givenValidInput_whenCompare_shouldReturn200() throws Exception {
        QuantityMeasurementDTO mockResult = new QuantityMeasurementDTO();
        mockResult.setResultString("true");
        mockResult.setOperation("compare");

        Mockito.when(service.compareQuantities(Mockito.any(), Mockito.any()))
               .thenReturn(mockResult);

        mockMvc.perform(post("/api/v1/quantities/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        12.0, "INCH", "LengthUnit"))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.resultString").value("true"))
               .andExpect(jsonPath("$.operation").value("compare"));
    }

    // ----------------------------------------------------------------
    // Add
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void givenValidInput_whenAdd_shouldReturn200() throws Exception {
        QuantityMeasurementDTO mockResult = new QuantityMeasurementDTO();
        mockResult.setResultValue(2.0);
        mockResult.setResultUnit("FEET");
        mockResult.setOperation("add");

        Mockito.when(service.addQuantities(Mockito.any(), Mockito.any()))
               .thenReturn(mockResult);

        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        12.0, "INCH", "LengthUnit"))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.resultValue").value(2.0))
               .andExpect(jsonPath("$.resultUnit").value("FEET"));
    }

    // ----------------------------------------------------------------
    // Convert
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void givenValidInput_whenConvert_shouldReturn200() throws Exception {
        QuantityMeasurementDTO mockResult = new QuantityMeasurementDTO();
        mockResult.setResultValue(12.0);
        mockResult.setResultUnit("INCH");
        mockResult.setOperation("convert");

        Mockito.when(service.convertQuantity(Mockito.any(), Mockito.any()))
               .thenReturn(mockResult);

        mockMvc.perform(post("/api/v1/quantities/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        0.0, "INCH", "LengthUnit"))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.resultValue").value(12.0));
    }

    // ----------------------------------------------------------------
    // Validation error – invalid unit
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void givenInvalidUnit_whenCompare_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/quantities/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FOOT", "LengthUnit",   // invalid unit
                        12.0, "INCH", "LengthUnit"))))
               .andExpect(status().isBadRequest());
    }

    // ----------------------------------------------------------------
    // History by operation
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void givenOperation_whenGetHistory_shouldReturn200() throws Exception {
        QuantityMeasurementDTO dto = new QuantityMeasurementDTO();
        dto.setOperation("compare");

        Mockito.when(service.getHistoryByOperation("COMPARE"))
               .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/quantities/history/operation/COMPARE"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].operation").value("compare"));
    }

    // ----------------------------------------------------------------
    // Count
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void givenOperation_whenCount_shouldReturn200() throws Exception {
        Mockito.when(service.countByOperation("ADD")).thenReturn(3L);

        mockMvc.perform(get("/api/v1/quantities/count/ADD"))
               .andExpect(status().isOk())
               .andExpect(content().string("3"));
    }

    // ----------------------------------------------------------------
    // Error history
    // ----------------------------------------------------------------
    @Test
    @WithMockUser
    void whenGetErrorHistory_shouldReturn200() throws Exception {
        QuantityMeasurementDTO errDto = new QuantityMeasurementDTO();
        errDto.setError(true);
        errDto.setErrorMessage("Invalid unit");

        Mockito.when(service.getErrorHistory()).thenReturn(List.of(errDto));

        mockMvc.perform(get("/api/v1/quantities/history/errored"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].error").value(true));
    }

    // ----------------------------------------------------------------
    private QuantityInputDTO buildInput(
            double v1, String u1, String m1,
            double v2, String u2, String m2) {
        QuantityDTO a = new QuantityDTO(v1, u1, m1);
        QuantityDTO b = new QuantityDTO(v2, u2, m2);
        return new QuantityInputDTO(a, b);
    }
}
