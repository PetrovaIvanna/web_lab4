package com.kpi.web_lab2.websocket;

import com.kpi.web_lab2.JwtDecoder;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
public class WebSocketHandshakeInterceptor extends HttpSessionHandshakeInterceptor {

	private final JwtDecoder jwtDecoder;

	public WebSocketHandshakeInterceptor(JwtDecoder jwtDecoder) {
		this.jwtDecoder = jwtDecoder;
	}

	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
			Map<String, Object> attributes) {
		try {
			var token = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst("token");

			if (token == null || token.isEmpty()) {
				throw new IllegalArgumentException("Token is missing");
			}

			var claims = jwtDecoder.decodeToken(token);
			var userId = claims.getSubject();

			attributes.put("token", token);
			attributes.put("userId", userId);

			return super.beforeHandshake(request, response, wsHandler, attributes);

		} catch (Exception e) {
			System.err.println("Помилка авторизації WebSocket: " + e.getMessage());
			response.setStatusCode(HttpStatus.UNAUTHORIZED);
			return false;
		}
	}
}