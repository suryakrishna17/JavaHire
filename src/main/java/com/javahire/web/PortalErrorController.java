package com.javahire.web;

import com.javahire.ui.ErrorView;
import com.javahire.ui.LayoutView.PageContext;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PortalErrorController implements ErrorController {

    @RequestMapping(value = "/error", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> handleError(HttpServletRequest req, Authentication auth, CsrfToken csrf) {
        Object statusAttr = req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int code = statusAttr instanceof Integer i ? i : 500;
        HttpStatus status = HttpStatus.resolve(code);
        String title = status != null ? status.getReasonPhrase() : "Error";
        String msg = switch (code) {
            case 404 -> "We couldn't find the page you requested.";
            case 403 -> "You don't have permission to view this page.";
            default -> "An unexpected error occurred. Please try again.";
        };
        PageContext ctx = new PageContext(title, auth, csrf, null, null);
        return ResponseEntity.status(code)
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(ErrorView.render(ctx, code, title, msg));
    }
}
