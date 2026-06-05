package com.fresh.delivery.controller;

import com.fresh.delivery.util.R;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

@RestController
@RequestMapping("/api/geocode")
public class GeocodeController {

    private static final String MAP_KEY = "WLFBZ-KZKLI-TN5GV-UOX7H-MOJM2-WTFGU";
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 地址 → 经纬度（正向地理编码）
     */
    @GetMapping
    public R<?> geocode(@RequestParam String address) {
        try {
            String encoded = URLEncoder.encode(address, StandardCharsets.UTF_8);
            String urlStr = "https://apis.map.qq.com/ws/geocoder/v1/?address="
                    + encoded + "&key=" + MAP_KEY + "&output=json";
            String body = httpGet(urlStr);
            System.out.println("[Geocode] raw response: " + body);

            @SuppressWarnings("unchecked")
            Map<String, Object> resp = objectMapper.readValue(body, Map.class);
            Integer status = (Integer) resp.get("status");
            if (status == null || status != 0) {
                return R.fail("地址解析失败: " + resp.get("message"));
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) resp.get("result");
            @SuppressWarnings("unchecked")
            Map<String, Object> location = (Map<String, Object>) result.get("location");

            return R.ok(Map.of(
                    "lat", location.get("lat"),
                    "lng", location.get("lng")
            ));
        } catch (Exception e) {
            return R.fail("地址解析异常: " + e.getMessage());
        }
    }

    /**
     * 经纬度 → 地址（逆地理编码）
     * 用于小程序定位后自动填充收货地址
     */
    @GetMapping("/reverse")
    public R<?> reverseGeocode(@RequestParam double lat, @RequestParam double lng) {
        try {
            String urlStr = "https://apis.map.qq.com/ws/geocoder/v1/?location="
                    + lat + "," + lng + "&key=" + MAP_KEY + "&output=json";
            String body = httpGet(urlStr);

            @SuppressWarnings("unchecked")
            Map<String, Object> resp = objectMapper.readValue(body, Map.class);
            Integer status = (Integer) resp.get("status");
            if (status == null || status != 0) {
                return R.fail("逆地址解析失败: " + resp.get("message"));
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) resp.get("result");
            @SuppressWarnings("unchecked")
            Map<String, Object> comp = (Map<String, Object>) result.get("address_component");

            String province = comp.getOrDefault("province", "").toString();
            String city     = comp.getOrDefault("city", "").toString();
            String district = comp.getOrDefault("district", "").toString();
            String street   = comp.getOrDefault("street", "").toString();
            String streetNo = comp.getOrDefault("street_number", "").toString();
            String detail   = (street + streetNo).isBlank()
                    ? result.getOrDefault("address", "").toString()
                    : street + streetNo;
            // 去掉 detail 中重复的省市区前缀
            if (detail.startsWith(province)) detail = detail.substring(province.length());
            if (detail.startsWith(city))     detail = detail.substring(city.length());
            if (detail.startsWith(district)) detail = detail.substring(district.length());

            return R.ok(Map.of(
                    "province", province,
                    "city",     city,
                    "district", district,
                    "detail",   detail.isBlank() ? result.getOrDefault("address", "").toString() : detail
            ));
        } catch (Exception e) {
            return R.fail("逆地址解析异常: " + e.getMessage());
        }
    }

    /**
     * 驾车路线规划 —— 返回真实道路路线、距离(m)、时长(s)
     */
    @GetMapping("/route")
    public R<?> drivingRoute(
            @RequestParam double fromLat, @RequestParam double fromLng,
            @RequestParam double toLat,   @RequestParam double toLng) {
        try {
            String urlStr = String.format(
                "https://apis.map.qq.com/ws/direction/v1/driving/?from=%.6f,%.6f&to=%.6f,%.6f&key=%s&output=json",
                fromLat, fromLng, toLat, toLng, MAP_KEY);
            String body = httpGet(urlStr);
            System.out.println("[Route] raw response: " + body);

            @SuppressWarnings("unchecked")
            Map<String, Object> resp = objectMapper.readValue(body, Map.class);
            int status = resp.get("status") instanceof Number
                    ? ((Number) resp.get("status")).intValue() : -1;
            if (status != 0) return R.fail("路线规划失败: " + resp.get("message"));

            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) resp.get("result");
            @SuppressWarnings("unchecked")
            java.util.List<Map<String, Object>> routes =
                    (java.util.List<Map<String, Object>>) result.get("routes");
            if (routes == null || routes.isEmpty()) return R.fail("无可用路线");

            Map<String, Object> route = routes.get(0);
            // Map.of() 不允许 null 值，用 getOrDefault 保证不为 null
            Object distance = route.getOrDefault("distance", 0);
            Object duration = route.getOrDefault("duration", 0);
            Object polyline = route.getOrDefault("polyline", java.util.List.of());
            if (distance == null) distance = 0;
            if (duration == null) duration = 0;
            if (polyline == null) polyline = java.util.List.of();
            return R.ok(Map.of(
                "distance", distance,
                "duration", duration,
                "polyline", polyline
            ));
        } catch (Exception e) {
            return R.fail("路线规划异常: " + e.getMessage());
        }
    }

    private String httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        int code = conn.getResponseCode();
        if (code != 200) throw new RuntimeException("HTTP " + code);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }
}
