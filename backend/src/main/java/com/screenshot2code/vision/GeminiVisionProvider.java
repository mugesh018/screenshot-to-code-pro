package com.screenshot2code.vision;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.screenshot2code.dto.GenerationDtos.GeneratedCode;
import com.screenshot2code.exception.ApiException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

/**
 * Gemini vision provider.
 *
 * Sends a UI screenshot to Gemini and converts the generated
 * response into the application's GeneratedCode object.
 */
@Component
public class GeminiVisionProvider extends HttpVisionProvider {

    private static final String API_BASE =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    private final String key;
    private final String model;

    private final ObjectMapper mapper = new ObjectMapper();

    public GeminiVisionProvider(
            @Value("${app.vision.gemini.api-key:}") String key,
            @Value("${app.vision.gemini.model:gemini-3.6-flash}") String model) {

        this.key = key;
        this.model = model;
    }

    @Override
    public String name() {
        return "GEMINI";
    }

    /**
     * Sends the screenshot to Gemini and generates HTML/CSS/JavaScript.
     */
    @Override
    public GeneratedCode generate(
            byte[] image,
            String mime) {

        if (key == null || key.isBlank()) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini API key is not configured."
            );
        }

        if (image == null || image.length == 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Screenshot image is empty."
            );
        }

        try {

            String requestBody =
                    buildRequest(image, mime);

            String url =
                    API_BASE
                            + model
                            + ":generateContent?key="
                            + key;

            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .timeout(
                                    Duration.ofSeconds(120)
                            )
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(requestBody)
                            )
                            .build();

            HttpResponse<String> response =
                    client.send(
                            request,
                            HttpResponse.BodyHandlers
                                    .ofString()
                    );

            if (response.statusCode() / 100 != 2) {

                String error =
                        extractGeminiError(
                                response.body()
                        );

                throw new ApiException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini request failed (HTTP "
                                + response.statusCode()
                                + "): "
                                + error
                );
            }

            String generatedText =
                    extractGeneratedText(
                            response.body()
                    );

            if (generatedText == null
                    || generatedText.isBlank()) {

                throw new ApiException(
                        HttpStatus.BAD_GATEWAY,
                        "Gemini returned no generated content."
                );
            }

            /*
             * HttpVisionProvider handles:
             * - Markdown code fences
             * - Extra explanatory text
             * - JSON extraction
             * - HTML/CSS/JS validation
             */
            return parseCode(
                    generatedText,
                    name()
            );

        } catch (ApiException e) {

            throw e;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Gemini request was interrupted."
            );

        } catch (Exception e) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not reach Gemini: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Builds Gemini's multimodal request.
     */
    private String buildRequest(
            byte[] image,
            String mime)
            throws Exception {

        ObjectNodeBuilder builder =
                new ObjectNodeBuilder(mapper);

        builder.addText(
                """
                Analyze the provided website or UI screenshot.

                Recreate the interface as accurately as possible.

                Carefully identify:
                - Navigation bars
                - Logos
                - Headings
                - Paragraphs
                - Buttons
                - Cards
                - Images
                - Colors
                - Borders
                - Spacing
                - Typography
                - Backgrounds
                - Alignment
                - Sections
                - Responsive layout

                Generate a complete responsive webpage.

                Return ONLY a valid JSON object with exactly
                these three keys:

                {
                  "html": "...",
                  "css": "...",
                  "javascript": "..."
                }

                The HTML should contain the page structure.

                The CSS should contain all required styling.

                The JavaScript should contain only necessary
                interactive behavior.

                Do not use Markdown.

                Do not use ```json.

                Do not add explanations.

                Do not add any keys other than:
                html, css, javascript.
                """
        );

        builder.addImage(
                mime,
                Base64.getEncoder()
                        .encodeToString(image)
        );

        return builder.toJson();
    }

    /**
     * Extracts generated text from Gemini's response.
     */
    private String extractGeneratedText(
            String response)
            throws Exception {

        JsonNode root =
                mapper.readTree(response);

        JsonNode text =
                root.at(
                        "/candidates/0/content/parts/0/text"
                );

        if (text.isMissingNode()
                || text.isNull()) {

            return null;
        }

        return text.asText();
    }

    /**
     * Extracts Google's error message.
     */
    private String extractGeminiError(
            String response) {

        try {

            JsonNode root =
                    mapper.readTree(response);

            JsonNode message =
                    root.at("/error/message");

            if (!message.isMissingNode()
                    && !message.isNull()
                    && !message.asText().isBlank()) {

                return message.asText();
            }

        } catch (Exception ignored) {
            // Use generic message below.
        }

        return "Unknown Gemini API error.";
    }

    /**
     * Small helper for constructing Gemini JSON requests.
     */
    private static class ObjectNodeBuilder {

        private final ObjectMapper mapper;

        private final com.fasterxml.jackson.databind.node.ObjectNode root;

        private final com.fasterxml.jackson.databind.node.ArrayNode parts;

        ObjectNodeBuilder(ObjectMapper mapper) {

            this.mapper = mapper;

            this.root =
                    mapper.createObjectNode();

            var contents =
                    root.putArray("contents");

            var content =
                    contents.addObject();

            this.parts =
                    content.putArray("parts");
        }

        void addText(String text) {

            parts.addObject()
                    .put("text", text);
        }

        void addImage(
                String mime,
                String base64) {

            var imagePart =
                    parts.addObject();

            imagePart
                    .putObject("inline_data")
                    .put("mime_type", mime)
                    .put("data", base64);
        }

        String toJson() throws Exception {

            return mapper.writeValueAsString(root);
        }
    }
}