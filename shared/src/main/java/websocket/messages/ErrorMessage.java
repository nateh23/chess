package websocket.messages;

public class ErrorMessage extends ServerMessage{
    String msg;
    public ErrorMessage(String errorMessage) {
        super(ServerMessageType.ERROR);
        this.msg = errorMessage;
    }
}
