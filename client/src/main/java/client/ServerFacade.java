package client;


import chess.ChessBoard;
import model.GameData;
import model.LoginRequest;
import model.RegisterRequest;

import java.util.ArrayList;

public class ServerFacade {
    String url;
    HttpCommunicator httpComm;
    WebsocketCommunicator websocketComm;
    ServerMessageObserver observer;

    public ServerFacade(String url, ServerMessageObserver observer) {
        this.url = url;
        this.httpComm = new HttpCommunicator(url);
        this.observer = observer;
    }

    public void clearDatabase(){
        this.httpComm.clearDatabase();
    }

    //user stuff
    public String registerUser(RegisterRequest requestData){
        return this.httpComm.registerUser(requestData);
    }

    public String loginUser(LoginRequest requestData){
        return this.httpComm.loginUser(requestData);
    }

    public void logout(){
        this.httpComm.logout();
    }

    //games
    public ArrayList<GameData> listGames(){
       return this.httpComm.listGames();
    }

    public void createGame(String gameName){
        this.httpComm.createGame(gameName);
    }

    public ChessBoard observeGame(String gameListSpot) {
        return this.httpComm.observeGame(gameListSpot);
    }

    public ChessBoard joinGame(String gameListSpot, String teamColorString){
        GameData game = this.httpComm.joinGame(gameListSpot,teamColorString);
        this.websocketComm = new WebsocketCommunicator(url,httpComm.getAuthToken(),game.gameID(),this.observer);
        this.websocketComm.connectToGame();
        return game.game().getBoard();
    }
}
