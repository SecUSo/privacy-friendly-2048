package org.secuso.privacyfriendly2048;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.secuso.privacyfriendly2048.activities.helper.BoardRules;

import java.util.Random;

public class BoardRulesTest {
    private static final int[] COMPLETE = {
            4, 8, 16, 32,
            64, 128, 256, 512,
            1024, 2048, 4096, 8192,
            16384, 32768, 65536, 131072};

    private final Random random = new Random(1);

    private static int[] with(int[] board, int cell, int number) {
        int[] result = board.clone();
        result[cell] = number;
        return result;
    }

    @Test
    public void movesDoNotWrapAroundRows() {
        // the 2s at the end of the first and the start of the second row are no neighbours
        assertFalse(BoardRules.hasMoves(new int[]{8, 4, 2, 2, 16, 32, 4, 8, 64}, 3));
        assertTrue(BoardRules.hasMoves(new int[]{8, 4, 2, 16, 32, 2, 4, 8, 64}, 3));
        assertTrue(BoardRules.hasMoves(new int[]{8, 2, 2, 4, 16, 32, 4, 8, 64}, 3));
        assertTrue(BoardRules.hasMoves(new int[]{8, 4, 2, 4, 16, 32, 0, 8, 64}, 3));
    }

    @Test
    public void completeNeedsEveryTile() {
        assertTrue(BoardRules.isComplete(COMPLETE));
        for (int i = 0; i < COMPLETE.length; i++) {
            assertFalse(BoardRules.isComplete(with(COMPLETE, i, 2)));
        }
    }

    @Test
    public void lastCellKeepsGameAlive() {
        int[] onlyFour = {
                4, 8, 16, 32,
                64, 128, 256, 512,
                8, 16, 32, 64,
                128, 256, 4, 0};
        int[] onlyTwo = with(onlyFour, 14, 2);
        for (int i = 0; i < 1000; i++) {
            assertArrayEquals(new int[]{15, 4}, BoardRules.chooseTile(onlyFour, 4, null, random));
            assertArrayEquals(new int[]{15, 2}, BoardRules.chooseTile(onlyTwo, 4, null, random));
            // surviving is more important than a new tile
            assertArrayEquals(new int[]{15, 2}, BoardRules.chooseTile(onlyTwo, 4, new int[]{15, 2}, random));
        }
    }

    @Test
    public void lastCellCompletesBoard() {
        for (int i = 0; i < 1000; i++) {
            assertArrayEquals(new int[]{0, 4}, BoardRules.chooseTile(with(COMPLETE, 0, 0), 4, null, random));
        }
    }

    @Test
    public void avoidedTileIsNeverChosen() {
        int[] board = new int[16];
        int fours = 0;
        int sameCell = 0;
        for (int i = 0; i < 20000; i++) {
            int[] tile = BoardRules.chooseTile(board, 4, new int[]{3, 2}, random);
            assertFalse(tile[0] == 3 && tile[1] == 2);
            if (tile[1] == 4) fours++;
            if (tile[0] == 3) sameCell++;
        }
        assertEquals(0.1, fours / 20000.0, 0.02);
        assertTrue(sameCell > 0);
    }

    @Test
    public void singleCellAvoidsLastNumberWhenBothAreSafe() {
        int[] board = {8, 8, 16, 0};
        assertArrayEquals(new int[]{3, 4}, BoardRules.chooseTile(board, 2, new int[]{3, 2}, random));
        assertArrayEquals(new int[]{3, 2}, BoardRules.chooseTile(board, 2, new int[]{3, 4}, random));
    }

    @Test
    public void fullBoardHasNoTile() {
        assertNull(BoardRules.chooseTile(COMPLETE, 4, null, random));
    }
}
