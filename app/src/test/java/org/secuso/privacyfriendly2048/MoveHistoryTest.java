package org.secuso.privacyfriendly2048;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.secuso.privacyfriendly2048.activities.helper.GameState;
import org.secuso.privacyfriendly2048.activities.helper.MoveHistory;
import org.secuso.privacyfriendly2048.activities.helper.SavedGame;

import java.io.File;
import java.util.List;

public class MoveHistoryTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void undoesTheLastTenMoves() {
        MoveHistory history = new MoveHistory();
        for (int i = 0; i < 15; i++) {
            history.push(new int[]{i}, i, MoveHistory.UP);
        }
        for (int i = 14; i >= 5; i--) {
            assertEquals(i, history.undo().points);
        }
        assertTrue(history.isEmpty());
    }

    @Test
    public void remembersTilesOfEveryUndoneMove() {
        MoveHistory history = new MoveHistory();
        history.push(new int[]{1}, 0, MoveHistory.LEFT).tile = new int[]{0, 2};
        history.push(new int[]{2}, 0, MoveHistory.UP).tile = new int[]{1, 4};
        assertNull(history.getUndoneTile(new int[]{1}, MoveHistory.LEFT));
        history.undo();
        history.undo();
        assertArrayEquals(new int[]{0, 2}, history.getUndoneTile(new int[]{1}, MoveHistory.LEFT));
        assertArrayEquals(new int[]{1, 4}, history.getUndoneTile(new int[]{2}, MoveHistory.UP));
        assertNull(history.getUndoneTile(new int[]{1}, MoveHistory.UP));

        // the same move again: only the most recent tile counts
        history.push(new int[]{1}, 0, MoveHistory.LEFT).tile = new int[]{5, 2};
        history.undo();
        assertArrayEquals(new int[]{5, 2}, history.getUndoneTile(new int[]{1}, MoveHistory.LEFT));
    }

    @Test
    public void migratesSingleUndoStep() {
        GameState state = new GameState(2);
        state.history = null;
        state.undo = true;
        state.last_numbers = new int[]{2, 0, 0, 2};
        state.last_points = 7;
        state.ensureHistory();
        assertEquals(7, state.history.undo().points);
        assertTrue(state.history.isEmpty());
    }

    @Test
    public void savedGamesKeepBoardAndHistory() throws Exception {
        File dir = folder.getRoot();
        assertTrue(SavedGame.list(dir).isEmpty());
        GameState state = new GameState(new int[][]{{2, 4}, {8, 0}});
        state.points = 42;
        state.history.push(new int[]{2, 2, 2, 8}, 38, MoveHistory.LEFT).tile = new int[]{3, 2};
        SavedGame.save(dir, "first", state);
        SavedGame.save(dir, "second", state);
        // changing the running game must not change the saved one
        state.history.undo();

        List<SavedGame> games = SavedGame.list(dir);
        assertEquals(2, games.size());
        SavedGame game = games.get(0);
        assertArrayEquals(new int[]{2, 4, 8, 0}, game.state.numbers);
        assertEquals(42, game.state.points);
        assertFalse(game.state.history.isEmpty());

        game.restore(dir);
        assertTrue(new File(dir, "state2.txt").exists());
        assertTrue(game.delete());
        assertEquals(1, SavedGame.list(dir).size());
    }
}
