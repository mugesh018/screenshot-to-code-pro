package com.screenshot2code.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "projects")
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser owner;
    @Column(nullable = false, length = 120)
    private String name;
    @Lob @Column(nullable = false, columnDefinition = "CLOB")
    private String html;
    @Lob @Column(nullable = false, columnDefinition = "CLOB")
    private String css;
    @Lob @Column(nullable = false, columnDefinition = "CLOB")
    private String javascript;
    @Column(length = 20, nullable = false)
    private String provider;
    @Column(length = 100)
    private String screenshotMimeType;
    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getId() { return id; }
    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHtml() { return html; }
    public void setHtml(String html) { this.html = html; }
    public String getCss() { return css; }
    public void setCss(String css) { this.css = css; }
    public String getJavascript() { return javascript; }
    public void setJavascript(String javascript) { this.javascript = javascript; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getScreenshotMimeType() { return screenshotMimeType; }
    public void setScreenshotMimeType(String screenshotMimeType) { this.screenshotMimeType = screenshotMimeType; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void touch() { this.updatedAt = Instant.now(); }
}
