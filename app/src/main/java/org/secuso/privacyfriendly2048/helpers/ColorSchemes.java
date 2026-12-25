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

package org.secuso.privacyfriendly2048.helpers;

import static org.secuso.privacyfriendly2048.helpers.ThemeResolverKt.GetColorInt;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.ImageView;

import androidx.core.graphics.ColorUtils;

import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.secuso.privacyfriendly2048.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Resolves the tile colors of the selected color scheme and stores the color schemes made by the user.
 */
public final class ColorSchemes {
    public static final String PREF_SELECTED = "pref_color";
    private static final String PREF_CUSTOM = "custom_color_schemes";
    public static final String DEFAULT_ID = "1";
    private static final String CUSTOM_PREFIX = "custom:";

    // index 0 is the empty cell, index i the tile 2^i
    private static final int[] TILES = {
            R.attr.buttonEmpty, R.attr.button2, R.attr.button4, R.attr.button8, R.attr.button16,
            R.attr.button32, R.attr.button64, R.attr.button128, R.attr.button256, R.attr.button512,
            R.attr.button1024, R.attr.button2048, R.attr.button4096, R.attr.button8192,
            R.attr.button16384, R.attr.button32768, R.attr.button65536, R.attr.button131072};
    private static final int[] TEXTS = {
            R.attr.buttonEmptyText, R.attr.button2Text, R.attr.button4Text, R.attr.button8Text, R.attr.button16Text,
            R.attr.button32Text, R.attr.button64Text, R.attr.button128Text, R.attr.button256Text, R.attr.button512Text,
            R.attr.button1024Text, R.attr.button2048Text, R.attr.button4096Text, R.attr.button8192Text,
            R.attr.button16384Text, R.attr.button32768Text, R.attr.button65536Text, R.attr.button131072Text};
    public static final int COLOR_COUNT = TILES.length;

    // example boards of the main menu, by board size starting at 4
    private static final int[] BOARDS_DEFAULT = {
            R.drawable.layout4x4_s, R.drawable.layout5x5_s, R.drawable.layout6x6_s, R.drawable.layout7x7_s};
    private static final int[] BOARDS_ORIGINAL = {
            R.drawable.layout4x4_o, R.drawable.layout5x5_o, R.drawable.layout6x6_o, R.drawable.layout7x7_o};

    // tiles are drawn often, so the parsed schemes are kept until the stored text changes
    private static String cachedJson = null;
    private static List<Scheme> cachedSchemes = new ArrayList<>();

    private ColorSchemes() {
    }

    public static class Scheme {
        public final String id;
        public String name;
        public final int[] colors;

        private Scheme(String id, String name, int[] colors) {
            this.id = id;
            this.name = name;
            this.colors = colors;
        }
    }

    private static SharedPreferences preferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    private static int index(int number) {
        // tiles above 131072 are possible on big boards and share its color
        return number == 0 ? 0 : Math.min(Integer.numberOfTrailingZeros(number), COLOR_COUNT - 1);
    }

    public static int getTileColor(Context context, int number) {
        Scheme scheme = getSelectedCustom(context);
        return scheme != null ? scheme.colors[index(number)] : GetColorInt(context, TILES[index(number)]);
    }

    public static int getTextColor(Context context, int number) {
        Scheme scheme = getSelectedCustom(context);
        return scheme != null ? getReadableTextColor(scheme.colors[index(number)]) : GetColorInt(context, TEXTS[index(number)]);
    }

    public static int getReadableTextColor(int background) {
        return ColorUtils.calculateContrast(Color.WHITE, background) >= ColorUtils.calculateContrast(Color.BLACK, background)
                ? Color.WHITE : Color.BLACK;
    }

    private static Scheme getSelectedCustom(Context context) {
        String id = preferences(context).getString(PREF_SELECTED, DEFAULT_ID);
        return id.startsWith(CUSTOM_PREFIX) ? find(context, id) : null;
    }

    public static Scheme find(Context context, String id) {
        for (Scheme scheme : getCustomSchemes(context)) {
            if (scheme.id.equals(id)) {
                return scheme;
            }
        }
        return null;
    }

    public static synchronized List<Scheme> getCustomSchemes(Context context) {
        String json = preferences(context).getString(PREF_CUSTOM, "[]");
        if (!json.equals(cachedJson)) {
            List<Scheme> schemes = new ArrayList<>();
            try {
                JSONArray array = new JSONArray(json);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject object = array.getJSONObject(i);
                    JSONArray values = object.getJSONArray("colors");
                    int[] colors = new int[COLOR_COUNT];
                    for (int j = 0; j < colors.length; j++) {
                        colors[j] = values.getInt(j);
                    }
                    schemes.add(new Scheme(object.getString("id"), object.getString("name"), colors));
                }
            } catch (JSONException e) {
                Log.e("ColorSchemes", "Cannot read custom color schemes", e);
            }
            cachedSchemes = schemes;
            cachedJson = json;
        }
        return new ArrayList<>(cachedSchemes);
    }

    private static void store(Context context, List<Scheme> schemes) {
        JSONArray array = new JSONArray();
        try {
            for (Scheme scheme : schemes) {
                JSONArray colors = new JSONArray();
                for (int color : scheme.colors) {
                    colors.put(color);
                }
                array.put(new JSONObject().put("id", scheme.id).put("name", scheme.name).put("colors", colors));
            }
        } catch (JSONException e) {
            // only thrown for names that are null and numbers that are not finite
            throw new IllegalStateException(e);
        }
        preferences(context).edit().putString(PREF_CUSTOM, array.toString()).apply();
    }

    /**
     * Creates a custom scheme with the colors that are currently used, and selects it.
     */
    public static Scheme create(Context context) {
        List<Scheme> schemes = getCustomSchemes(context);
        int[] colors = new int[COLOR_COUNT];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = getTileColor(context, getNumber(i));
        }
        Scheme scheme = new Scheme(CUSTOM_PREFIX + System.currentTimeMillis(),
                context.getString(R.string.color_scheme_default_name, schemes.size() + 1), colors);
        schemes.add(scheme);
        store(context, schemes);
        preferences(context).edit().putString(PREF_SELECTED, scheme.id).apply();
        return scheme;
    }

    /**
     * Stores the changes that were made to a custom scheme.
     */
    public static void update(Context context, Scheme changed) {
        List<Scheme> schemes = getCustomSchemes(context);
        for (int i = 0; i < schemes.size(); i++) {
            if (schemes.get(i).id.equals(changed.id)) {
                schemes.set(i, changed);
            }
        }
        store(context, schemes);
    }

    public static void delete(Context context, Scheme deleted) {
        List<Scheme> schemes = getCustomSchemes(context);
        for (int i = schemes.size() - 1; i >= 0; i--) {
            if (schemes.get(i).id.equals(deleted.id)) {
                schemes.remove(i);
            }
        }
        store(context, schemes);
        if (deleted.id.equals(preferences(context).getString(PREF_SELECTED, DEFAULT_ID))) {
            preferences(context).edit().putString(PREF_SELECTED, DEFAULT_ID).apply();
        }
    }

    /**
     * @return the number on the tile with the given color index, 0 for the empty cell
     */
    public static int getNumber(int colorIndex) {
        return colorIndex == 0 ? 0 : 1 << colorIndex;
    }

    /**
     * Shows an example board in the selected color scheme.
     */
    public static void loadBoardPreview(Activity activity, ImageView view, int n) {
        Scheme scheme = getSelectedCustom(activity);
        if (scheme != null) {
            view.setImageBitmap(drawBoard(scheme, n));
        } else {
            boolean isDefault = !"2".equals(preferences(activity).getString(PREF_SELECTED, DEFAULT_ID));
            Glide.with(activity).load((isDefault ? BOARDS_DEFAULT : BOARDS_ORIGINAL)[n - 4]).into(view);
        }
    }

    private static Bitmap drawBoard(Scheme scheme, int n) {
        int[] example = {8, 4, 2, 16, 4, 16, 32, 4, 8, 4, 0, 2, 4};
        int[] board = Arrays.copyOf(example, n * n);
        int size = 700;
        float gap = size / (n * 8f);
        float tile = (size - gap * (n + 1)) / n;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(tile * 0.4f);
        for (int i = 0; i < board.length; i++) {
            float left = gap + (i % n) * (tile + gap);
            float top = gap + (i / n) * (tile + gap);
            int color = scheme.colors[index(board[i])];
            paint.setColor(color);
            canvas.drawRoundRect(new RectF(left, top, left + tile, top + tile), tile / 10, tile / 10, paint);
            if (board[i] != 0) {
                paint.setColor(getReadableTextColor(color));
                canvas.drawText("" + board[i], left + tile / 2, top + tile / 2 - (paint.ascent() + paint.descent()) / 2, paint);
            }
        }
        return bitmap;
    }
}
