package com.example.wordleDuels.config;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import com.example.wordleDuels.entity.User;
import com.example.wordleDuels.repository.UserRepository;
import com.example.wordleDuels.service.JwtService;

@Component
public class TokenHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtService jwtService;
    private final UserRepository userRepo;

    public TokenHandshakeInterceptor(JwtService jwtService, UserRepository userRepo) {
        this.jwtService = jwtService;
        this.userRepo = userRepo;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        String query = request.getURI().getQuery();
        String token = null;

        if (query != null) {
            String[] params = query.split("&");
            for (String param : params) {
                if (param.startsWith("token=")) {
                    token = param.substring("token=".length());
                    break;
                }
            }
        }

        if (token == null) {
            System.out.println("Missing token");
            return false;
        }

        String username = jwtService.extractUsername(token);

        Optional<User> optionalUser = userRepo.findByUserName(username);
        if (optionalUser.isEmpty()) {
            System.out.println("User not found: " + username);
            return false;
        }

        User user = optionalUser.get();
        
        if (!jwtService.isTokenValid(token, user)) {
            System.out.println("Invalid token for user: " + username);
            return false;
        }

        attributes.put("username", username);
        return true;
    }


    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
    	
    }
    
}
