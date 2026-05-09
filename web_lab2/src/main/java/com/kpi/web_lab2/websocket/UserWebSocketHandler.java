package com.kpi.web_lab2.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class UserWebSocketHandler extends TextWebSocketHandler {

	private final UserSessionStore sessionStore;

	public UserWebSocketHandler(UserSessionStore sessionStore) {
		this.sessionStore = sessionStore;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) {
		sessionStore.addSession(session);
		System.out.println("[Server] New session: " + session.getId());
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) {
		String payload = message.getPayload();
		UserSession userSession = sessionStore.getSession(session.getId());

		if (userSession != null && payload.startsWith("SUBSCRIBE ")) {
			String symbol = payload.replace("SUBSCRIBE ", "").trim();
			userSession.subscribe(symbol);
			System.out.println("[Server] User " + session.getId() + " subscribed to " + symbol);
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		sessionStore.removeSession(session.getId());
		System.out.println("[Server] Session closed: " + session.getId());
	}
}