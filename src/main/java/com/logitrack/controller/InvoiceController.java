package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.AuthUser;
import com.logitrack.service.InvoiceService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {

	private final InvoiceService invoiceService;

	@GetMapping
	public String listInvoices(@AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("invoices", invoiceService.listFor(me));
		return "invoice/list";
	}

	@GetMapping("/{id}")
	public String viewInvoice(@PathVariable Long id, @AuthenticationPrincipal AuthUser me, Model map) {
		map.addAttribute("invoice", invoiceService.getForViewer(id, me));
		return "invoice/view";
	}

	// simulated payment - no payment gateway in this project
	@PostMapping("/{id}/pay")
	public String pay(@PathVariable Long id, @AuthenticationPrincipal AuthUser me, RedirectAttributes flash) {
		try {
			flash.addFlashAttribute("msg", invoiceService.markPaid(id, me));
		} catch (BusinessRuleException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/invoices/" + id;
	}
}
