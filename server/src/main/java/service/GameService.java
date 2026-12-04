package service;

import chess.ChessGame;
import chess.ChessMove;
import chess.InvalidMoveException;
import dataaccess.DataAccess;
import dataaccess.DataAccessException;
import dataaccess.InvalidTeamException;
import model.*;

import java.util.Objects;

public class GameService extends Service{
    DataAccess dataAccess;
    int lowestGameId;

    public GameService(DataAccess dataAccess){
        super(dataAccess);
        this.dataAccess = dataAccess;
        this.lowestGameId = 1;
    }

    public ListGamesResult listGames(ListGamesRequest request) throws DataAccessException {
        validateNotNull(request);
        validateAuthToken(request.authToken());

        return new ListGamesResult(this.dataAccess.listGames());
    }

    public CreateGameResult createGame(CreateGameRequest request) throws DataAccessException{
        validateNotNull(request);
        validateAuthToken(request.authToken());

        int gameId = this.lowestGameId;

        GameData gameData = new GameData(gameId,null,null, request.gameName(), new ChessGame());
        dataAccess.addGameData(gameData);

        this.lowestGameId += 1;

        return new CreateGameResult(gameData.gameID(), gameData.game());
    }

    public GameData validateGameExists(int gameID) throws DataAccessException {
        GameData foundGame = dataAccess.getGameDataByID(gameID);

        if (foundGame == null){
            throw new DataAccessException("Invalid gameID");
        }

        return foundGame;
    }

    public String isGameOver(String username, int gameID) throws DataAccessException {
        GameData foundGame = dataAccess.getGameDataByID(gameID);

        ChessGame.TeamColor possibleVictor = (Objects.equals(username, foundGame.whiteUsername()))
                ? ChessGame.TeamColor.WHITE
                : ChessGame.TeamColor.BLACK;

        ChessGame.TeamColor target = (Objects.equals(username, foundGame.whiteUsername()))
                ? ChessGame.TeamColor.BLACK
                : ChessGame.TeamColor.WHITE;

        String result = null;

        if (foundGame.game().isInCheckmate(target)){
            result = target + " is in checkmate, " + possibleVictor + " wins.";
        }else if (foundGame.game().isInStalemate(target)){
            result = "Game is in stalemate, match concluded.";
        } else if (foundGame.game().isInCheck(target)) {
            return target + " is in check.";
        }

        if (result != null){
            foundGame.game().setGameOver(true);
            dataAccess.updateGame(foundGame.gameID(),foundGame);
        }

        return result;
    }

    public void makeMove(String username, int gameID, ChessMove move) throws DataAccessException {
        GameData foundGame = dataAccess.getGameDataByID(gameID);

        if (foundGame == null){
            throw new DataAccessException("Invalid gameID");
        }

        if (foundGame.game().isGameOver()){
            throw new RuntimeException("Game is over");
        }

        if ((Objects.equals(foundGame.blackUsername(), username)
                && foundGame.game().getTeamTurn() == ChessGame.TeamColor.BLACK) ||
            (Objects.equals(foundGame.whiteUsername(), username)
                && foundGame.game().getTeamTurn() == ChessGame.TeamColor.WHITE)) {

            try {
                foundGame.game().makeMove(move);
                dataAccess.updateGame(foundGame.gameID(),foundGame);
            }catch (InvalidMoveException ex){
                String text = ex.getMessage();
                throw new RuntimeException(text);
            }

        } else {
            if (!(Objects.equals(foundGame.blackUsername(), username) || Objects.equals(foundGame.whiteUsername(), username))) {
                throw new RuntimeException("Need to be a player to make a move.");
            } else {
                throw new RuntimeException("It is not currently your turn.");
            }
        }
    }

    public void resignGame(String username, int gameID) throws DataAccessException {
        GameData foundGame = dataAccess.getGameDataByID(gameID);

        if (foundGame == null){
            throw new DataAccessException("Invalid gameID");
        }

        if (foundGame.game().isGameOver()){
            throw new RuntimeException("Game is over");
        }

        if (
                Objects.equals(foundGame.blackUsername(), username) ||
                        Objects.equals(foundGame.whiteUsername(), username)
        ){
            foundGame.game().setGameOver(true);
            dataAccess.updateGame(foundGame.gameID(),foundGame);
        }else{
            throw new RuntimeException("Invalid role to resign from game with");
        }
    }

    public void leaveGame(String username, int gameID) throws DataAccessException {
        GameData foundGame = dataAccess.getGameDataByID(gameID);

        if (foundGame == null){
            throw new DataAccessException("Invalid gameID");
        }

        if (
                Objects.equals(foundGame.blackUsername(), username) ||
                Objects.equals(foundGame.whiteUsername(), username)
        ){
            GameData updatedGame = new GameData(
                    foundGame.gameID(),
                    (Objects.equals(foundGame.whiteUsername(), username)) ? null: foundGame.whiteUsername(),
                    (Objects.equals(foundGame.blackUsername(), username)) ? null: foundGame.blackUsername(),
                    foundGame.gameName(),
                    foundGame.game());
            dataAccess.updateGame(updatedGame.gameID(),updatedGame);
        }

    }

    public void joinGame(JoinGameRequest request) throws DataAccessException{
        validateNotNull(request);
        validateAuthToken(request.authToken());

        GameData foundGame = dataAccess.getGameDataByID(request.gameID());

        if (foundGame == null){
            throw new DataAccessException("Invalid gameID");
        }

        if (!Objects.equals(request.playerColor(), "BLACK") && !Objects.equals(request.playerColor(), "WHITE")){
            throw new DataAccessException("Invalid Team");
        }

        if (
                (request.playerColor().equals("WHITE") && foundGame.whiteUsername() != null) ||
                (request.playerColor().equals("BLACK") && foundGame.blackUsername() != null)
        ){
            throw new InvalidTeamException("Team already taken");
        }

        String username = dataAccess.getAuth(request.authToken());

        GameData updatedGame;

        if (request.playerColor().equals("BLACK")){
            updatedGame = new GameData(foundGame.gameID(),foundGame.whiteUsername(),username,foundGame.gameName(),foundGame.game());
        }else{
            updatedGame = new GameData(foundGame.gameID(),username,foundGame.blackUsername(),foundGame.gameName(),foundGame.game());
        }

        dataAccess.updateGame(updatedGame.gameID(),updatedGame);
    }
}
