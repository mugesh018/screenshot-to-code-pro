package com.screenshot2code.vision;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.screenshot2code.dto.GenerationDtos.GeneratedCode;
import com.screenshot2code.exception.ApiException;

import org.springframework.http.HttpStatus;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

abstract class HttpVisionProvider implements VisionProvider {

    protected final ObjectMapper mapper = new ObjectMapper();

    protected final HttpClient client =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(15))
                    .build();

    protected String imageData(byte[] image, String mime) {
        return "data:"
                + mime
                + ";base64,"
                + Base64.getEncoder().encodeToString(image);
    }

    protected GeneratedCode parse(String json, String provider) {

        try {
            JsonNode root = mapper.readTree(json);

            String text = null;

            // OpenAI response format
            JsonNode openAiText =
                    root.at("/choices/0/message/content");

            if (!openAiText.isMissingNode()
                    && !openAiText.isNull()) {

                text = openAiText.asText();
            }

            // Anthropic response format
            if (text == null || text.isBlank()) {

                JsonNode anthropicText =
                        root.at("/content/0/text");

                if (!anthropicText.isMissingNode()
                        && !anthropicText.isNull()) {

                    text = anthropicText.asText();
                }
            }

            // Gemini response format
            if (text == null || text.isBlank()) {

                JsonNode geminiText =
                        root.at(
                                "/candidates/0/content/parts/0/text"
                        );

                if (!geminiText.isMissingNode()
                        && !geminiText.isNull()) {

                    text = geminiText.asText();
                }
            }

            if (text == null || text.isBlank()) {

                throw new IllegalStateException(
                        "Provider returned no text content."
                );
            }

            return parseCode(text, provider);

        } catch (ApiException e) {

            throw e;

        } catch (Exception e) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Vision provider returned an invalid response."
            );
        }
    }

    protected GeneratedCode parseCode(
            String raw,
            String provider) {

        if (raw == null || raw.isBlank()) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "AI returned an empty response."
            );
        }

        String cleaned = cleanResponse(raw);

        JsonNode root = null;

        // Try parsing the complete response first.
        try {

            root = mapper.readTree(cleaned);

        } catch (Exception ignored) {
            // Try extracting JSON below.
        }

        // If parsing failed, extract the JSON object.
        if (root == null) {

            String extracted =
                    extractJsonObject(cleaned);

            if (extracted != null) {

                try {

                    root = mapper.readTree(extracted);

                } catch (Exception ignored) {
                    // Handled below.
                }
            }
        }

        if (root == null || !root.isObject()) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "AI output was not valid JSON code."
            );
        }

        String html =
                root.path("html").asText("");

        String css =
                root.path("css").asText("");

        String javascript =
                root.path("javascript").asText("");

        if (html.isBlank() && css.isBlank()) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "AI returned JSON but no HTML/CSS code."
            );
        }

        return new GeneratedCode(
                html,
                css,
                javascript,
                provider
        );
    }

    private String cleanResponse(String raw) {

        String cleaned = raw.trim();

        // Remove Markdown code fences.
        cleaned = cleaned
                .replace("```json", "")
                .replace("```JSON", "")
                .replace("```", "")
                .trim();

        // Remove text appearing before the JSON object.
        int firstBrace =
                cleaned.indexOf('{');

        if (firstBrace > 0) {

            cleaned =
                    cleaned.substring(firstBrace);
        }

        return cleaned.trim();
    }

    private String extractJsonObject(String text) {

        int start =
                text.indexOf('{');

        if (start < 0) {
            return null;
        }

        int depth = 0;

        boolean insideString = false;

        boolean escaped = false;

        for (int i = start; i < text.length(); i++) {

            char c = text.charAt(i);

            if (escaped) {

                escaped = false;

                continue;
            }

            if (c == '\\' && insideString) {

                escaped = true;

                continue;
            }

            if (c == '"') {

                insideString = !insideString;

                continue;
            }

            if (insideString) {
                continue;
            }

            if (c == '{') {

                depth++;

            } else if (c == '}') {

                depth--;

                if (depth == 0) {

                    return text.substring(
                            start,
                            i + 1
                    );
                }
            }
        }

        return null;
    }

    protected String post(
            String url,
            String apiKey,
            String body) {

        try {

            HttpRequest request =
                    HttpRequest.newBuilder(
                            URI.create(url)
                    )
                    .timeout(Duration.ofSeconds(90))
                    .header(
                            "Content-Type",
                            "application/json"
                    )
                    .header(
                            "Authorization",
                            "Bearer " + apiKey
                    )
                    .POST(
                            HttpRequest.BodyPublishers
                                    .ofString(body)
                    )
                    .build();

            HttpResponse<String> response =
                    client.send(
                            request,
                            HttpResponse.BodyHandlers
                                    .ofString()
                    );

            if (response.statusCode() / 100 != 2) {

                throw new ApiException(
                        HttpStatus.BAD_GATEWAY,
                        "Vision provider request failed (HTTP "
                                + response.statusCode()
                                + ")."
                );
            }

            return response.body();

        } catch (ApiException e) {

            throw e;

        } catch (Exception e) {

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not reach vision provider."
            );
        }
    }
}