package client;

import jakarta.websocket.*;

import java.net.URI;

public class WebsocketCommunicator extends Endpoint {
    Session session;
    public WebsocketCommunicator(String url){
        try {
            url = url.replace("http","ws");
            URI socketURI = new URI(url + "/ws");
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();

            this.session = container.connectToServer(this,socketURI);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }
}
