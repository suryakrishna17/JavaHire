package com.javahire.web;

import com.javahire.service.ResourceException;
import com.javahire.ui.ErrorView;
import com.javahire.ui.LayoutView.PageContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice(basePackages = "com.javahire.web")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceException.class)
    public ResponseEntity<String> handleResource(ResourceException ex, Authentication auth, CsrfToken csrf) {
        PageContext ctx = new PageContext(ex.getStatus().getReasonPhrase(), auth, csrf, null, null);
        return WebSupport.html(ex.getStatus(), ErrorView.render(ctx, ex.getStatus().value(), ex.getStatus().getReasonPhrase(), ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleDenied(Authentication auth, CsrfToken csrf) {
        PageContext ctx = new PageContext("Access Denied", auth, csrf, null, null);
        return WebSupport.html(HttpStatus.FORBIDDEN, ErrorView.render(ctx, 403, "Access Denied", "You don't have permission to view this page."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleMaxUpload(Authentication auth, CsrfToken csrf) {
        PageContext ctx = new PageContext("File Too Large", auth, csrf, null, null);
        return WebSupport.html(HttpStatus.BAD_REQUEST, ErrorView.render(ctx, 400, "File Too Large", "Uploaded resume must be 5 MB or smaller."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleUnexpected(Exception ex, Authentication auth, CsrfToken csrf) {
        log.error("Unhandled MVC exception", ex);
        PageContext ctx = new PageContext("Error", auth, csrf, null, null);
        return WebSupport.html(HttpStatus.INTERNAL_SERVER_ERROR, ErrorView.render(ctx, 500, "Something Went Wrong", "An unexpected server error occurred. Please try again."));
    }
}
