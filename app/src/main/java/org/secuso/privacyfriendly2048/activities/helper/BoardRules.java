/*
 This file is part of Privacy Friendly 2048. This app implements the functions of the
 game 2048 in a privacy friendly version.

 Privacy Friendly 2048 is free software:
 you can redistribute it and/or modify it under the terms of the
 GNU General Public License as published by the Free Software Foundation,
 either version 3 of the License, or any later version.

 Privacy Friendly App Example is distributed in the hope
 that it will be useful, but WITHOUT ANY WARRANTY; without even
 the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 See the GNU General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with Privacy Friendly App Example. If not, see <http://www.gnu.org/licenses/>.
 */

package org.secuso.privacyfriendly2048.activities.helper;

import java.util.Random;

/**
 * Rules of the game that only depend on the numbers on the board. Boards are stored row by row.
 */
public final class BoardRules {
    public static final double PROBABILITY_FOR_TWO = 0.9;
    /**
     * All tiles from 4 to 131072, which is the highest tile that can be reached on a 4x4 board.
     */
    private static final int COMPLETE_MASK = 0x3FFFC;

    private BoardRules() {
    }

    /**
     * @return true if there is an empty cell or two equal neighbours
     */
    public static boolean hasMoves(int[] board, int n) {
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0
                    || (i % n + 1 < n && board[i] == board[i + 1])
                    || (i + n < board.length && board[i] == board[i + n])) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return true if every tile from 4 to 131072 is on the board at the same time
     */
    public static boolean isComplete(int[] board) {
        int present = 0;
        for (int number : board) {
            // every number is a distinct power of two, so each one has its own bit
            present |= number;
        }
        return (present & COMPLETE_MASK) == COMPLETE_MASK;
    }

    /**
     * Chooses the tile that appears after a move.
     * If only one cell is left, a number that keeps the game going (or completes the board) wins over
     * everything else. Otherwise the tile is random, but never equal to {@code avoid}.
     *
     * @param avoid {cell, number} that must not be chosen again, or null
     * @return {cell, number}, or null if the board is full
     */
    public static int[] chooseTile(int[] board, int n, int[] avoid, Random random) {
        int[] empty = new int[board.length];
        int count = 0;
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0) {
                empty[count++] = i;
            }
        }
        if (count == 0) {
            return null;
        }
        if (count == 1) {
            boolean twoIsSafe = isSafe(board, n, empty[0], 2);
            if (twoIsSafe != isSafe(board, n, empty[0], 4)) {
                return new int[]{empty[0], twoIsSafe ? 2 : 4};
            }
        }
        int cell;
        int number;
        do {
            cell = empty[random.nextInt(count)];
            number = random.nextDouble() > PROBABILITY_FOR_TWO ? 4 : 2;
        } while (avoid != null && avoid[0] == cell && avoid[1] == number);
        return new int[]{cell, number};
    }

    private static boolean isSafe(int[] board, int n, int cell, int number) {
        int[] next = board.clone();
        next[cell] = number;
        return hasMoves(next, n) || isComplete(next);
    }
}
