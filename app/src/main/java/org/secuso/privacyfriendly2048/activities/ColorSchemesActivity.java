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

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import org.secuso.privacyfriendly2048.R;
import org.secuso.privacyfriendly2048.helpers.ColorSchemes;

import java.util.ArrayList;
import java.util.List;

/**
 * Lists the color schemes made by the user. New ones start with the colors that are currently selected.
 */
public class ColorSchemesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color_schemes);
        findViewById(R.id.button_new_scheme).setOnClickListener(v -> edit(ColorSchemes.create(this)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<ColorSchemes.Scheme> schemes = ColorSchemes.getCustomSchemes(this);
        List<String> names = new ArrayList<>();
        for (ColorSchemes.Scheme scheme : schemes) {
            names.add(scheme.name);
        }
        ListView list = findViewById(R.id.list);
        list.setEmptyView(findViewById(R.id.empty));
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        list.setOnItemClickListener((parent, view, position, id) -> edit(schemes.get(position)));
    }

    private void edit(ColorSchemes.Scheme scheme) {
        startActivity(new Intent(this, ColorSchemeEditorActivity.class)
                .putExtra(ColorSchemeEditorActivity.EXTRA_ID, scheme.id));
    }
}
