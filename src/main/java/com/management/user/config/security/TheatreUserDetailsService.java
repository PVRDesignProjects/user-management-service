package com.management.user.config.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.management.user.model.User;
import com.management.user.repository.UserRepository;

@Service
public class TheatreUserDetailsService implements UserDetailsService {

	private UserRepository userRepository;

	public TheatreUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
				.password(user.getPasswordHash()) // must already be BCrypt hashed
				.roles(user.getRole().toUpperCase()) // "CUSTOMER", "PARTNER", etc.
				.build();
	}
}
