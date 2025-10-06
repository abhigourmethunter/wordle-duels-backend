package com.example.wordleDuels.game;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.wordleDuels.entity.GameMessage;
import com.example.wordleDuels.entity.GameMessageType;
import com.example.wordleDuels.entity.GuessResult;
import com.example.wordleDuels.entity.GuessResultType;
import com.example.wordleDuels.entity.Player;
import com.example.wordleDuels.repository.UserRepository;
import com.example.wordleDuels.service.SessionManager;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class GameManager {
	private final ObjectMapper objectMapper = new ObjectMapper();
	
	private final WordBank wordBank;
	private final SessionManager sessionManager;
	private final UserRepository userRepo;

	private Map<String, UUID> playerToGame;
	private Map<UUID, Game> gameMap;
	private Queue<Player> waitQ;
	
	public GameManager(SessionManager sessionManager, WordBank wordBank, UserRepository userRepo) {
		super();
		this.sessionManager = sessionManager;
		this.userRepo = userRepo; 
		this.wordBank = wordBank;
		this.playerToGame = new ConcurrentHashMap<>();
		this.gameMap = new ConcurrentHashMap<>();
		this.waitQ = new LinkedList<>();
	}
	
	public void startGame(Player p) {
		WebSocketSession s;
		s = sessionManager.getSessionById(sessionManager.getSessionIdByPlayerId(p.getPlayerId()));
		boolean foundMatch = false;
		Iterator<Player> it = waitQ.iterator();
		while (it.hasNext()) {
			Player pWaiter = it.next();
			if(!sessionManager.isPlayerOnline(pWaiter.getPlayerId()) || pWaiter.getPlayerId().equals(p.getPlayerId())) {
				it.remove();
				continue;
			}
			if ((!pWaiter.getPlayerId().equals(p.getPlayerId())) && (Math.abs((pWaiter.getElo() - p.getElo())) < 70)) {
				Game g = new Game(wordBank.getRandomAnswer(), p, pWaiter);
				it.remove();
				foundMatch = true;
				playerToGame.put(p.getPlayerId(), g.getGameId());
				playerToGame.put(pWaiter.getPlayerId(), g.getGameId());
				gameMap.put(g.getGameId(), g);
				
				String starterId = g.getTurn().getPlayerId();
				
				userRepo.updateShouldStartForStarter(starterId);
				userRepo.updateShouldStartForNotStarter(g.getOtherPlayer(starterId).getPlayerId());
				
				s = sessionManager.getSessionById(sessionManager.getSessionIdByPlayerId(p.getPlayerId()));
				try {
					s.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.UPDATE, "Game Started!"))));;
				} catch (IOException e) {
					e.printStackTrace();
				}
				
				s = sessionManager.getSessionById(sessionManager.getSessionIdByPlayerId(pWaiter.getPlayerId()));
				try {
					s.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.UPDATE, "Game Started!"))));;
				} catch (IOException e) {
					e.printStackTrace();
				}
				
				s = sessionManager.getSessionById(sessionManager.getSessionIdByPlayerId(starterId));
				try {
					s.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.UPDATE, "Your Turn!"))));;
				} catch (IOException e) {
					e.printStackTrace();
				}

				break;
			}
		}
		if (!foundMatch) {
			waitQ.offer(p);
		}
	}

	public void makeGuess(String playerId, String guess) throws JsonProcessingException {
		WebSocketSession s1 = sessionManager.getSessionById(sessionManager.getSessionIdByPlayerId(playerId));		
		GuessResult guessRes;
		guess = guess.toLowerCase();	
		Game g = gameMap.get(playerToGame.get(playerId));
		if(g.getTurn().getPlayerId().equals(playerId)) {
			if(g.guessMadeBefore(guess)) {
				guessRes = new GuessResult(GuessResultType.ALREADY_GUESSED);;
			} else if(!wordBank.isValidGuess(guess)) {
				guessRes = new GuessResult(GuessResultType.NOT_IN_WORD_BANK);;
			}
			else {
				g.makeGuess(guess);
				guessRes = new GuessResult(guess, g.getAnswer());
			}
		}
		else {
			guessRes = new GuessResult(GuessResultType.NOT_YOUR_TURN);
		}

		GameMessage msgObj = new GameMessage(GameMessageType.GUESS_RESPONSE, objectMapper.writeValueAsString(guessRes));
		
		try {
			s1.sendMessage(new TextMessage(objectMapper.writeValueAsString(msgObj)));
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		if(!guessRes.getResultType().isInvalidGuessType()) {
			String otherPlayerId = g.getOtherPlayerId(playerId);
			WebSocketSession s2 = sessionManager.getSessionById(sessionManager.getSessionIdByPlayerId(otherPlayerId));
			msgObj.setType(GameMessageType.OPPONENT_GUESS_UPDATE);
			
			try {
				s2.sendMessage(new TextMessage(objectMapper.writeValueAsString(msgObj)));
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			if(guessRes.getResultType().name().equals("CORRECT")){
				/*userRepo.increaseEloBy(playerId, 8);
				userRepo.decreaseEloBy(otherPlayerId, 8);
				
				try {
					s1.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.GAME_OVER, "YOU WON!!!"))));
					s2.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.GAME_OVER, "you lost :("))));
				} catch (IOException e) {
					e.printStackTrace();
				}*/
				
				/*try {
					s1.close();
					s2.close();
				} catch (IOException e) {
					e.printStackTrace();
				}*/
				
				playerWon(playerId);
				playerLost(otherPlayerId);
				
				endGame(g);
				
			}else {
				if(g.getGuessesMade() == 6) {
					try {
						s1.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.GAME_OVER, "You drew."))));
						s2.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.GAME_OVER, "You drew."))));
						s1.close();
						s2.close();
					} catch (IOException e) {
						e.printStackTrace();
					}
					endGame(g);
				}
			}
		}
	}
	
	public void playerResigned(String playerId) {
		Game g = gameMap.get(playerToGame.get(playerId));
		String otherPlayerId = g.getOtherPlayerId(playerId);
		
		playerLost(playerId);
		playerWon(otherPlayerId);
		endGame(g);
	}
	
	public String playersDrew() {
		return "";
	}
	
	public String playerWon(String playerId) {
		userRepo.increaseEloBy(playerId, 8);
		try {
			Optional<WebSocketSession> optionalSession = sessionManager.getSessionByPlayerId(playerId);
			if(optionalSession.isEmpty()) {
				return "Session not found for player";
			}
			WebSocketSession session = optionalSession.get();
			session.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.GAME_OVER, "YOU WON!!!"))));
			if(session.isOpen()) {
				session.close();
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return "";
	}
	
	public String playerLost(String playerId) {
		userRepo.decreaseEloBy(playerId, 8);
		try {
			Optional<WebSocketSession> optionalSession = sessionManager.getSessionByPlayerId(playerId);
			if(optionalSession.isEmpty()) {
				return "Session not found for player";
			}
			WebSocketSession session = optionalSession.get();
			session.sendMessage(new TextMessage(objectMapper.writeValueAsString(new GameMessage(GameMessageType.GAME_OVER, "you lost :("))));
			if(session.isOpen()) {
				session.close();
			}
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return "";
	}
	
	public void endGame(Game g) {
		String player1Id = g.getPlayer1().getPlayerId();
		String player2Id = g.getPlayer2().getPlayerId();
		playerToGame.remove(player1Id);
		playerToGame.remove(player2Id);
		gameMap.remove(g.getGameId());
	}
}
