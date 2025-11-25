package com.reliaquest.api.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResponseWrapperTest {

    @Test
    void testResponseWrapperValidData() {
        ResponseWrapper<String> response = new ResponseWrapper<>();
        response.setData("Test Data");
        response.setStatus("SUCCESS");

        // Assertions
        assertEquals("Test Data", response.getData());
        assertEquals("SUCCESS", response.getStatus());
    }

    @Test
    void testResponseWrapperWithNullData() {
        ResponseWrapper<String> response = new ResponseWrapper<>();
        response.setData(null);
        response.setStatus("FAILED");

        // Assertions
        assertNull(response.getData());
        assertEquals("FAILED", response.getStatus());
    }

    @Test
    void testResponseWrapperEmptyInitialization() {
        ResponseWrapper<Object> response = new ResponseWrapper<>();

        // Assertions
        assertNull(response.getData());
        assertNull(response.getStatus());
    }
}
