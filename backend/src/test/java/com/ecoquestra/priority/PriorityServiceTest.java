package com.ecoquestra.priority;

import com.ecoquestra.report.ReportRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class PriorityServiceTest {

    @Test
    void calculatesAndClassifiesPriority() {
        PriorityService service = new PriorityService(mock(ReportRepository.class));

        assertEquals(1.0, service.calculate(1.0, 10, 14, 1), 0.0001);
        assertEquals(PriorityLevel.CRITICAL, service.levelFor(1.0));
        assertEquals(PriorityLevel.MODERATE, service.levelFor(0.4));
        assertEquals(PriorityLevel.LOW, service.levelFor(0.399));
    }
}
