package com.screenshot2code.vision;

import com.screenshot2code.dto.GenerationDtos.GeneratedCode;
import org.springframework.stereotype.Component;

@Component
public class MockVisionProvider implements VisionProvider {
    public String name() { return "MOCK"; }
    public GeneratedCode generate(byte[] image, String mimeType) {
        String html = "<main class=\"hero\"><nav><strong>Pixel Studio</strong><a href=\"#features\">Features</a><a href=\"#about\">About</a><button>Get started</button></nav><section><div><span>AI DESIGN TOOL</span><h1>Build interfaces from a screenshot.</h1><p>Generated instantly from your visual reference. Edit the code and preview it live.</p><button class=\"primary\">Start building</button></div><div class=\"card\"><div class=\"dot\"></div><div class=\"line wide\"></div><div class=\"line\"></div><div class=\"line\"></div></div></section></main>";
        String css = ":root{font-family:Inter,system-ui,sans-serif;color:#101317;background:#f7f4ee}*{box-sizing:border-box}body{margin:0}.hero{min-height:100vh;padding:28px 7%;background:linear-gradient(135deg,#f7f4ee,#e9f5f1)}nav{display:flex;align-items:center;gap:28px}nav strong{font-size:20px;margin-right:auto}nav a{color:#5d646a;text-decoration:none}button{border:0;border-radius:10px;padding:11px 16px;background:#101317;color:white}section{display:grid;grid-template-columns:1.1fr .9fr;gap:70px;align-items:center;max-width:1100px;margin:12vh auto}span{letter-spacing:.18em;font-size:12px;color:#c17a16}h1{font-size:clamp(44px,7vw,78px);line-height:.95;margin:18px 0}p{font-size:18px;line-height:1.6;color:#5d646a;max-width:560px}.primary{background:#d8922e;margin-top:10px}.card{height:360px;border:1px solid #d5ded9;border-radius:24px;background:white;padding:45px;box-shadow:0 24px 60px #10231b18}.dot{width:52px;height:52px;border-radius:14px;background:#43a38f;margin-bottom:50px}.line{height:14px;width:70%;background:#e9ecea;border-radius:7px;margin:18px 0}.line.wide{width:92%;height:28px}";
        return new GeneratedCode(html, css, "document.querySelector('.primary')?.addEventListener('click',()=>alert('Prototype generated successfully!'));", name());
    }
}
