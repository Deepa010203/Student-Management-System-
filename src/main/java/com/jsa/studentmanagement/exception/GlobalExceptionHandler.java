package com.jsa.studentmanagement.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;   // ✅ IMPORTANT
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CsrfException.class)
    public String handleCsrf(CsrfException ex, RedirectAttributes redirectAttributes) {

        log.warn("CSRF validation failed", ex);

        redirectAttributes.addFlashAttribute(
                "message",
                "Session expired, please log in again."
        );

        return "redirect:/login";
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {

        log.error("Unexpected error occurred", ex);

        model.addAttribute("message", "Something went wrong!");

        return "error";
    }
}