package client;

import chess.*;
import com.google.gson.Gson;
import model.GameData;
import model.LoginRequest;
import model.RegisterRequest;
import ui.EscapeSequences;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

import java.util.ArrayList;
import java.util.Objects;

public class ClientStateMachine implements ServerMessageObserver{
    @Override
    public void notify(String message) {
        ServerMessage baseMessage = new Gson().fromJson(message, ServerMessage.class);

        switch (baseMessage.getServerMessageType()){
            case NOTIFICATION -> {
                NotificationMessage notif = new Gson().fromJson(message, NotificationMessage.class);
                System.out.println(notif.getMsg());
            }
            case LOAD_GAME -> {
                System.out.println();
                LoadGameMessage loadGame = new Gson().fromJson(message, LoadGameMessage.class);
                renderer.setBoard(loadGame.getGame().getBoard());
                redrawBoard();
            }
            case ERROR -> {
                ErrorMessage notif = new Gson().fromJson(message, ErrorMessage.class);
                System.out.println(notif.getMsg());
            }
        }

        System.out.println();
        printPrompt();
    }

    public enum ClientState {
        PreLogin,
        PostLogin,
        ChessGame,
        Observe,
    }

    String[][]preCommands = {
            {"register <USERNAME> <PASSWORD> <EMAIL>","to create an account"},
            {"login <USERNAME> <PASSWORD>","to play chess"},
            {"quit","quit program"},
            {"help","list possible commands"}
    };

    String[][]postCommands = {
            {"logout","logout user"},
            {"list","to see all chess games"},
            {"create <GAME NAME>","to create a new chess game"},
            {"join <GAME ID> <COLOR>","to join a game"},
            {"observe <GAME ID>","to observe a game"},
            {"help","list possible commands"}
    };

    String[][]gameCommands = {
            {"move <POSITION (e.g. f5)> <POSITION> <PROMOTION PIECE (e.g. QUEEN)>", " move a piece"},
            {"highlight <POSITION (e.g. f5)>", "highlight available moves"},
            {"redraw", "redraw the chess board"},
            {"resign", "resign from the game"},
            {"leave", "leave the game"},
    };

    String[][]observeCommands = {
            {"highlight <POSITION>", "(e.g. f5) highlight available moves"},
            {"redraw", "redraw the chess board"},
            {"leave", "leave the game"},
    };

    private ClientState currentState;
    private final ServerFacade facade;
    private final BoardRenderer renderer;

    public String cleanErrors(String code){
        return switch(code){
            case "param" -> "Error: not enough arguments given";
            case "posParam" -> "Error: invalid position on board";
            case "piece" -> "Error: invalid piece type for promotion";
            default -> "Invalid Command: use help to see commands";
        };
    }

    public ClientStateMachine(String url){
        this.currentState = ClientState.PreLogin;
        this.facade = new ServerFacade(url,this);
        this.renderer = new BoardRenderer();
    }

    private void printCommands(String[][]commands){
        for (String[] command : commands) {
            System.out.print(EscapeSequences.SET_TEXT_COLOR_BLUE);
            System.out.print(EscapeSequences.EMPTY + command[0] + ":");
            System.out.print(EscapeSequences.RESET_TEXT_COLOR);
            System.out.print(" " + command[1]);
            System.out.println();
        }
    }

    //IN GAME FUNCS
    private String makeMove(String[]givenCommand){
        if (givenCommand.length >= 3){
            ChessPosition startingPos = renderer.sanitizer.sanitizeUserInput(givenCommand[1]);
            ChessPosition endingPos = renderer.sanitizer.sanitizeUserInput(givenCommand[2]);

            ChessPiece.PieceType promotion = null;

            if (givenCommand.length >= 4){
                try {
                    promotion = ChessPiece.PieceType.valueOf(givenCommand[3].toUpperCase());
                }catch (IllegalArgumentException ex){
                    return cleanErrors("piece");
                }
            }

            facade.makeMove(new ChessMove(startingPos,endingPos,promotion));
            return "";
        }else {
            return cleanErrors("param");
        }
    }

    private String highlightBoard(String[]givenCommand){
        if (givenCommand.length >= 2){
            renderer.bakeHighlight(givenCommand[1]);
            return "";
        }else {
            return cleanErrors("param");
        }
    }

    private String leaveGame(){
        facade.leaveGame();
        currentState = ClientState.PostLogin;
        return "Successfully exited game.";
    }

    private String resignGame(String[]givenCommand){
        facade.resignGame();
        return "You resigned the game.";
    }

    private void redrawBoard(){
        renderer.renderBoard();
    }

    //POST LOGIN FUNCS
    private String joinGame(String[]givenCommand){
        if (givenCommand.length >= 3){
            ChessGame.TeamColor colorView = Objects.equals(givenCommand[2], "WHITE") ?
                    ChessGame.TeamColor.WHITE : ChessGame.TeamColor.BLACK;
            facade.joinGame(givenCommand[1],givenCommand[2]);
            renderer.setColor(colorView);

            currentState = ClientState.ChessGame;
            return "";
        }else {
            return cleanErrors("param");
        }
    }

    private String observeGame(String[]givenCommand){
        if (givenCommand.length >= 2){
            renderer.setColor(ChessGame.TeamColor.WHITE);
            facade.observeGame(givenCommand[1]);

            currentState = ClientState.Observe;
            return "";
        }else {
            return cleanErrors("param");
        }
    }

    private String createGame(String[]givenCommand){
        if (givenCommand.length >= 2){
            facade.createGame(givenCommand[1]);

            return "Successfully create game " + givenCommand[1];
        }else {
            return cleanErrors("param");
        }
    }

    private void listGames(){
        ArrayList<GameData> gamesList = facade.listGames();
        int i = 0;
        for (GameData game: gamesList){
            i += 1;
            System.out.print(i + ".");
            System.out.print("  Game name:" + game.gameName());
            System.out.print("  White:" + (game.whiteUsername() != null ? game.whiteUsername() : "Empty"));
            System.out.print("  Black:" + (game.blackUsername() != null ? game.blackUsername() : "Empty"));
            System.out.println();
        }
    }

    private String logout(){
        facade.logout();
        currentState = ClientState.PreLogin;
        return "Successfully logged out.";
    }

    //PRELOGIN FUNCS
    private String register(String[]givenCommand){
        if (givenCommand.length >= 4){
                String username = facade.registerUser(new RegisterRequest(
                        givenCommand[1],
                        givenCommand[2],
                        givenCommand[3]
                ));

                currentState = ClientState.PostLogin;
                return "Successfully registered as " + username + ".";
        }else {
            return cleanErrors("param");
        }
    }

    private String login(String[]givenCommand){
        if (givenCommand.length >= 3){
            String username = facade.loginUser(new LoginRequest(
                    givenCommand[1],
                    givenCommand[2]
            ));

            currentState = ClientState.PostLogin;
            return "Successfully logged in as " + username + ".";
        }else {
            return cleanErrors("param");
        }
    }

    private String evalPrelogin(String[]givenCommand){
        return switch (givenCommand[0]) {
            case "quit" -> "quit";
            case "help" -> {
                printCommands(preCommands);
                yield "";
            }
            case "register" -> register(givenCommand);
            case "login" -> login(givenCommand);
            default -> cleanErrors("rip");
        };
    }

    private String evalPostLogin(String[]givenCommand){
        return switch (givenCommand[0]) {
            case "logout" -> logout();
            case "help" -> {
                printCommands(postCommands);
                yield "";
            }
            case "list" -> {
                listGames();
                yield "";
            }
            case "create" -> createGame(givenCommand);
            case "join" -> joinGame(givenCommand);
            case "observe" -> observeGame(givenCommand);
            default -> cleanErrors("rip");
        };
    }

    private String evalInGame(String[]givenCommand){
        return switch (givenCommand[0]) {
            case "help" -> {
                printCommands(gameCommands);
                yield "";
            }
            case "redraw" -> {
                redrawBoard();
                yield "";
            }
            case "leave" -> leaveGame();
            case "highlight" -> highlightBoard(givenCommand);
            case "move" -> makeMove(givenCommand);
            case "resign" -> resignGame(givenCommand);
            default -> cleanErrors("rip");
        };
    }

    private String evalObserver(String[]givenCommand){
        return switch (givenCommand[0]) {
            case "help" -> {
                printCommands(observeCommands);
                yield "";
            }
            case "redraw" -> {
                redrawBoard();
                yield "";
            }
            case "leave" -> leaveGame();
            case "highlight" -> highlightBoard(givenCommand);
            default -> cleanErrors("rip");
        };
    }

    public String eval(String line){
        String[]givenCommand = line.split(" ");

        try {
            return switch (this.currentState){
                case ClientState.Observe -> evalObserver(givenCommand);
                case ClientState.PostLogin -> evalPostLogin(givenCommand);
                case ClientState.ChessGame -> evalInGame(givenCommand);
                default -> evalPrelogin(givenCommand);
            };
        }catch (Exception ex){
            return ex.getMessage() != null ? ex.getMessage() : "Server Error: Failed to connect to server";
        }
    }

    public void printPrompt(){
        String modeName = switch (this.currentState){
            case ClientState.PostLogin -> "POSTLOGIN";
            case ClientState.ChessGame -> "INGAME";
            case ClientState.Observe -> "OBSERVE";
            default -> "PRELOGIN";
        };
        System.out.print(EscapeSequences.SET_TEXT_COLOR_BLUE);
        System.out.print("[" + modeName + "] >>> ");
        resetColor();
    }

    private void resetColor(){
        System.out.print(EscapeSequences.RESET_TEXT_COLOR);
        System.out.print(EscapeSequences.RESET_BG_COLOR);
    }

    public ClientState getCurrentState(){
        return this.currentState;
    }
}
