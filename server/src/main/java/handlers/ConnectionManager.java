package handlers;

import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    public final ConcurrentHashMap<Integer, List<Session>> connections = new ConcurrentHashMap<>();

    private List<Session> getGameSessions(int gameID){
        return connections.computeIfAbsent(gameID,key -> new ArrayList<>());
    }

    public void add(Session session) {
        connections.put(session, session);
    }

    public void remove(Session session) {
        connections.remove(session);
    }

//    public void broadcast(Session excludeSession, Notification notification) throws IOException {
//        String msg = notification.toString();
//        for (Session c : connections.values()) {
//            if (c.isOpen()) {
//                if (!c.equals(excludeSession)) {
//                    c.getRemote().sendString(msg);
//                }
//            }
//        }
//    }
}
