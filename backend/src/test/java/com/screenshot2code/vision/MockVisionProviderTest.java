package com.screenshot2code.vision;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MockVisionProviderTest {
    @Test void generatesDeterministicCode(){
        var result=new MockVisionProvider().generate(new byte[]{1,2,3},"image/png");
        assertTrue(result.html().contains("Pixel Studio"));
        assertTrue(result.css().contains(".hero"));
        assertEquals("MOCK",result.provider());
    }
}
