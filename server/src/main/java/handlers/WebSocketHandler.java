package handlers;

import com.google.gson.Gson;
import io.javalin.websocket.*;
import org.eclipse.jetty.websocket.api.Session;
import org.jetbrains.annotations.NotNull;
import service.GameService;
import websocket.commands.UserGameCommand;
import websocket.messages.NotificationMessage;

import java.io.IOException;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    private final ConnectionManager connections = new ConnectionManager();
    private final GameService gameService;

    public WebSocketHandler(GameService gameService){
        this.gameService = gameService;
    }

    @Override
    public void handleClose(@NotNull WsCloseContext wsCloseContext) throws Exception {

    }

    @Override
    public void handleConnect(@NotNull WsConnectContext wsConnectContext) throws Exception {
        wsConnectContext.enableAutomaticPings();
    }

    @Override
    public void handleMessage(@NotNull WsMessageContext wsMessageContext) throws Exception {
        try {
            UserGameCommand command = new Gson().fromJson(wsMessageContext.message(), UserGameCommand.class);
            gameService.validateGameExists(command.getGameID());
            gameService.validateAuthToken(command.getAuthToken());

            switch(command.getCommandType()) {
                case UserGameCommand.CommandType.CONNECT -> connectToGame(command,wsMessageContext.session);
                case UserGameCommand.CommandType.LEAVE -> removeFromGame(command,wsMessageContext.session);
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }

    public void connectToGame(UserGameCommand command, Session session) throws IOException {
        connections.add(command.getGameID(),session);
        connections.broadcast(command.getGameID(),session,new NotificationMessage("a player joined the game"));
    }

    public void removeFromGame(UserGameCommand command, Session session){
        connections.remove(command.getGameID(),session);
    }
}
