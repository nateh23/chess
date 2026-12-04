package websocket.messages;

public class NotificationMessage extends ServerMessage{
    String msg;
    public NotificationMessage(String providedMessage) {
        super(ServerMessageType.NOTIFICATION);
        this.msg = providedMessage;
    }

    public String getMsg(){
        return this.msg;
    }
}
