package com.logitrack.service;

import com.logitrack.dto.SignUpForm;
import com.logitrack.entities.User;

public interface AuthService {

	User authenticate(String email, String password);

	User signUp(SignUpForm form);
}
