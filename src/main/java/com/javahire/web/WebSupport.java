package com.javahire.web;

import com.javahire.ui.LayoutView.PageContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.util.Map;

final class WebSupport {

    private static final MediaType HTML_UTF8 = MediaType.parseMediaType("text/html;charset=UTF-8");

    private WebSupport() {}

    static PageContext ctx(String title, HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        String success = null;
        String error = null;
        Map<String, ?> flash = RequestContextUtils.getInputFlashMap(req);
        if (flash != null) {
            Object s = flash.get("success");
            Object e = flash.get("error");
            if (s != null) success = s.toString();
            if (e != null) error = e.toString();
        }
        return new PageContext(title, auth, csrf, success, error);
    }

    static PageContext ctxWithError(String title, Authentication auth, CsrfToken csrf, String error) {
        return new PageContext(title, auth, csrf, null, error);
    }

    static ResponseEntity<String> html(String body) {
        return ResponseEntity.ok().contentType(HTML_UTF8).body(body);
    }

    static ResponseEntity<String> html(HttpStatus status, String body) {
        return ResponseEntity.status(status).contentType(HTML_UTF8).body(body);
    }
}
