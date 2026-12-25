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
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.secuso.privacyfriendly2048.R;
import org.secuso.privacyfriendly2048.helpers.ColorSchemes;

/**
 * Changes the name and the tile colors of one custom color scheme. Changes are stored immediately.
 */
public class ColorSchemeEditorActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "id";

    private ColorSchemes.Scheme scheme;
    private EditText nameField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        scheme = ColorSchemes.find(this, getIntent().getStringExtra(EXTRA_ID));
        if (scheme == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_color_scheme_editor);
        nameField = findViewById(R.id.name);
        nameField.setText(scheme.name);

        GridLayout grid = findViewById(R.id.tiles);
        for (int i = 0; i < ColorSchemes.COLOR_COUNT; i++) {
            TextView tile = (TextView) getLayoutInflater().inflate(R.layout.item_color_tile, grid, false);
            int number = ColorSchemes.getNumber(i);
            tile.setText(number == 0 ? getString(R.string.color_empty_cell) : "" + number);
            setColor(tile, scheme.colors[i]);
            int index = i;
            tile.setOnClickListener(v -> pickColor(index, tile));
            grid.addView(tile);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (scheme == null) {
            return;
        }
        String name = nameField.getText().toString().trim();
        if (!name.isEmpty()) {
            scheme.name = name;
        }
        // does nothing if the scheme was deleted
        ColorSchemes.update(this, scheme);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.color_scheme, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete_scheme) {
            new AlertDialog.Builder(this)
                    .setMessage(getString(R.string.delete_question, nameField.getText()))
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        ColorSchemes.delete(this, scheme);
                        finish();
                    })
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private static void setColor(TextView tile, int color) {
        ((GradientDrawable) tile.getBackground().mutate()).setColor(color);
        tile.setTextColor(ColorSchemes.getReadableTextColor(color));
    }

    private void pickColor(int index, TextView tile) {
        View view = getLayoutInflater().inflate(R.layout.dialog_color_picker, null);
        TextView preview = view.findViewById(R.id.preview);
        EditText hex = view.findViewById(R.id.hex);
        SeekBar[] bars = {view.findViewById(R.id.hue), view.findViewById(R.id.saturation), view.findViewById(R.id.brightness)};
        int[] color = {scheme.colors[index]};
        // set while the sliders and the text field are changed by code, not by the user
        boolean[] updating = {false};
        preview.setText(tile.getText());

        Runnable showSliders = () -> {
            float[] hsv = new float[3];
            Color.colorToHSV(color[0], hsv);
            bars[0].setProgress(Math.round(hsv[0]));
            bars[1].setProgress(Math.round(hsv[1] * 100));
            bars[2].setProgress(Math.round(hsv[2] * 100));
        };
        Runnable showHex = () -> hex.setText(String.format("%06X", color[0] & 0xFFFFFF));
        showSliders.run();
        showHex.run();
        setColor(preview, color[0]);

        SeekBar.OnSeekBarChangeListener sliderListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (updating[0]) {
                    return;
                }
                color[0] = Color.HSVToColor(new float[]{
                        bars[0].getProgress(), bars[1].getProgress() / 100f, bars[2].getProgress() / 100f});
                setColor(preview, color[0]);
                updating[0] = true;
                hex.setError(null);
                showHex.run();
                updating[0] = false;
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };
        for (SeekBar bar : bars) {
            bar.setOnSeekBarChangeListener(sliderListener);
        }
        hex.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (updating[0]) {
                    return;
                }
                if (!s.toString().matches("[0-9a-fA-F]{6}")) {
                    hex.setError(getString(R.string.color_hex_error));
                    return;
                }
                color[0] = Color.parseColor("#" + s);
                setColor(preview, color[0]);
                updating[0] = true;
                showSliders.run();
                updating[0] = false;
            }
        });

        new AlertDialog.Builder(this)
                .setView(view)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    scheme.colors[index] = color[0];
                    ColorSchemes.update(this, scheme);
                    setColor(tile, color[0]);
                })
                .show();
    }
}
