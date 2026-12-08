package n7.monopoly.serveur.ws;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration des websockets
 */
@Configuration
@EnableWebSocketMessageBroker
public class ConfigurationWebSockets implements WebSocketMessageBrokerConfigurer {

    /**
     * Configure le message broker pour l'envoi et la réception
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic"); // envoi depuis le serveur vers les clients
        config.setApplicationDestinationPrefixes("/app"); // envoi depuis les clients vers le serveur
    }

    
    /**
     * Les clients devront se connecter à /ws pour atteindre le websocket
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();;
    }

}