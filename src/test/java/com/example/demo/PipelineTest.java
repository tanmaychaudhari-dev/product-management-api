package com.example.demo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PipelineTest {

    @Test
    void testPipelineFailure() {
        assertEquals(10, 20);
    }
}