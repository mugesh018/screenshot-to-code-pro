package com.screenshot2code.vision;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.screenshot2code.dto.GenerationDtos.GeneratedCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiVisionProvider extends HttpVisionProvider {
    private final String key, model;
    public OpenAiVisionProvider(@Value("${app.vision.openai.api-key:}") String key, @Value("${app.vision.openai.model:gpt-4o-mini}") String model) { this.key=key; this.model=model; }
    public String name(){ return "OPENAI"; }
    public GeneratedCode generate(byte[] image, String mime) {
        if (key.isBlank()) throw new IllegalStateException("OPENAI_API_KEY is not configured.");
        try {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode root = mapper.createObjectNode();
            root.put("model", model);
            ArrayNode messages = root.putArray("messages");
            ObjectNode message = messages.addObject().put("role", "user");
            ArrayNode content = message.putArray("content");
            content.addObject().put("type", "text").put("text", prompt());
            content.addObject().put("type", "image_url").putObject("image_url").put("url", imageData(image, mime));
            return parse(post("https://api.openai.com/v1/chat/completions", key, mapper.writeValueAsString(root)), name());
        } catch (Exception e) { if (e instanceof RuntimeException r) throw r; throw new IllegalStateException("OpenAI request construction failed",e); }
    }
    private String prompt(){ return "Analyze this UI screenshot and return ONLY JSON with keys html, css, javascript. Recreate layout, typography, spacing, colors and responsive behavior. Do not include markdown fences."; }
}
