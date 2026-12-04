package client;

import ui.EscapeSequences;

import java.util.Objects;
import java.util.Scanner;

public class Client {
    ClientStateMachine clientStateLogic;

    public Client(int port){
        this.clientStateLogic = new ClientStateMachine("http://localhost:" + port);
    }

    public void boot(){
        Scanner scanner = new Scanner(System.in);
        var result = "";

        while (!result.equals("quit")){
            this.clientStateLogic.printPrompt();
            String line = scanner.nextLine();

            result = this.clientStateLogic.eval(line);

            if (!Objects.equals(result, "quit") && !Objects.equals(result, "")){
                System.out.println(result);
            }

            System.out.println();
        }
    }
}
