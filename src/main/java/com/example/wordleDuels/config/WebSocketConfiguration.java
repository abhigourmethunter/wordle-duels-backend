package com.example.wordleDuels.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfiguration implements WebSocketConfigurer {

	private final MyHandler myHandler;
	private final TokenHandshakeInterceptor tokenInterceptor;
	
	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
		registry.addHandler(myHandler, "/myHandler")
			.addInterceptors(tokenInterceptor)
			.setAllowedOrigins("http://localhost:4200");
		
	}

	public WebSocketConfiguration(MyHandler myHandler, TokenHandshakeInterceptor tokenInterceptor) {
        this.myHandler = myHandler;
        this.tokenInterceptor = tokenInterceptor;
    }
}
