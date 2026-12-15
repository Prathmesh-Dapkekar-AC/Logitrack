package com.logitrack.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.logitrack.security.AuthUser;

import lombok.extern.slf4j.Slf4j;

/**
 * Centralized exception handling for the Thymeleaf (MVC) controllers - shows an error page.
 */
@ControllerAdvice(annotations = Controller.class)
@Order(Ordered.LOWEST_PRECEDENCE)
@Slf4j
public class GlobalExceptionHandler {

	@ExceptionHandler({ ResourceNotFoundException.class, NoResourceFoundException.class })
	public ModelAndView handleNotFound(Exception e) {
		return errorPage("error", HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(AccessForbiddenException.class)
	public ModelAndView handleForbidden(AccessForbiddenException e) {
		return errorPage("access-denied", HttpStatus.FORBIDDEN, e.getMessage());
	}

	@ExceptionHandler(BusinessRuleException.class)
	public ModelAndView handleBusinessRule(BusinessRuleException e) {
		return errorPage("error", HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ModelAndView handleAny(Exception e) {
		log.error("Unexpected error", e);
		return errorPage("error", HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
	}

	private ModelAndView errorPage(String view, HttpStatus status, String message) {
		ModelAndView mv = new ModelAndView(view, status);
		mv.addObject("status", status.value());
		mv.addObject("message", message);
		// @ModelAttribute methods are not applied to exception views, so add the navbar user here
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof AuthUser me) {
			mv.addObject("me", me);
		}
		return mv;
	}
}
