package chess;

import java.util.Arrays;

public class PositionInputSanitizer {
    String[] columns = {"a","b","c","d","e","f","g","h"};

    private boolean sanitizeHighlightInput(int spot){
        return spot >= 1 && spot <= 8;
    };

    public String flipInputToRead(ChessPosition position){
        return columns[position.getColumn() - 1] + position.getRow();
    }

    public ChessPosition sanitizeUserInput(String input){
        char[] chars = input.toCharArray();

        if (chars.length != 2){
            throw new RuntimeException("Error: Invalid Position on board");
        }

        int column = Arrays.asList(columns).indexOf(String.valueOf(chars[0])) + 1;
        int row = chars[1] - '0';

        if (!(sanitizeHighlightInput(column) && sanitizeHighlightInput(row))){
            throw new RuntimeException("Error: Invalid Position on board");
        }

        return new ChessPosition(row,column);
    }
}
