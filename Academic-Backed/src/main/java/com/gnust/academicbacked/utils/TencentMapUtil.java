package com.gnust.academicbacked.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 腾讯地图距离计算工具类
 * 专门用于计算两个地点之间的距离并返回格式化结果
 */
@Slf4j
public class TencentMapUtil {

    // 腾讯地图API密钥
    public static final String KEY = "<YOUR_TENCENT_MAP_KEY>";

    // 地理编码API地址
    private static final String GEOCODER_URL = "https://apis.map.qq.com/ws/geocoder/v1/";

    // 距离矩阵API地址
    private static final String DISTANCE_MATRIX_URL = "https://apis.map.qq.com/ws/distance/v1/matrix";

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final CloseableHttpClient httpClient = HttpClients.createDefault();

    /**
     * 计算两个地址之间的距离并返回格式化结果
     * @param fromAddress 起点地址
     * @param toAddress 终点地址
     * @return 格式化距离字符串 (<100m, <1km, <10km, >10km)
     */
    public static String calculateFormattedDistance(String fromAddress, String toAddress) {
        try {
            // 1. 地址转坐标
            Map<String, Double> fromLocation = geocodeAddress(fromAddress);
            Map<String, Double> toLocation = geocodeAddress(toAddress);

            if (fromLocation == null || toLocation == null) {
                log.warn("地址解析失败: {} -> {}", fromAddress, toAddress);
                return "距离未知";
            }

            // 2. 计算距离
            Map<String, Integer> distanceInfo = calculateDistance(
                    String.valueOf(fromLocation.get("lat")),
                    String.valueOf(fromLocation.get("lng")),
                    String.valueOf(toLocation.get("lat")),
                    String.valueOf(toLocation.get("lng")),
                    "driving"
            );

            if (distanceInfo == null || distanceInfo.get("distance") == null) {
                return "距离未知";
            }

            // 3. 格式化距离
            return formatDistance(distanceInfo.get("distance"));

        } catch (Exception e) {
            log.error("计算距离异常: {} -> {}", fromAddress, toAddress, e);
            return "距离未知";
        }
    }

    /**
     * 计算两个坐标点之间的距离并返回格式化结果
     * @param fromLat 起点纬度
     * @param fromLng 起点经度
     * @param toLat 终点纬度
     * @param toLng 终点经度
     * @return 格式化距离字符串
     */
    public static String calculateFormattedDistance(String fromLat, String fromLng,
                                                    String toLat, String toLng) {
        try {
            Map<String, Integer> distanceInfo = calculateDistance(fromLat, fromLng, toLat, toLng, "driving");

            if (distanceInfo == null || distanceInfo.get("distance") == null) {
                return "距离未知";
            }

            return formatDistance(distanceInfo.get("distance"));

        } catch (Exception e) {
            log.error("计算距离异常: {} -> {}", fromLat + "," + fromLng, toLat + "," + toLng, e);
            return "距离未知";
        }
    }

    /**
     * 格式化距离
     * @param distance 距离(米)
     * @return 格式化字符串 (<100m, <1km, <10km, >10km)
     */
    private static String formatDistance(int distance) {
        if (distance < 100) {
            return "<100m";
        } else if (distance < 1000) {
            return "<1km";
        } else if (distance < 5000) {
            return "<5km";
        } else if (distance < 10000) {
            return "<10km";
        } else {
            return ">10km";
        }
    }

    /**
     * 地理编码 - 地址转坐标
     */
    public static Map<String, Double> geocodeAddress(String address) throws IOException {
        String url = buildGeocoderUrl(address);
        String response = executeGetRequest(url);

        Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);

        Integer status = (Integer) responseMap.get("status");
        if (status != null && status == 0) {
            Map<String, Object> result = (Map<String, Object>) responseMap.get("result");
            if (result != null) {
                Map<String, Object> location = (Map<String, Object>) result.get("location");
                if (location != null) {
                    Double lat = (Double) location.get("lat");
                    Double lng = (Double) location.get("lng");

                    Map<String, Double> locationMap = new HashMap<>();
                    locationMap.put("lat", lat);
                    locationMap.put("lng", lng);
                    return locationMap;
                }
            }
        }

        log.warn("地址解析失败: {}, 响应: {}", address, response);
        return null;
    }

    /**
     * 计算两个坐标点之间的距离
     */
    private static Map<String, Integer> calculateDistance(String fromLat, String fromLng,
                                                          String toLat, String toLng, String mode) throws IOException {
        Map<String, Object> request = new HashMap<>();
        request.put("mode", mode);
        request.put("from", fromLat + "," + fromLng);
        request.put("to", toLat + "," + toLng);
        request.put("key", KEY);

        log.info("距离计算请求: from={},{} to={},{}", fromLat, fromLng, toLat, toLng);

        String response = executePostRequest(request);
        log.info("距离计算响应: {}", response);

        Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);

        Integer status = (Integer) responseMap.get("status");
        if (status != null && status == 0) {
            Map<String, Object> result = (Map<String, Object>) responseMap.get("result");
            if (result != null) {
                java.util.List<Object> rows = (java.util.List<Object>) result.get("rows");
                if (rows != null && !rows.isEmpty()) {
                    Map<String, Object> firstRow = (Map<String, Object>) rows.get(0);
                    java.util.List<Object> elements = (java.util.List<Object>) firstRow.get("elements");
                    if (elements != null && !elements.isEmpty()) {
                        Map<String, Object> element = (Map<String, Object>) elements.get(0);

                        // 修复：检查距离是否存在，而不是检查status
                        Integer distance = (Integer) element.get("distance");
                        if (distance != null) {
                            Integer duration = (Integer) element.get("duration");

                            Map<String, Integer> distanceMap = new HashMap<>();
                            distanceMap.put("distance", distance);
                            distanceMap.put("duration", duration);

                            log.info("距离计算成功: {}米, {}秒", distance, duration);
                            return distanceMap;
                        } else {
                            // 如果距离为null，再检查status
                            Integer elementStatus = (Integer) element.get("status");
                            log.warn("距离计算元素状态异常: status={}", elementStatus);
                        }
                    }
                }
            }
            log.warn("距离计算响应结构异常: {}", response);
        } else {
            String message = (String) responseMap.get("message");
            log.error("距离计算API失败: status={}, message={}", status, message);
        }

        log.warn("距离计算失败: {} -> {}, 响应: {}",
                fromLat + "," + fromLng, toLat + "," + toLng, response);
        return null;
    }

    /**
     * 构建地理编码URL
     */
    private static String buildGeocoderUrl(String address) throws UnsupportedEncodingException {
        String encodedAddress = URLEncoder.encode(address, "UTF-8");
        return GEOCODER_URL + "?address=" + encodedAddress + "&key=" + KEY;
    }

    /**
     * 执行GET请求
     */
    private static String executeGetRequest(String url) throws IOException {
        HttpGet httpGet = new HttpGet(url);
        try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
            HttpEntity entity = response.getEntity();
            return EntityUtils.toString(entity);
        }
    }

    /**
     * 执行POST请求
     */
    private static String executePostRequest(Object request) throws IOException {
        HttpPost httpPost = new HttpPost(TencentMapUtil.DISTANCE_MATRIX_URL);
        httpPost.setHeader("Content-Type", "application/json");

        String jsonBody = objectMapper.writeValueAsString(request);
        httpPost.setEntity(new StringEntity(jsonBody, StandardCharsets.UTF_8));

        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            HttpEntity entity = response.getEntity();
            return EntityUtils.toString(entity);
        }
    }
}