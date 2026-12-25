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

package org.secuso.privacyfriendly2048.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.TaskStackBuilder;

import org.secuso.privacyfriendly2048.R;
import org.secuso.privacyfriendly2048.activities.helper.BaseActivity;
import org.secuso.privacyfriendly2048.activities.helper.SavedGame;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

/**
 * Lists the games the user saved. They can be loaded any number of times until they are deleted.
 */
public class SavedGamesActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_games);
        showGames();
    }

    @Override
    protected int getNavigationDrawerID() {
        return R.id.nav_saved_games;
    }

    private void showGames() {
        ListView list = findViewById(R.id.list);
        list.setEmptyView(findViewById(R.id.empty));
        list.setAdapter(new Adapter(SavedGame.list(getFilesDir())));
        list.setOnItemClickListener((parent, view, position, id) ->
                confirmLoad((SavedGame) parent.getItemAtPosition(position)));
    }

    private void confirmLoad(SavedGame game) {
        int n = game.state.n;
        if (!new File(getFilesDir(), SavedGame.getCurrentGameFilename(n)).exists()) {
            load(game);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(game.name)
                .setMessage(getString(R.string.load_game_question, n))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.load, (dialog, which) -> load(game))
                .show();
    }

    private void load(SavedGame game) {
        try {
            game.restore(getFilesDir());
        } catch (IOException e) {
            Log.e("loading", "Cannot load game", e);
            Toast.makeText(this, R.string.load_game_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        // read the file instead of continuing the game that is still in memory
        GameActivity.createNewGame = true;
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("n", game.state.n);
        intent.putExtra("new", false);
        intent.putExtra("filename", SavedGame.getCurrentGameFilename(game.state.n));
        TaskStackBuilder.create(this).addNextIntentWithParentStack(intent).startActivities();
    }

    private void confirmDelete(SavedGame game) {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.delete_question, game.name))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    game.delete();
                    showGames();
                })
                .show();
    }

    private class Adapter extends ArrayAdapter<SavedGame> {
        private final DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);

        Adapter(List<SavedGame> games) {
            super(SavedGamesActivity.this, 0, games);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            View view = convertView != null ? convertView : getLayoutInflater().inflate(R.layout.item_saved_game, parent, false);
            SavedGame game = getItem(position);
            ((TextView) view.findViewById(R.id.name)).setText(game.name);
            ((TextView) view.findViewById(R.id.details)).setText(getString(R.string.saved_game_details,
                    game.state.n, game.state.points, dateFormat.format(new Date(game.time))));
            view.findViewById(R.id.delete).setOnClickListener(v -> confirmDelete(game));
            return view;
        }
    }
}
