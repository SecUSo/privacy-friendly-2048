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

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Iterator;

/**
 * The moves that can be undone, and the moves that were undone. The latter are needed so that
 * repeating a move after an undo does not bring back the same tile.
 */
public class MoveHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MAX_UNDO_STEPS = 10;
    private static final int MAX_UNDONE = 4 * MAX_UNDO_STEPS;

    public static final int UNKNOWN = -1;
    public static final int UP = 0;
    public static final int RIGHT = 1;
    public static final int DOWN = 2;
    public static final int LEFT = 3;

    // both newest first
    private final ArrayDeque<Step> steps = new ArrayDeque<>();
    private final ArrayDeque<Step> undone = new ArrayDeque<>();

    public static class Step implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * The board and the points before the move
         */
        public final int[] board;
        public final int points;
        public final int direction;
        /**
         * {cell, number} of the tile that appeared after the move, null if unknown
         */
        public int[] tile;

        Step(int[] board, int points, int direction) {
            this.board = board;
            this.points = points;
            this.direction = direction;
        }

        private boolean isSameMove(int[] board, int direction) {
            return this.direction == direction && Arrays.equals(this.board, board);
        }
    }

    public Step push(int[] board, int points, int direction) {
        Step step = new Step(board, points, direction);
        steps.push(step);
        if (steps.size() > MAX_UNDO_STEPS) {
            steps.removeLast();
        }
        return step;
    }

    public boolean isEmpty() {
        return steps.isEmpty();
    }

    public Step peek() {
        return steps.peek();
    }

    /**
     * Removes the last move and returns it, so that its board can be restored.
     */
    public Step undo() {
        Step step = steps.pop();
        if (step.tile != null) {
            // only the last tile matters, so replace what is known about this move
            Iterator<Step> it = undone.iterator();
            while (it.hasNext()) {
                if (it.next().isSameMove(step.board, step.direction)) {
                    it.remove();
                }
            }
            undone.push(step);
            if (undone.size() > MAX_UNDONE) {
                undone.removeLast();
            }
        }
        return step;
    }

    /**
     * @return {cell, number} of the tile that appeared the last time this move was made and undone, or null
     */
    public int[] getUndoneTile(int[] board, int direction) {
        for (Step step : undone) {
            if (step.isSameMove(board, direction)) {
                return step.tile;
            }
        }
        return null;
    }
}
