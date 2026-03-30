package com.example.identityservice.service;

import com.example.identityservice.dto.AuthResponse;
import com.example.identityservice.dto.LoginRequest;
import com.example.identityservice.dto.SignupRequest;
import com.example.identityservice.entity.User;
import com.example.identityservice.repo.UserRepository;
import com.example.identityservice.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	UserRepository userRepository;

	@Mock
	PasswordEncoder passwordEncoder;

	@Mock
	JwtUtil jwtUtil;

	@InjectMocks
	AuthService authService;

	@Test
	void signup_success_returnsJwt() {
		SignupRequest request = new SignupRequest("Nitish", "nitin@example.com", "9999999999", "Password1!");

		when(userRepository.existsByEmail(request.email())).thenReturn(false);
		when(passwordEncoder.encode(request.password())).thenReturn("hashed-pass");
		when(jwtUtil.generateToken(eq(request.email()), anyList())).thenReturn("token-123");

		AuthResponse response = authService.signup(request);

		assertEquals("token-123", response.token());

		ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(captor.capture());
		assertEquals(request.email(), captor.getValue().getEmail());
		assertEquals("hashed-pass", captor.getValue().getPasswordHash());
		assertTrue(captor.getValue().getRoles().contains("ROLE_USER"));
	}

	@Test
	void login_invalidPassword_throws() {
		User user = new User();
		user.setEmail("nitin@example.com");
		user.setStatus(User.UserStatus.ACTIVE);
		user.setPasswordHash("hashed-pass");

		when(userRepository.findByEmail("nitin@example.com")).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("wrong", "hashed-pass")).thenReturn(false);

		LoginRequest request = new LoginRequest("nitin@example.com", "wrong");

		assertThrows(IllegalArgumentException.class, () -> authService.login(request));
		verify(jwtUtil, never()).generateToken(anyString(), anyList());
	}
}

