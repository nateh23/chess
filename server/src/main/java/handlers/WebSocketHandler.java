package handlers;

import chess.PositionInputSanitizer;
import com.google.gson.Gson;
import dataaccess.DataAccessException;
import io.javalin.websocket.*;
import model.GameData;
import org.eclipse.jetty.websocket.api.Session;
import org.jetbrains.annotations.NotNull;
import service.GameService;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;

import java.io.IOException;
import java.util.Objects;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    private final ConnectionManager connections = new ConnectionManager();
    private final GameService gameService;
    private final PositionInputSanitizer sanitizer = new PositionInputSanitizer();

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
            GameData game = gameService.validateGameExists(command.getGameID());
            String username = gameService.validateAuthToken(command.getAuthToken());

            switch(command.getCommandType()) {
                case CONNECT -> connectToGame(username,game,command,wsMessageContext.session);
                case LEAVE -> removeFromGame(username,command,wsMessageContext.session);
                case MAKE_MOVE -> makeMove(username,new Gson().fromJson(wsMessageContext.message(), MakeMoveCommand.class),wsMessageContext.session);
                case RESIGN -> resignGame(username,command,wsMessageContext.session);
            }
        }catch (Exception ex){
            String text = ex.getMessage() != null ? ex.getMessage() : "unknown error";
            connections.directBroadcast(wsMessageContext.session, new ErrorMessage("Error: " + text));
        }
    }

    public void connectToGame(String username, GameData game, UserGameCommand command, Session session) throws IOException {
        String role;

        if (Objects.equals(username, game.whiteUsername())){
            role = "joined as WHITE";
        }else if (Objects.equals(username, game.blackUsername())){
            role = "joined as BLACK";
        }else{
            role = "began observing";
        }

        connections.add(command.getGameID(),session);
        connections.directBroadcast(session,new LoadGameMessage(game.game()));
        connections.broadcastToGame(command.getGameID(),session,new NotificationMessage(username + " " + role));
    }

    public void removeFromGame(String username, UserGameCommand command, Session session) throws IOException, DataAccessException {
        gameService.leaveGame(username,command.getGameID());

        connections.remove(command.getGameID(),session);
        connections.broadcastToGame(command.getGameID(),session,new NotificationMessage(username + " has left the game"));
    }

    public void makeMove(String username, MakeMoveCommand command, Session session) throws DataAccessException, IOException {
        gameService.makeMove(username,command.getGameID(),command.getMove());
        connections.broadcastToGame(command.getGameID(),session, new NotificationMessage(
                username + " makes move " +
                        sanitizer.flipInputToRead(command.getMove().getStartPosition()) + " to " +
                        sanitizer.flipInputToRead(command.getMove().getEndPosition())
        ));

        GameData game = gameService.validateGameExists(command.getGameID());
        connections.broadcastToGame(command.getGameID(),null,new LoadGameMessage(game.game()));

        String gameOverCheck = gameService.isGameOver(username,command.getGameID());

        if (gameOverCheck != null){
            connections.broadcastToGame(command.getGameID(),null,new NotificationMessage(gameOverCheck));
        }
    }

    public void resignGame(String username, UserGameCommand command, Session session) throws DataAccessException, IOException {
        gameService.resignGame(username,command.getGameID());
        connections.broadcastToGame(command.getGameID(),null,new NotificationMessage(username + " has resigned from the game"));
    }
}
