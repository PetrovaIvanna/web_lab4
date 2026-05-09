package com.kpi.web_lab2.binance;

import com.kpi.web_lab2.protobuf.CryptoMessage;
import com.kpi.web_lab2.websocket.UserSession;
import com.kpi.web_lab2.websocket.UserSessionStore;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import jakarta.annotation.PostConstruct;
import java.net.URI;

@Service
public class BinanceWebSocketStreamClient {

	private final String BINANCE_URL = "wss://stream.binance.com:9443/ws/btcusdt@trade/ethusdt@trade";

	private final UserSessionStore sessionStore;

	public BinanceWebSocketStreamClient(UserSessionStore sessionStore) {
		this.sessionStore = sessionStore;
	}

	@PostConstruct
	public void init() {
		StandardWebSocketClient client = new StandardWebSocketClient();

		client.execute(new TextWebSocketHandler() {
			@Override
			public void handleTextMessage(WebSocketSession session, TextMessage message) {
				try {
					JSONObject json = new JSONObject(message.getPayload());
					if (json.has("s") && json.has("p")) {
						String symbol = json.getString("s");
						String price = json.getString("p");

						CryptoMessage.CryptoUpdate protobufUpdate = CryptoMessage.CryptoUpdate.newBuilder()
								.setSymbol(symbol).setPrice(price).build();

						System.out.println("[Binance] Received " + symbol + ": " + price);

						byte[] protobufBytes = protobufUpdate.toByteArray();
						BinaryMessage binaryMessage = new BinaryMessage(protobufBytes);

						for (UserSession userSession : sessionStore.getAllSessions()) {
							if (userSession.isSubscribedTo(symbol) && userSession.getSession().isOpen()) {
								try {
									userSession.getSession().sendMessage(binaryMessage);
								} catch (Exception e) {
									System.err.println("Failed to send session message "
											+ userSession.getSession().getId() + ": " + e.getMessage());
								}
							}
						}
					}
				} catch (Exception e) {
					System.err.println("Binance message processing error: " + e.getMessage());
				}
			}
		}, null, URI.create(BINANCE_URL));
	}
}