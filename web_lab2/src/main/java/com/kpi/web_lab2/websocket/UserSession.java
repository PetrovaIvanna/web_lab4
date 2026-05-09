package com.kpi.web_lab2.websocket;

import org.springframework.web.socket.WebSocketSession;
import java.util.HashSet;
import java.util.Set;

public class UserSession {
	private final WebSocketSession session;
	private final Set<String> subscribedSymbols = new HashSet<>();

	public UserSession(WebSocketSession session) {
		this.session = session;
	}

	public WebSocketSession getSession() {
		return session;
	}

	public void subscribe(String symbol) {
		subscribedSymbols.add(symbol.toUpperCase());
	}

	public void unsubscribe(String symbol) {
		subscribedSymbols.remove(symbol.toUpperCase());
	}

	public boolean isSubscribedTo(String symbol) {
		return subscribedSymbols.contains(symbol.toUpperCase());
	}
}
