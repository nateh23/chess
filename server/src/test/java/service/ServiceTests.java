package service;
import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPosition;
import dataaccess.*;
import model.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ServiceTests {
    @Test
    @DisplayName("ApplicationServiceTests")
    public void applicationTest() throws DataAccessException {
        DataAccess dataAccess = new MemoryDataAccess();
        ApplicationService applicationService = new ApplicationService(dataAccess);

        applicationService.clear();
    }

    @Test
    @DisplayName("ApplicationServiceTests")
    public void userTest() throws DataAccessException {
        DataAccess dataAccess = new MemoryDataAccess();
        UserService userService = new UserService(dataAccess);

        RegisterRequest requestOne = new RegisterRequest("goat","idk","realemail");
        RegisterRequest requestTwo = new RegisterRequest(null,"idk","realemail");
        RegisterRequest requestThree = new RegisterRequest("cow",null,"realemail");
        RegisterRequest requestFour = new RegisterRequest("sheep","idk",null);

        RegisterResult registerResult = userService.register(requestOne);

        Assertions.assertAll(
                () -> Assertions.assertThrows(AlreadyTakenException.class, () -> userService.register(requestOne)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> userService.register(requestTwo)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> userService.register(requestThree)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> userService.register(requestFour))
        );

        LogoutRequest logoutRequestOne = new LogoutRequest(registerResult.authToken());
        LogoutRequest logoutRequestTwo = new LogoutRequest(null);

        userService.logout(logoutRequestOne);

        Assertions.assertAll(
                () -> Assertions.assertThrows(DataAccessException.class, () -> userService.logout(logoutRequestTwo)),
                () -> Assertions.assertThrows(InvalidAuthToken.class, () -> userService.logout(logoutRequestOne))
        );

        LoginRequest loginRequestOne = new LoginRequest(requestOne.username(),requestOne.password());
        LoginRequest loginRequestTwo = new LoginRequest(null,"boo");
        LoginRequest loginRequestThree = new LoginRequest("yoo",null);
        LoginRequest loginRequestFour = new LoginRequest(requestOne.username(),"HAHAHAHA");
        LoginRequest loginRequestFive = new LoginRequest("veryRealGuy","HAHAHAHA");

        LoginResult loginResult = userService.login(loginRequestOne);

        Assertions.assertAll(
                () -> Assertions.assertThrows(DataAccessException.class, () -> userService.login(loginRequestTwo)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> userService.login(loginRequestThree)),
                () -> Assertions.assertThrows(InvalidCredentialsException.class, () -> userService.login(loginRequestFour)),
                () -> Assertions.assertThrows(InvalidCredentialsException.class, () -> userService.login(loginRequestFive))
        );

        userService.logout(new LogoutRequest(loginResult.authToken()));
    }

    @Test
    @DisplayName("GameServiceTests")
    public void gameServiceTest() throws DataAccessException {
        DataAccess dataAccess = new MemoryDataAccess();
        GameService gameService = new GameService(dataAccess);
        UserService userService = new UserService(dataAccess);

        RegisterRequest registerOne = new RegisterRequest("one","one","one");
        RegisterRequest registerTwo = new RegisterRequest("two","two","two");
        RegisterRequest registerThree = new RegisterRequest("three","three","three");

        RegisterResult userResultOne = userService.register(registerOne);
        RegisterResult userResultTwo = userService.register(registerTwo);
        RegisterResult userResultThree = userService.register(registerThree);

        String badAuth = "imanevilauthandIhateeveryone";

        ListGamesRequest lgrOne = new ListGamesRequest(userResultOne.authToken());
        ListGamesRequest lgrTwo = new ListGamesRequest(null);
        ListGamesRequest lgrThree = new ListGamesRequest(badAuth);

        ListGamesResult gamesList = gameService.listGames(lgrOne);

        Assertions.assertAll(
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.listGames(lgrTwo)),
                () -> Assertions.assertThrows(InvalidAuthToken.class, () -> gameService.listGames(lgrThree))
        );

        CreateGameRequest cgrOne = new CreateGameRequest(null,"bruh");
        CreateGameRequest cgrTwo = new CreateGameRequest("yer",null);
        CreateGameRequest cgrThree = new CreateGameRequest(badAuth,"bruh");

        Assertions.assertAll(
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.createGame(cgrOne)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.createGame(cgrTwo)),
                () -> Assertions.assertThrows(InvalidAuthToken.class, () -> gameService.createGame(cgrThree))
        );

        CreateGameRequest goodRequest = new CreateGameRequest(userResultOne.authToken(),"pain");

        CreateGameResult gameOne = gameService.createGame(goodRequest);

        JoinGameRequest goodRequestOne = new JoinGameRequest(userResultOne.authToken(),"WHITE",1);
        JoinGameRequest goodRequestTwo = new JoinGameRequest(userResultTwo.authToken(),"WHITE",1);
        JoinGameRequest goodRequestThree = new JoinGameRequest(userResultTwo.authToken(),"BLACK",1);
        JoinGameRequest goodRequestFour = new JoinGameRequest(userResultThree.authToken(),"BLACK",1);

        JoinGameRequest nullRequestOne = new JoinGameRequest(null,"BLACK",1);
        JoinGameRequest nullRequestTwo = new JoinGameRequest("pride",null,1);
        JoinGameRequest nullRequestThree = new JoinGameRequest("pride","greed",0);

        JoinGameRequest evilAuthRequest = new JoinGameRequest(badAuth,"WHITE",1);
        JoinGameRequest fakeTeamRequest = new JoinGameRequest(userResultOne.authToken(),"GREEN",1);
        JoinGameRequest fakeGameIDRequest = new JoinGameRequest(userResultOne.authToken(),"WHITE",2);

        gameService.validateGameExists(1);

        Assertions.assertAll(
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.joinGame(nullRequestOne)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.joinGame(nullRequestTwo)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.joinGame(nullRequestThree)),
                () -> Assertions.assertThrows(InvalidAuthToken.class, () -> gameService.joinGame(evilAuthRequest)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.joinGame(fakeTeamRequest)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.joinGame(fakeGameIDRequest)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.validateGameExists(0))
        );

        gameService.joinGame(goodRequestOne);

        Assertions.assertThrows(InvalidTeamException.class, () -> gameService.joinGame(goodRequestTwo));

        gameService.joinGame(goodRequestThree);

        Assertions.assertThrows(InvalidTeamException.class, () -> gameService.joinGame(goodRequestFour));
    }

    //ive made a grave error
    @Test
    @DisplayName("game over")
    public void gameServiceTestExtended() throws DataAccessException {
        ChessGame fakeStalemate = new ChessGame() {
            @Override public boolean isInCheckmate(TeamColor c) { return false; }
            @Override public boolean isInStalemate(TeamColor c) { return true; }
        };

        ChessGame fakeCheckmate = new ChessGame() {
            @Override public boolean isInCheckmate(TeamColor c) { return true; }
            @Override public boolean isInStalemate(TeamColor c) { return false; }
        };

        ChessGame allGood = new ChessGame() {
            @Override public boolean isInCheckmate(TeamColor c) { return false; }
            @Override public boolean isInStalemate(TeamColor c) { return false; }
        };

        ChessGame inCheck = new ChessGame() {
            @Override public boolean isInCheckmate(TeamColor c) { return false; }
            @Override public boolean isInStalemate(TeamColor c) { return false; }
            @Override public boolean isInCheck(TeamColor c) { return true; }
        };

        DataAccess dataAccess = new MemoryDataAccess();
        GameService gameService = new GameService(dataAccess);
        dataAccess.addGameData(new GameData(1, "white", "black", "test", fakeStalemate));
        dataAccess.addGameData(new GameData(2, "white", "black", "test", fakeCheckmate));
        dataAccess.addGameData(new GameData(3, "white", "black", "test", allGood));
        dataAccess.addGameData(new GameData(4, "white", "black", "test", inCheck));

        String result = gameService.isGameOver("white", 1);
        String result2 = gameService.isGameOver("white", 2);
        String result3 = gameService.isGameOver("white", 3);
        String result4 = gameService.isGameOver("white", 4);

        assertNotNull(result);
        assertNotNull(result2);
        assertNotNull(result4);
        assertNull(result3);
        assertTrue(dataAccess.getGameDataByID(1).game().isGameOver());
        assertTrue(dataAccess.getGameDataByID(2).game().isGameOver());
        assertFalse(dataAccess.getGameDataByID(3).game().isGameOver());
        assertFalse(dataAccess.getGameDataByID(4).game().isGameOver());

        gameService.isGameOver("black", 1);
        gameService.isGameOver("black", 2);
        gameService.isGameOver("black", 3);
        gameService.isGameOver("black", 4);
    }

    @Test
    @DisplayName("make move")
    public void makeMove() throws DataAccessException {
        ChessGame gameOver = new ChessGame() {
            @Override public boolean isGameOver() { return true; }
        };

        DataAccess dataAccess = new MemoryDataAccess();
        GameService gameService = new GameService(dataAccess);

        ChessGame fakeGame = new ChessGame() {};
        dataAccess.addGameData(new GameData(1, "white", "black", "test", fakeGame));
        dataAccess.addGameData(new GameData(2, "white", "black", "test", gameOver));

        gameService.makeMove("white",1,new ChessMove(
                new ChessPosition(2,5),
                new ChessPosition(4,5),
                null));

        Assertions.assertAll(
                () -> Assertions.assertThrows(RuntimeException.class, () ->
                        gameService.makeMove("white", 1, new ChessMove(
                                new ChessPosition(2, 1),
                                new ChessPosition(3, 1),
                                null))
                ),
                () -> Assertions.assertThrows(RuntimeException.class, () ->
                        gameService.makeMove("black", 1, new ChessMove(
                                new ChessPosition(2, 2),
                                new ChessPosition(3, 2),
                                null))
                ),
                () -> Assertions.assertThrows(RuntimeException.class, () ->
                        gameService.makeMove("white", 1, new ChessMove(
                                new ChessPosition(2, 2),
                                new ChessPosition(3, 2),
                                null))
                ),
                () -> Assertions.assertThrows(RuntimeException.class, () ->
                        gameService.makeMove("green", 1, new ChessMove(
                                new ChessPosition(2, 2),
                                new ChessPosition(3, 2),
                                null))
                ),
                () -> Assertions.assertThrows(DataAccessException.class, () ->
                        gameService.makeMove("white", 3, new ChessMove(
                                new ChessPosition(2, 2),
                                new ChessPosition(3, 2),
                                null))
                ),
                () -> Assertions.assertThrows(RuntimeException.class, () ->
                        gameService.makeMove("white", 2, new ChessMove(
                                new ChessPosition(2, 2),
                                new ChessPosition(3, 2),
                                null))
                )
        );
    }

    @Test
    @DisplayName("GameServiceTests")
    public void resign() throws DataAccessException {
        DataAccess dataAccess = new MemoryDataAccess();
        GameService gameService = new GameService(dataAccess);

        ChessGame fakeGame = new ChessGame() {};
        ChessGame otherGame = new ChessGame() {};
        ChessGame thirdGame = new ChessGame() {};
        dataAccess.addGameData(new GameData(1, "white", "black", "test", fakeGame));
        dataAccess.addGameData(new GameData(2, "white", "black", "test", otherGame));
        dataAccess.addGameData(new GameData(4, "white", "black", "test", thirdGame));

        gameService.resignGame("white",1);
        gameService.resignGame("black",2);

        Assertions.assertAll(
                () -> Assertions.assertThrows(RuntimeException.class, () -> gameService.resignGame("white", 1)),
                () -> Assertions.assertThrows(DataAccessException.class, () -> gameService.resignGame("white", 3)),
                () -> Assertions.assertThrows(RuntimeException.class, () -> gameService.resignGame("greem", 4))
        );
    }
}
