package client;


import chess.ChessBoard;
import model.GameData;
import model.LoginRequest;
import model.RegisterRequest;

import java.util.ArrayList;

public class ServerFacade {
    HttpCommunicator httpComm;
    WebsocketCommunicator websocketComm;

    public ServerFacade(String url) {
        this.httpComm = new HttpCommunicator(url);
        this.websocketComm = new WebsocketCommunicator(url);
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
        return this.httpComm.joinGame(gameListSpot,teamColorString);
    }
}
