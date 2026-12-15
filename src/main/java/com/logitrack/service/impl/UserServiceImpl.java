package com.logitrack.service.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.dto.UserForm;
import com.logitrack.entities.User;
import com.logitrack.enums.Role;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.repository.UserRepository;
import com.logitrack.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public List<User> search(Role role, String keyword) {
		return userRepository.search(role, toLike(keyword));
	}

	@Override
	public List<User> activeByRole(Role role) {
		return userRepository.findByRoleAndStatusTrueOrderByFullName(role);
	}

	@Override
	public User getById(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid user id - user not found!"));
	}

	@Override
	public UserForm toForm(User user) {
		UserForm form = new UserForm();
		form.setId(user.getId());
		form.setFullName(user.getFullName());
		form.setEmail(user.getEmail());
		form.setPhone(user.getPhone());
		form.setCompanyName(user.getCompanyName());
		form.setCity(user.getCity());
		form.setRole(user.getRole());
		form.setStatus(user.isStatus());
		return form;
	}

	@Override
	@Transactional
	public User create(UserForm form) {
		String email = form.getEmail().trim().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			throw new BusinessRuleException("Email already registered!");
		}
		if (form.getPassword() == null || form.getPassword().length() < 6) {
			throw new BusinessRuleException("Password must be 6 to 20 characters");
		}
		User user = new User();
		copy(form, user);
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(form.getPassword()));
		return userRepository.save(user);
	}

	@Override
	@Transactional
	public User update(Long id, UserForm form) {
		User user = getById(id); // persistent entity
		String email = form.getEmail().trim().toLowerCase();
		if (userRepository.existsByEmailAndIdNot(email, id)) {
			throw new BusinessRuleException("Email already used by another account!");
		}
		copy(form, user);
		user.setEmail(email);
		if (form.getPassword() != null && !form.getPassword().isBlank()) {
			if (form.getPassword().length() < 6) {
				throw new BusinessRuleException("Password must be 6 to 20 characters");
			}
			user.setPassword(passwordEncoder.encode(form.getPassword()));
		}
		return user; // dirty checking fires the UPDATE on commit
	}

	@Override
	@Transactional
	public String deactivate(Long id, Long currentAdminId) {
		User user = getById(id);
		if (user.getId().equals(currentAdminId)) {
			throw new BusinessRuleException("You cannot deactivate your own account");
		}
		user.setStatus(false); // soft delete
		return "User " + user.getFullName() + " deactivated";
	}

	@Override
	@Transactional
	public String activate(Long id) {
		User user = getById(id);
		user.setStatus(true);
		return "User " + user.getFullName() + " activated";
	}

	private void copy(UserForm form, User user) {
		user.setFullName(form.getFullName().trim());
		user.setPhone(form.getPhone());
		user.setCompanyName(form.getCompanyName());
		user.setCity(form.getCity());
		user.setRole(form.getRole());
		user.setStatus(form.isStatus());
	}

	private String toLike(String keyword) {
		return (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim().toLowerCase() + "%";
	}
}
