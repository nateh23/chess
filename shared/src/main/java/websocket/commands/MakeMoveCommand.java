package websocket.commands;

import chess.ChessMove;

public class MakeMoveCommand extends UserGameCommand{
    private final ChessMove move;
    public MakeMoveCommand(String authToken, Integer gameID, ChessMove providedMove) {
        super(CommandType.MAKE_MOVE, authToken, gameID);
        this.move = providedMove;
    }

    public ChessMove getMove(){
        return this.move;
    }
}
