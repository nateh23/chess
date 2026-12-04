package handlers;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    public final ConcurrentHashMap<Integer, List<Session>> connections = new ConcurrentHashMap<>();

    private List<Session> getGameSessions(int gameID){
        return connections.computeIfAbsent(gameID,key -> new ArrayList<>());
    }

    public void add(int gameID, Session session) {
        List<Session> gameSessions = getGameSessions(gameID);
        gameSessions.add(session);
    }

    public void remove(int gameID, Session session) {
        List<Session> gameSessions = getGameSessions(gameID);
        gameSessions.remove(session);
    }

    public void broadcastToGame(int gameID, Session excludeSession, ServerMessage message) throws IOException {
        List<Session> gameSessions = getGameSessions(gameID);
        String msg = new Gson().toJson(message);
        for (Session c : gameSessions) {
            if (c.isOpen()) {
                if (!c.equals(excludeSession)) {
                    c.getRemote().sendString(msg);
                }
            }
        }
    }

    public void directBroadcast(Session session, ServerMessage message) throws IOException {
        String msg = new Gson().toJson(message);
        if (session.isOpen()) {
            session.getRemote().sendString(msg);
        }
    }
}
