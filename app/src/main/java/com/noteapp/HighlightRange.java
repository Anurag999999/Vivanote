package com.noteapp;

import android.text.Spannable;
import android.text.style.BackgroundColorSpan;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;

public class HighlightRange {
    public int start;
    public int end;
    public int color; // ARGB

    public HighlightRange(int start, int end, int color) {
        this.start = start;
        this.end = end;
        this.color = color;
    }

    public static String toJson(List<HighlightRange> ranges) {
        JSONArray array = new JSONArray();
        for (HighlightRange r : ranges) {
            JSONArray item = new JSONArray();
            item.put(r.start);
            item.put(r.end);
            item.put(r.color);
            array.put(item);
        }
        return array.toString();
    }

    public static List<HighlightRange> fromJson(String json) {
        List<HighlightRange> ranges = new ArrayList<>();
        if (json == null || json.isEmpty()) return ranges;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONArray item = array.getJSONArray(i);
                ranges.add(new HighlightRange(item.getInt(0), item.getInt(1), item.getInt(2)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return ranges;
    }

    public static List<HighlightRange> fromSpannable(Spannable spannable) {
        List<HighlightRange> ranges = new ArrayList<>();
        if (spannable == null) return ranges;
        BackgroundColorSpan[] spans = spannable.getSpans(0, spannable.length(), BackgroundColorSpan.class);
        for (BackgroundColorSpan span : spans) {
            ranges.add(new HighlightRange(
                spannable.getSpanStart(span),
                spannable.getSpanEnd(span),
                span.getBackgroundColor()
            ));
        }
        return ranges;
    }
}
