package com.qm.user;

import com.qm.user.model.ConversionHistory;
import com.qm.user.model.ConversionHistoryRequest;
import com.qm.user.repository.ConversionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC18 – Integration tests for user-service history persistence.
 */
@SpringBootTest
class HistoryControllerTest {

    @Autowired
    private ConversionHistoryRepository repository;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void givenHistory_whenSaved_shouldBeRetrievable() {
        ConversionHistory h = new ConversionHistory();
        h.setUserId(1L);
        h.setType("LENGTH");
        h.setFromUnit("km");
        h.setToUnit("miles");
        h.setInputValue(10.0);
        h.setOutputValue(6.21371);

        repository.save(h);

        List<ConversionHistory> results = repository.findByUserId(1L);
        assertEquals(1, results.size());
        assertEquals("LENGTH", results.get(0).getType());
        assertEquals(10.0, results.get(0).getInputValue());
    }

    @Test
    void givenMultipleTypes_whenFilterByType_shouldReturnCorrect() {
        ConversionHistory h1 = new ConversionHistory();
        h1.setUserId(1L); h1.setType("LENGTH");
        h1.setFromUnit("km"); h1.setToUnit("miles");
        h1.setInputValue(10); h1.setOutputValue(6.21);

        ConversionHistory h2 = new ConversionHistory();
        h2.setUserId(1L); h2.setType("WEIGHT");
        h2.setFromUnit("kg"); h2.setToUnit("lbs");
        h2.setInputValue(70); h2.setOutputValue(154.32);

        repository.save(h1);
        repository.save(h2);

        List<ConversionHistory> lengthOnly = repository.findByUserIdAndType(1L, "LENGTH");
        assertEquals(1, lengthOnly.size());
        assertEquals("LENGTH", lengthOnly.get(0).getType());
    }

    @Test
    void givenNoHistory_whenFindByUser_shouldReturnEmpty() {
        List<ConversionHistory> results = repository.findByUserId(999L);
        assertTrue(results.isEmpty());
    }
}
