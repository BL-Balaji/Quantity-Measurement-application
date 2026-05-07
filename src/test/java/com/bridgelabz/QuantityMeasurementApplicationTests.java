package com.bridgelabz;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.dto.QuantityInputDTO;
import com.bridgelabz.dto.QuantityMeasurementDTO;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.repository.QuantityMeasurementRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UC17 – Full Spring Boot integration tests.
 * Starts the complete application context with H2 in-memory database.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class QuantityMeasurementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private QuantityMeasurementRepository repository;

    @BeforeEach
    void cleanDb() {
        repository.deleteAll();
    }

    // ----------------------------------------------------------------
    // Application context loads
    // ----------------------------------------------------------------
    @Test
    @Order(1)
    void contextLoads() {
        assertNotNull(mockMvc);
        assertNotNull(repository);
    }

    // ----------------------------------------------------------------
    // Compare
    // ----------------------------------------------------------------
    @Test
    @Order(2)
    @WithMockUser
    void givenFeetAndInch_whenCompare_shouldReturnTrue() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/quantities/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO dto = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO.class);
        assertEquals("true", dto.getResultString());
        assertFalse(dto.isError());
    }

    // ----------------------------------------------------------------
    // Convert
    // ----------------------------------------------------------------
    @Test
    @Order(3)
    @WithMockUser
    void givenFeet_whenConvertToInch_shouldReturn12() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/quantities/convert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        0.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO dto = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO.class);
        assertEquals(12.0, dto.getResultValue(), 1e-9);
    }

    // ----------------------------------------------------------------
    // Add
    // ----------------------------------------------------------------
    @Test
    @Order(4)
    @WithMockUser
    void givenFeetAndInch_whenAdd_shouldReturn2Feet() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO dto = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO.class);
        assertEquals(2.0, dto.getResultValue(), 1e-9);
        assertEquals("FEET", dto.getResultUnit());
    }

    // ----------------------------------------------------------------
    // Subtract
    // ----------------------------------------------------------------
    @Test
    @Order(5)
    @WithMockUser
    void givenFeetAndInch_whenSubtract_shouldReturnCorrectResult() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/quantities/subtract")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        2.0, "FEET", "LengthUnit",
                        12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO dto = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO.class);
        assertEquals(1.0, dto.getResultValue(), 1e-9);
    }

    // ----------------------------------------------------------------
    // Divide
    // ----------------------------------------------------------------
    @Test
    @Order(6)
    @WithMockUser
    void givenFeetAndInch_whenDivide_shouldReturnRatio() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/quantities/divide")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        2.0, "FEET", "LengthUnit",
                        12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO dto = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO.class);
        assertEquals(2.0, dto.getResultValue(), 1e-9); // 24 INCH / 12 INCH = 2
    }

    // ----------------------------------------------------------------
    // Persistence – data saved to DB
    // ----------------------------------------------------------------
    @Test
    @Order(7)
    @WithMockUser
    void givenAddOperation_whenPerformed_shouldPersistToDatabase() throws Exception {
        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "KILOGRAM", "WeightUnit",
                        500.0, "GRAM", "WeightUnit"))))
                .andExpect(status().isOk());

        List<QuantityMeasurementEntity> records = repository.findByOperation("ADD");
        assertEquals(1, records.size());
        assertEquals("ADD", records.get(0).getOperation());
    }

    // ----------------------------------------------------------------
    // History by operation
    // ----------------------------------------------------------------
    @Test
    @Order(8)
    @WithMockUser
    void givenMultipleOperations_whenGetHistoryByOperation_shouldFilter() throws Exception {
        // Perform compare and add
        mockMvc.perform(post("/api/v1/quantities/compare")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit", 12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit", 12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(get("/api/v1/quantities/history/operation/COMPARE"))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO[] dtos = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO[].class);
        assertEquals(1, dtos.length);
        assertEquals("compare", dtos[0].getOperation().toLowerCase());
    }

    // ----------------------------------------------------------------
    // History by type
    // ----------------------------------------------------------------
    @Test
    @Order(9)
    @WithMockUser
    void givenMixedTypes_whenGetHistoryByType_shouldFilter() throws Exception {
        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit", 12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "KILOGRAM", "WeightUnit", 500.0, "GRAM", "WeightUnit"))))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(get("/api/v1/quantities/history/type/LengthUnit"))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO[] dtos = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO[].class);
        assertEquals(1, dtos.length);
        assertEquals("LengthUnit", dtos[0].getThisMeasurementType());
    }

    // ----------------------------------------------------------------
    // Count
    // ----------------------------------------------------------------
    @Test
    @Order(10)
    @WithMockUser
    void givenAddOperations_whenCount_shouldReturnCorrectCount() throws Exception {
        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit", 12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        2.0, "FEET", "LengthUnit", 24.0, "INCH", "LengthUnit"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/quantities/count/ADD"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));
    }

    // ----------------------------------------------------------------
    // Error history
    // ----------------------------------------------------------------
    @Test
    @Order(11)
    @WithMockUser
    void givenIncompatibleTypes_whenAdd_shouldSaveErrorAndReturnIt() throws Exception {
        // This will produce an error entity (different measurement types)
        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FEET", "LengthUnit",
                        1.0, "KILOGRAM", "WeightUnit"))))
                .andExpect(status().isOk()); // error is captured in DTO, not thrown

        MvcResult result = mockMvc.perform(get("/api/v1/quantities/history/errored"))
                .andExpect(status().isOk())
                .andReturn();

        QuantityMeasurementDTO[] dtos = objectMapper.readValue(
                result.getResponse().getContentAsString(), QuantityMeasurementDTO[].class);
        assertTrue(dtos.length >= 1);
        assertTrue(dtos[0].isError());
    }

    // ----------------------------------------------------------------
    // Validation – invalid unit returns 400
    // ----------------------------------------------------------------
    @Test
    @Order(12)
    @WithMockUser
    void givenInvalidUnit_whenAdd_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/quantities/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildInput(
                        1.0, "FOOT", "LengthUnit",   // invalid
                        12.0, "INCH", "LengthUnit"))))
                .andExpect(status().isBadRequest());
    }

    // ----------------------------------------------------------------
    // Actuator health
    // ----------------------------------------------------------------
    @Test
    @Order(13)
    @WithMockUser
    void actuatorHealth_shouldReturnUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    // ----------------------------------------------------------------
    private QuantityInputDTO buildInput(
            double v1, String u1, String m1,
            double v2, String u2, String m2) {
        return new QuantityInputDTO(
                new QuantityDTO(v1, u1, m1),
                new QuantityDTO(v2, u2, m2));
    }
}
