package com.logitrack.service;

import java.util.List;

import com.logitrack.dto.UserForm;
import com.logitrack.entities.User;
import com.logitrack.enums.Role;

public interface UserService {

	List<User> search(Role role, String keyword);

	List<User> activeByRole(Role role);

	User getById(Long id);

	UserForm toForm(User user);

	User create(UserForm form);

	User update(Long id, UserForm form);

	String deactivate(Long id, Long currentAdminId);

	String activate(Long id);
}
