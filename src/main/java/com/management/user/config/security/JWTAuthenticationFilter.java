package com.management.user.config.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.management.user.util.JWTUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private TheatreUserDetailsService theatreUserDetailsService;   

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		 String authHeader = request.getHeader("Authorization");

	        if (authHeader != null && authHeader.startsWith("Bearer ")) {
	            String token = authHeader.substring(7);

	            try {
	                String username = jwtUtil.extractUsername(token);

	                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
	                    UserDetails userDetails = theatreUserDetailsService.loadUserByUsername(username);

	                    if (jwtUtil.validateToken(token, userDetails)) {
	                        UsernamePasswordAuthenticationToken authToken =
	                                new UsernamePasswordAuthenticationToken(
	                                        userDetails, null, userDetails.getAuthorities());
	                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
	                        SecurityContextHolder.getContext().setAuthentication(authToken);
	                    }
	                }
	            } catch (Exception e) {
	                System.err.println("JWT Authentication failed: " + e.getMessage());
	            }
	        }
	        
	        filterChain.doFilter(request, response);		
	}
}