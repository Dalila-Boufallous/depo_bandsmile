package com.example.back.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Permet d'envoyer des messages aux clients sous /topic/...
        config.enableSimpleBroker("/topic");
        // Préfixe pour les messages envoyés du client vers le serveur
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Le point d’entrée pour les connexions WebSocket
        registry.addEndpoint("/ws")
                .setAllowedOrigins("http://localhost:4200") // ton front Angular
                .withSockJS(); // fallback si WebSocket n’est pas supporté
    }
}
