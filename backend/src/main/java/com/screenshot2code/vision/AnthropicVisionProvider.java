package com.screenshot2code.vision;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.screenshot2code.dto.GenerationDtos.GeneratedCode;
import com.screenshot2code.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class AnthropicVisionProvider extends HttpVisionProvider {
    private final String key, model;
    public AnthropicVisionProvider(@Value("${app.vision.anthropic.api-key:}") String key,@Value("${app.vision.anthropic.model:claude-3-5-sonnet-latest}") String model){this.key=key;this.model=model;}
    public String name(){return "ANTHROPIC";}
    public GeneratedCode generate(byte[] image,String mime){
        if(key.isBlank()) throw new IllegalStateException("ANTHROPIC_API_KEY is not configured.");
        try{
            var mapper=new ObjectMapper(); var root=mapper.createObjectNode().put("model",model).put("max_tokens",5000); var content=root.putArray("messages").addObject().put("role","user").putArray("content"); content.addObject().put("type","text").put("text","Analyze this UI screenshot and return ONLY JSON with keys html, css, javascript. No markdown."); content.addObject().put("type","image").putObject("source").put("type","base64").put("media_type",mime).put("data",java.util.Base64.getEncoder().encodeToString(image));
            var req=java.net.http.HttpRequest.newBuilder(java.net.URI.create("https://api.anthropic.com/v1/messages")).header("Content-Type","application/json").header("x-api-key",key).header("anthropic-version","2023-06-01").timeout(java.time.Duration.ofSeconds(90)).POST(java.net.http.HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(root))).build(); var res=client.send(req,java.net.http.HttpResponse.BodyHandlers.ofString()); if(res.statusCode()/100!=2) throw new ApiException(HttpStatus.BAD_GATEWAY,"Anthropic request failed (HTTP "+res.statusCode()+")."); return parse(res.body(),name());
        }catch(ApiException e){throw e;}catch(Exception e){throw new ApiException(HttpStatus.BAD_GATEWAY,"Could not reach Anthropic.");}
    }
}
