package com.javahire.ui;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/**
 * Serves CSS theme and SVG favicon directly from pure Java definitions — zero static .css/.svg/.js/.html files.
 */
@RestController
public class AssetController {

    private static final MediaType TEXT_CSS = MediaType.parseMediaType("text/css;charset=UTF-8");
    private static final MediaType IMAGE_SVG = MediaType.parseMediaType("image/svg+xml;charset=UTF-8");

    @GetMapping("/css/app.css")
    public ResponseEntity<String> css() {
        return ResponseEntity.ok()
                .contentType(TEXT_CSS)
                .cacheControl(CacheControl.maxAge(Duration.ofHours(24)).cachePublic())
                .body(JavaHireTheme.CSS);
    }

    @GetMapping("/favicon.svg")
    public ResponseEntity<String> favicon() {
        return ResponseEntity.ok()
                .contentType(IMAGE_SVG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                .body(JavaHireIcons.FAVICON_SVG);
    }
}
