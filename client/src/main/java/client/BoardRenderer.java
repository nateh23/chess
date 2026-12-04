package client;

import chess.*;
import ui.EscapeSequences;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

public class BoardRenderer {
    public BoardRenderer(){}
    String[] columns = {"a","b","c","d","e","f","g","h"};
    String bakedHighlight = "";
    String highlightOrigin = "";

    private ChessGame.TeamColor perspective;
    private ChessBoard board;
    private PositionInputSanitizer sanitizer = new PositionInputSanitizer();

    public void setBoard(ChessBoard board){
        this.board = board;
    }

    public void setColor(ChessGame.TeamColor perspective){
        this.perspective = perspective;
    }

    private void clearHighlight(){
        bakedHighlight = "";
        highlightOrigin = "";
    }

    public void bakeHighlight(String input){
        ChessPosition sanitizedPosition = sanitizer.sanitizeUserInput(input);
        ChessPiece piece = board.getPiece(sanitizedPosition);

        if (piece == null){
            throw new RuntimeException("Error: No piece found at given position");
        }

        clearHighlight();

        Collection<ChessMove> moves = piece.pieceMoves(board,sanitizedPosition);
        //im so freaking smart
        for (ChessMove move : moves){
            bakedHighlight = bakedHighlight + "_" +
                    move.getEndPosition().getRow() +
                    move.getEndPosition().getColumn() +
                    "_";
        }

        highlightOrigin = "_" +
                sanitizedPosition.getRow() +
                sanitizedPosition.getColumn() +
                "_";

        renderBoard();
        clearHighlight();
    }

    public void renderBoard(){
        if (this.board == null || this.perspective == null){
            throw new RuntimeException("Board or Perspective not provided");
        }

        boolean flipped = this.perspective != ChessGame.TeamColor.WHITE;
        renderColumnHelperRow(flipped);
        if (this.perspective == ChessGame.TeamColor.WHITE){
            for (int i = 8; i >= 1; i--){
                renderRow(this.board,i,flipped);
            }
        }else{
            for (int i = 1; i <= 8; i++){
                renderRow(this.board,i,flipped);
            }
        }
        renderColumnHelperRow(flipped);
    }

    private void setBackgroundColor(int row, int column){
        if (Objects.equals(highlightOrigin, "_" + row + column + "_")){
            System.out.print(EscapeSequences.SET_BG_COLOR_YELLOW);
            return;
        }

        int flip = ((row % 2) + column) % 2;
        if (flip == 0){
            if (bakedHighlight.contains("_" + row + column + "_")){
                System.out.print(EscapeSequences.SET_BG_COLOR_DARK_GREEN);
            }else{
                System.out.print(EscapeSequences.SET_BG_COLOR_BLACK);
            }
        }else{
            if (bakedHighlight.contains("_" + row + column + "_")){
                System.out.print(EscapeSequences.SET_BG_COLOR_GREEN);
            }else{
                System.out.print(EscapeSequences.SET_BG_COLOR_WHITE);
            }
        }
    }

    private void setPiece(ChessPiece piece){
        if (piece != null){
            if (piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                System.out.print(EscapeSequences.SET_TEXT_COLOR_RED);
            }else{
                System.out.print(EscapeSequences.SET_TEXT_COLOR_BLUE);
            }

            String icon = switch (piece.getPieceType()) {
                case ChessPiece.PieceType.ROOK -> "R";
                case ChessPiece.PieceType.KING -> "K";
                case ChessPiece.PieceType.PAWN -> "P";
                case ChessPiece.PieceType.QUEEN -> "Q";
                case ChessPiece.PieceType.BISHOP -> "B";
                case ChessPiece.PieceType.KNIGHT -> "N";
                default -> " ";
            };

            printPaddedString(icon);
        }else {
            System.out.print(EscapeSequences.EMPTY_LETTER);
        }
    }

    private void renderRow(ChessBoard board,int rowNumber, boolean flipped){
        setHelperColumn();
        printPaddedString(String.valueOf(rowNumber));

        if (flipped){
            for (int i = 8; i >= 1; i--){
                ChessPiece pieceAtLocation = board.getPiece(new ChessPosition(rowNumber,i));
                setBackgroundColor(rowNumber,i);
                setPiece(pieceAtLocation);
            }
        }else{
            for (int i = 1; i <= 8; i++){
                ChessPiece pieceAtLocation = board.getPiece(new ChessPosition(rowNumber,i));
                setBackgroundColor(rowNumber,i);
                setPiece(pieceAtLocation);
            }
        }

        setHelperColumn();
        printPaddedString(String.valueOf(rowNumber));

        resetColor();
        System.out.println();
    }

    private void renderColumnHelperRow(boolean flipped){
        setHelperColumn();

        System.out.print(EscapeSequences.EMPTY_LETTER);

        if (flipped){
            for (int i = columns.length - 1; i >= 0; i--){
                printPaddedString(columns[i]);
            }
        }else{
            for (int i = 0; i < columns.length; i++){
                printPaddedString(columns[i]);
            }
        }

        System.out.print(EscapeSequences.EMPTY_LETTER);

        resetColor();
        System.out.println();
    }

    private void resetColor(){
        System.out.print(EscapeSequences.RESET_TEXT_COLOR);
        System.out.print(EscapeSequences.RESET_BG_COLOR);
    }

    private void setHelperColumn(){
        System.out.print(EscapeSequences.SET_BG_COLOR_LIGHT_GREY);
        System.out.print(EscapeSequences.SET_TEXT_COLOR_BLACK);
    }

    private void printPaddedString(String str){
        System.out.print(" " + str + " ");
    }
}
