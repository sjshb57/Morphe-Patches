package app.morphe.extension.baidumap.search;

import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class SearchDetailFilter {
    private static final String TAG = "MorpheSearchDetailAiTab";

    private SearchDetailFilter() {}

    public static String filter(String json) {
        if (json == null || !json.contains("titleBarList")) return json;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray tabs = root.optJSONArray("titleBarList");
            if (tabs == null) return json;

            JSONArray filtered = new JSONArray();
            JSONObject fallback = null;
            boolean hasActive = false;
            for (int i = 0; i < tabs.length(); i++) {
                JSONObject tab = tabs.optJSONObject(i);
                if (tab != null && isAiTab(tab.optString("text"))) continue;
                filtered.put(tabs.opt(i));
                if (tab != null) {
                    if (fallback == null || "地点详情".equals(tab.optString("text"))) {
                        fallback = tab;
                    }
                    hasActive |= isActive(tab.opt("active"));
                }
            }
            if (filtered.length() == tabs.length() || fallback == null) return json;
            if (!hasActive) fallback.put("active", 1);
            root.put("titleBarList", filtered);
            return root.toString();
        } catch (JSONException e) {
            Log.w(TAG, "Failed to filter detail tab data", e);
            return json;
        }
    }

    public static List<?> filterAiTabs(List<?> tabs) {
        return filter(tabs, true);
    }

    public static List<?> filterToolbarButtons(List<?> buttons) {
        return filter(buttons, false);
    }

    private static List<?> filter(List<?> items, boolean tabs) {
        if (items == null || items.isEmpty()) return items;
        try {
            List<Object> filtered = new ArrayList<>(items.size());
            boolean hasRetainedItem = false;
            for (Object item : items) {
                if (item != null) {
                    Object value = item.getClass().getMethod("getText").invoke(item);
                    if (value instanceof String) {
                        String text = ((String) value).trim();
                        if (tabs ? isAiTab(text)
                                : "写评论".equals(text) || "报错".equals(text)) {
                            continue;
                        }
                    }
                    hasRetainedItem = true;
                }
                filtered.add(item);
            }
            if (filtered.size() == items.size() || (tabs && !hasRetainedItem)) return items;
            return filtered;
        } catch (ReflectiveOperationException | SecurityException | LinkageError ignored) {
            return items;
        }
    }

    private static boolean isAiTab(String text) {
        return "问一问AI".equalsIgnoreCase(text.replaceAll("\\s+", ""));
    }

    private static boolean isActive(Object value) {
        if (value instanceof String) {
            String text = ((String) value).trim();
            return !text.isEmpty() && !"0".equals(text) && !"false".equalsIgnoreCase(text);
        }
        return value != null && value != JSONObject.NULL && !Boolean.FALSE.equals(value)
            && (!(value instanceof Number) || ((Number) value).doubleValue() != 0);
    }
}
