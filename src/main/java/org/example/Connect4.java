package org.example;

public class Connect4 {

    private final int HEIGHT = 6;
    private final int DIAGONAL_CONSTANT1 = HEIGHT + 2;
    private final int DIAGONAL_CONSTANT2 = HEIGHT;
    private final int HORIZONTAL_CONSTANT = HEIGHT + 1;
    private long bitBoard = 0L;
    private long piecesBitBoard = 0L;
    private boolean turn = false; // false for red and true for yellow

    private final Stack bitBoardHistory = new Stack(42);
    private final Stack piecesBitBoardHistory = new Stack(42);

    public void setBitBoard(long bitBoard) {
        this.bitBoard = bitBoard;
    }

    public void setPiecesBitBoard(long piecesBitBoard) {
        this.piecesBitBoard = piecesBitBoard;
    }

    public void setTurn(boolean turn) {
        this.turn = turn;
    }

    public long getBitBoard() {
        return bitBoard;
    }

    public long getPiecesBitBoard() {
        return piecesBitBoard;
    }

    public boolean getTurn() {
        return turn;
    }

    public void switchTurns() {
        turn = !turn;
        piecesBitBoard ^= bitBoard;
    }

    public boolean playAMove(int col) {

        if (!isMoveValid(col)) {
            return false;
        }

        bitBoardHistory.push(bitBoard);
        piecesBitBoardHistory.push(piecesBitBoard);

        piecesBitBoard ^= bitBoard;
        bitBoard |= bitBoard + lowestBit(col);
        piecesBitBoard ^= bitBoard;
        return true;
    }

    private long lowestBit(int col) {
        return 1L << col * (HEIGHT + 1);
    }

    private boolean isMoveValid(int col) {
        return (highestBit(col) & bitBoard) == 0;
    }

    private long highestBit(int col) {
        return 1L << HEIGHT - 1 + (HORIZONTAL_CONSTANT) * col;
    }

    private boolean checkDirection(long bitBoard, int shift) {
        long check = bitBoard & (bitBoard >> shift);
        return (check & (check >> (shift << 1))) != 0;
    }

    public boolean checkForWin() {
        return checkDirection(piecesBitBoard, HORIZONTAL_CONSTANT) ||
                checkDirection(piecesBitBoard, DIAGONAL_CONSTANT1) ||
                checkDirection(piecesBitBoard, DIAGONAL_CONSTANT2) ||
                checkDirection(piecesBitBoard, 1);
    }

    public void undoMove(){
        setBitBoard(bitBoardHistory.pop());
        setPiecesBitBoard(piecesBitBoardHistory.pop());
    }
    public long getKey(){
        return  bitBoard + piecesBitBoard;
    }
    public boolean isDraw(){
        return bitBoard == 279258638311359L;
    }
}
