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

import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A game the user saved under a name. Each one is stored in its own file, independent of the
 * automatically saved current game of each board size.
 */
public class SavedGame implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DIRECTORY = "saves";

    public final String name;
    public final long time;
    public final GameState state;
    private transient File file;

    private SavedGame(String name, long time, GameState state) {
        this.name = name;
        this.time = time;
        this.state = state;
    }

    public static void save(File filesDir, String name, GameState state) throws IOException {
        File directory = new File(filesDir, DIRECTORY);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Cannot create " + directory);
        }
        long time = System.currentTimeMillis();
        long id = time;
        File file;
        do {
            file = new File(directory, id++ + ".sav");
        } while (file.exists());
        try {
            write(file, new SavedGame(name, time, state));
        } catch (IOException e) {
            file.delete();
            throw e;
        }
    }

    /**
     * @return all readable saved games, newest first
     */
    public static List<SavedGame> list(File filesDir) {
        List<SavedGame> games = new ArrayList<>();
        File[] files = new File(filesDir, DIRECTORY).listFiles();
        if (files == null) {
            return games;
        }
        for (File file : files) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                SavedGame game = (SavedGame) in.readObject();
                game.file = file;
                games.add(game);
            } catch (Exception e) {
                Log.e("SavedGame", "Cannot read " + file, e);
            }
        }
        Collections.sort(games, (a, b) -> a.time == b.time ? 0 : a.time < b.time ? 1 : -1);
        return games;
    }

    public static String getCurrentGameFilename(int n) {
        return "state" + n + ".txt";
    }

    /**
     * Makes this the current game of its board size.
     */
    public void restore(File filesDir) throws IOException {
        write(new File(filesDir, getCurrentGameFilename(state.n)), state);
    }

    public boolean delete() {
        return file.delete();
    }

    private static void write(File file, Serializable object) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(object);
        }
    }
}
