package app.morphe.extension.baidumap.search;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PlaceDetailFilter {
    private PlaceDetailFilter() {}

    private static boolean hideFeed() { return false; }
    private static boolean hideHotels() { return false; }
    private static boolean hideMore() { return false; }
    private static boolean hideRelatedBusinesses() { return false; }

    public static String filter(String json) {
        if (json == null || !json.contains("avocado") || !json.contains("\"cards\"")) return json;
        boolean feed = hideFeed() && json.contains("mediafeedcard");
        boolean hotels = hideHotels() && json.contains("hotelnearbyhotsale2");
        boolean more = hideMore();
        boolean relatedBusinesses = hideRelatedBusinesses() && json.contains("meglocalrelated");
        if (!feed && !hotels && !more && !relatedBusinesses) return json;
        try {
            JSONObject root = new JSONObject(json);
            JSONObject avocado = root.optJSONObject("avocado");
            if (avocado == null) return json;
            JSONArray cards = avocado.optJSONArray("cards");
            if (cards == null) return json;

            JSONArray filtered = new JSONArray();
            for (int i = 0; i < cards.length(); i++) {
                JSONObject card = cards.optJSONObject(i);
                JSONObject cardInfo = card == null ? null : card.optJSONObject("card_info");
                if (cardInfo != null) {
                    JSONObject info = card.optJSONObject("info");
                    if ((more && isMoreCard(cardInfo, info))
                            || (feed && matches(info, "mediafeedcard"))
                            || (hotels && matches(info, "hotelnearbyhotsale2"))
                            || (relatedBusinesses && matches(info, "meglocalrelated"))) continue;
                }
                filtered.put(cards.opt(i));
            }
            if (filtered.length() == cards.length()) return json;
            avocado.put("cards", filtered);
            return root.toString();
        } catch (JSONException ignored) {
            return json;
        }
    }

    private static boolean isMoreCard(JSONObject cardInfo, JSONObject info) {
        String group = cardInfo.isNull("module_name") ? "" : cardInfo.optString("module_name", "");
        if ("更多".equals(group)) return true;
        if (!group.isEmpty() && !"未分类".equals(group)) return false;
        return matches(info, "mediaslidenewcard") || matches(info, "recommendoilstation");
    }

    private static boolean matches(JSONObject info, String module) {
        if (info == null) return false;
        String file = info.isNull("file_name") ? "" : info.optString("file_name", "");
        if (!file.isEmpty()) return file.startsWith(module + ".") && file.endsWith(".js");
        return module.equals(info.optString("name", ""));
    }
}
