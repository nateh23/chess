package websocket.messages;

import chess.ChessGame;

public class LoadGameMessage extends ServerMessage{
    ChessGame game;

    public LoadGameMessage(ChessGame providedGame) {
        super(ServerMessageType.LOAD_GAME);
        this.game = providedGame;
    }

    public ChessGame getGame(){
        return this.game;
    };
}
