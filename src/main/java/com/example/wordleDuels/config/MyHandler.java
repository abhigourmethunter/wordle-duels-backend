package com.example.wordleDuels.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.wordleDuels.entity.GameMessage;
import com.example.wordleDuels.entity.GameMessageType;
import com.example.wordleDuels.entity.GuessResult;
import com.example.wordleDuels.entity.GuessResultType;
import com.example.wordleDuels.entity.Player;
import com.example.wordleDuels.entity.User;
import com.example.wordleDuels.game.GameManager;
import com.example.wordleDuels.repository.UserRepository;
import com.example.wordleDuels.service.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;


@Component
public class MyHandler implements WebSocketHandler {

	private final ObjectMapper objectMapper = new ObjectMapper();
	
	private final SessionManager sessionManager;
	private final UserRepository userRepo;
	private final GameManager gameManager;

	public MyHandler(GameManager gameManager, UserRepository userRepo, SessionManager sessionManager) {
		super();
		this.userRepo = userRepo;
		this.gameManager = gameManager;
		this.sessionManager = sessionManager;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		System.out.println("Connection established: " + session.getId());
		session.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.UPDATE, "connection established!!!"))));
		sessionManager.addSession(session);
	}

	@Override
	public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
		String payload = message.getPayload().toString();

		GameMessage gameMessage = objectMapper.readValue(payload, GameMessage.class);
		
		switch(gameMessage.getType()) {
		
		case START_GAME:
			
			System.out.println("Game start request from " + session.getId() + " recieved");
			String username = (String) session.getAttributes().get("username");
			
		    Optional<User> optionalUser = userRepo.findByUserName(username);
		    if (optionalUser.isEmpty()) {
		        throw new UsernameNotFoundException("User not found: " + username);
		    }
		    User user = optionalUser.get();
			
			Player p = Player.fromUser(user);
			
			if(sessionManager.isPlayerOnline(p.getPlayerId())) {
				try {
					session.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.UPDATE, "Already in a Game or looking for one!!!"))));
				} catch (IOException e) {
					e.printStackTrace();
				}
				return;
			}
			sessionManager.updatePlayerSessionMaps(p, session);
			sessionManager.sendMessageToPlayer(p.getPlayerId(), new GameMessage(GameMessageType.UPDATE, "looking for game!!!"));
			gameManager.startGame(p);
			break;
			
		case GUESS:
			if(sessionManager.isSessionAPlayer(session.getId())) {
				gameManager.makeGuess(sessionManager.getPlayerIdBySessionId(session.getId()), gameMessage.getMessage());
			}
			break;
		
		case RESIGN:
			gameManager.playerResigned(sessionManager.getPlayerIdBySessionId(session.getId()));
			break;
		
		default:
			System.out.println("invalid message type: " + gameMessage.getType());
			break;
		}
	}

	@Override
	public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
		System.err.println("Error in session " + session.getId() + ": " + exception.getMessage());
	}

	public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
		sessionManager.removeSession(session.getId());
		System.out.println("Connection closed: " + session.getId());
	}

	@Override
	public boolean supportsPartialMessages() {
		return false;
	}

}
