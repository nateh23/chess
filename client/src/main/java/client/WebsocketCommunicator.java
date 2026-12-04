package client;

import chess.ChessMove;
import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.commands.ConnectCommand;
import websocket.commands.LeaveCommand;
import websocket.commands.MakeMoveCommand;
import websocket.commands.ResignCommand;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.net.URI;

public class WebsocketCommunicator extends Endpoint {
    Session session;
    int gameID;
    String auth;

    public WebsocketCommunicator(String url, String auth, int gameID,ServerMessageObserver observer){
        try {
            url = url.replace("http","ws");
            URI socketURI = new URI(url + "/ws");
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();

            this.session = container.connectToServer(this,socketURI);
            this.auth = auth;
            this.gameID = gameID;

            this.session.addMessageHandler(new MessageHandler.Whole<String>() {
                @Override
                public void onMessage(String message) {
                    observer.notify(message);
                }
            });

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void cleanSocket(){
        try {
            this.session.close();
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

    public void disconnectFromGame(){
        try {
            LeaveCommand cmd = new LeaveCommand(this.auth,this.gameID);
            this.session.getBasicRemote().sendText(new Gson().toJson(cmd));
        }catch (Exception ex){
            throw new ResponseException(ex.getMessage());
        }
    }

    public void resignFromGame(){
        try {
            ResignCommand cmd = new ResignCommand(this.auth,this.gameID);
            this.session.getBasicRemote().sendText(new Gson().toJson(cmd));
        }catch (Exception ex){
            throw new ResponseException(ex.getMessage());
        }
    }

    public void makeMove(ChessMove move){
        try {
            MakeMoveCommand cmd = new MakeMoveCommand(this.auth,this.gameID, move);
            this.session.getBasicRemote().sendText(new Gson().toJson(cmd));
        }catch (Exception ex){
            throw new ResponseException(ex.getMessage());
        }
    }
}
