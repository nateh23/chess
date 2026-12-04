package websocket.messages;

public class NotificationMessage extends ServerMessage{
    String message;
    public NotificationMessage(String providedMessage) {
        super(ServerMessageType.NOTIFICATION);
        this.message = providedMessage;
    }

    public String getMsg(){
        return this.message;
    }
}
