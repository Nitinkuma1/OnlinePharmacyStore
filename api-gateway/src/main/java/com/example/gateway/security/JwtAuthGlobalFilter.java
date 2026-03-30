package com.example.gateway.security;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

// @Component marks this class as a managed Spring bean.
@Component
public class JwtAuthGlobalFilter implements GlobalFilter {

	private final JwtUtil jwtUtil;

	public JwtAuthGlobalFilter(JwtUtil jwtUtil) {
		this.jwtUtil = jwtUtil;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();

		// Public endpoints
		if (path.startsWith("/api/auth/")
				|| path.startsWith("/v3/api-docs") 
				|| path.startsWith("/swagger-ui")
				|| path.startsWith("/swagger-config")
				|| path.startsWith("/identity/v3/api-docs")
				|| path.startsWith("/catalog/v3/api-docs")
				|| path.startsWith("/orders/v3/api-docs")
				|| path.startsWith("/admin/v3/api-docs")
				|| path.contains("/v3/api-docs")
				|| path.startsWith("/webjars/")) {
			return chain.filter(exchange);
		}

		String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		String token = authHeader.substring("Bearer ".length());
		if (!jwtUtil.isTokenValid(token)) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		return chain.filter(exchange);
	}
}

