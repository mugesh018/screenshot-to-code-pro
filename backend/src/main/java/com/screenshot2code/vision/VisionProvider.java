package com.screenshot2code.vision;

import com.screenshot2code.dto.GenerationDtos.GeneratedCode;

public interface VisionProvider {
    String name();
    GeneratedCode generate(byte[] image, String mimeType);
}
