package client;

import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.commands.ConnectCommand;

import java.io.IOException;
import java.net.URI;

public class WebsocketCommunicator extends Endpoint {
    Session session;
    int gameID;
    String auth;

    public WebsocketCommunicator(String url, String auth, int gameID){
        try {
            url = url.replace("http","ws");
            URI socketURI = new URI(url + "/ws");
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();

            this.session = container.connectToServer(this,socketURI);
            this.auth = auth;
            this.gameID = gameID;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }

    public void connectToGame(){
        try {
            ConnectCommand cmd = new ConnectCommand(this.auth,this.gameID);
            this.session.getBasicRemote().sendText(new Gson().toJson(cmd));
        }catch (Exception ex){
            throw new ResponseException(ex.getMessage());
        }
    }
}
