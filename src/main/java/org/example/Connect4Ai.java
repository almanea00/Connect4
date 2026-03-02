package org.example;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
public class Connect4Ai {
    private int maxDepth;
    private final int WIN_SCORE = 10000;
    private final int[] moveOrder = {3, 4, 2, 5, 1, 6, 0};

    private final Long2IntOpenHashMap cache = new Long2IntOpenHashMap(12582917);
    private long explored;


    public int play(Connect4 game) {
        Connect4 clone = cloneGame(game);
        int bestMove = alternativeDeepining(clone);

        System.out.println("Depth used: " + maxDepth);
        System.out.println("explored states: " + explored);
        System.out.println(cache.size());
        cache.clear();

        return bestMove;
    }
    private int alternativeDeepining(Connect4 game){
        maxDepth = 1;
        explored = 0;
        int bestMove = -1;

        long startTime = System.nanoTime();
        while(maxDepth <= 42){
            cache.clear();
            bestMove = AlphaBeta(game);

            long test = System.nanoTime() - startTime;
            if(test >= 1 * Math.pow(10,9)) break;

            maxDepth++;
        }

        double duration = (System.nanoTime() - startTime) / Math.pow(10 , 9);
        System.out.printf("Search time: %.3f seconds\n", duration);
        return bestMove;
    }

    private int AlphaBeta(Connect4 game) {
        int score = Integer.MIN_VALUE;
        int playColumn = -1;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        Connect4 clone = cloneGame(game);

        for (int col : moveOrder) {
            if (!clone.playAMove(col)) continue;

            explored++;

            if (clone.checkForWin()) {
                return col;
            }

            clone.switchTurns();
            int v = minValue(clone, alpha, beta, maxDepth - 1);
            clone.switchTurns();
            clone.undoMove();

            if (v > score) {
                score = v;
                playColumn = col;
            }

            alpha = Math.max(alpha, v);
        }

        return playColumn;
    }

    private int maxValue(Connect4 game, int alpha, int beta, int depth) {
        if (isTerminal(game, depth)) return evaluate(game);

        long hash = computeHash(game);
        if (cache.containsKey(hash)) return cache.get(hash);

        int v = Integer.MIN_VALUE;

        for (int col : moveOrder) {
            if (!game.playAMove(col)) continue;

            explored++;

            if (game.checkForWin()) {
                game.undoMove();
                return WIN_SCORE - maxDepth + depth;
            }

            game.switchTurns();

            v = Math.max(v, minValue(game, alpha, beta, depth - 1));
            game.switchTurns();
            game.undoMove();

            if(v >= beta){
                cache.put(hash, v);
                return v;
            }
            alpha = Math.max(alpha, v);

        }

        cache.put(hash, v);
        return v;
    }

    private int minValue(Connect4 game, int alpha, int beta, int depth) {
        if (isTerminal(game, depth)) return evaluate(game);


        long hash = computeHash(game);
        if (cache.containsKey(hash)) return cache.get(hash);

        int v = Integer.MAX_VALUE;

        for (int col : moveOrder) {
            if (!game.playAMove(col)) continue;

            explored++;

            if (game.checkForWin()) {
                game.undoMove();
                return -WIN_SCORE + maxDepth - depth;
            }

            game.switchTurns();

            v = Math.min(v, maxValue(game, alpha, beta, depth - 1));

            game.switchTurns();
            game.undoMove();
            if (v <= alpha){
                cache.put(hash, v);
                return v;
            }

            beta = Math.min(beta, v);
        }
        cache.put(hash, v);
        return v;
    }

    private boolean isTerminal(Connect4 game, int depth) {
        return depth == 0 || game.isDraw();
    }


    private int evaluate(Connect4 game) {

        if(game.isDraw()) return 0;

        long myBits = game.getTurn() ?  game.getPiecesBitBoard() : (game.getPiecesBitBoard() ^ game.getBitBoard());
        long opponentBits = game.getTurn() ? (game.getPiecesBitBoard() ^ game.getBitBoard()) : game.getPiecesBitBoard();

            int myAllignment3 = countAlignments(myBits, 3);
            int oppAllignment3 = countAlignments(opponentBits, 3);

            double score = myAllignment3 << 2 ;
            score -= oppAllignment3 << 3;
            score += (countAlignments(myBits, 2) - myAllignment3) << 2;
            score -= (countAlignments(opponentBits, 2) - oppAllignment3) << 2;

        return (int) score;
    }
    private int countAlignments(long pieceBitboard, int length) {
        int total = checkDirection(pieceBitboard, 1, length);
        total += checkDirection(pieceBitboard, 7, length);
        total += checkDirection(pieceBitboard, 6, length);
        total += checkDirection(pieceBitboard, 8, length);
        return total;
    }

    private int checkDirection(long pieceBitboard, int shift, int length) {
        long mask = pieceBitboard;
        for (int i = 1; i < length; i++) {
            mask &= (pieceBitboard << (i * shift));
        }
        return Long.bitCount(mask);
    }

    private long computeHash(Connect4 game) {
        return game.getKey();
    }

    private Connect4 cloneGame(Connect4 game) {
        Connect4 clone = new Connect4();
        clone.setTurn(game.getTurn());
        clone.setBitBoard(game.getBitBoard());
        clone.setPiecesBitBoard(game.getPiecesBitBoard());
        return clone;
    }
}