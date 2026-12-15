package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.logitrack.dto.UserForm;
import com.logitrack.enums.Role;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.AuthUser;
import com.logitrack.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Admin - full CRUD on users (entity 1 of 2 with Thymeleaf CRUD).
 */
@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

	private final UserService userService;

	@GetMapping
	public String listUsers(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Role role, Model map) {
		map.addAttribute("users", userService.search(role, keyword));
		map.addAttribute("keyword", keyword);
		map.addAttribute("role", role);
		map.addAttribute("roles", Role.values());
		return "admin/users/list";
	}

	@GetMapping("/add")
	public String renderAddForm(Model map) {
		map.addAttribute("userForm", new UserForm());
		return showForm(map, "/admin/users/add", "Add User");
	}

	@PostMapping("/add")
	public String processAddForm(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result,
			Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			return showForm(map, "/admin/users/add", "Add User");
		}
		try {
			userService.create(form);
		} catch (BusinessRuleException e) {
			result.reject("user.add", e.getMessage());
			return showForm(map, "/admin/users/add", "Add User");
		}
		flash.addFlashAttribute("msg", "User added successfully");
		return "redirect:/admin/users";
	}

	@GetMapping("/edit/{userId}")
	public String renderEditForm(@PathVariable Long userId, Model map) {
		map.addAttribute("userForm", userService.toForm(userService.getById(userId)));
		return showForm(map, "/admin/users/edit/" + userId, "Edit User");
	}

	@PostMapping("/edit/{userId}")
	public String processEditForm(@PathVariable Long userId, @Valid @ModelAttribute("userForm") UserForm form,
			BindingResult result, Model map, RedirectAttributes flash) {
		if (result.hasErrors()) {
			return showForm(map, "/admin/users/edit/" + userId, "Edit User");
		}
		try {
			userService.update(userId, form);
		} catch (BusinessRuleException e) {
			result.reject("user.edit", e.getMessage());
			return showForm(map, "/admin/users/edit/" + userId, "Edit User");
		}
		flash.addFlashAttribute("msg", "User updated successfully");
		return "redirect:/admin/users";
	}

	// soft delete (status = false), same as the class demo
	@GetMapping("/delete/{userId}")
	public String deleteUser(@PathVariable Long userId, @AuthenticationPrincipal AuthUser me,
			RedirectAttributes flash) {
		try {
			flash.addFlashAttribute("msg", userService.deactivate(userId, me.getId()));
		} catch (BusinessRuleException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/users";
	}

	@GetMapping("/activate/{userId}")
	public String activateUser(@PathVariable Long userId, RedirectAttributes flash) {
		flash.addFlashAttribute("msg", userService.activate(userId));
		return "redirect:/admin/users";
	}

	private String showForm(Model map, String action, String title) {
		map.addAttribute("formAction", action);
		map.addAttribute("formTitle", title);
		map.addAttribute("roles", Role.values());
		return "admin/users/form";
	}
}
