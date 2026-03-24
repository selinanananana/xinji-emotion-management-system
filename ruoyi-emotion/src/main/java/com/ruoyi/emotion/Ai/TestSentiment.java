package com.ruoyi.emotion.Ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.emotion.domain.BizMoodDiary;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
public class TestSentiment {

    public static BizMoodDiary testSentiment(BizMoodDiary bizMoodDiary) {
        String apiUrl = "http://127.0.0.1:5000/sentiment";
        ObjectMapper mapper = new ObjectMapper();

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(45000)
                .setSocketTimeout(45000)
                .build();

        try (CloseableHttpClient client = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build()) {

            HttpPost post = new HttpPost(apiUrl);
            post.setHeader("Content-Type", "application/json");

            Map<String, String> paramMap = new HashMap<>();
            paramMap.put("text", bizMoodDiary.getContent());
            String json = mapper.writeValueAsString(paramMap);
            post.setEntity(new StringEntity(json, StandardCharsets.UTF_8));

            try (CloseableHttpResponse response = client.execute(post)) {
                String respStr = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                System.out.println("=== Flask API 响应 ===");
                System.out.println(respStr);
                System.out.println("=====================");

                Map<String, Object> result = mapper.readValue(respStr, Map.class);

                if (result.get("advice") != null) {
                    bizMoodDiary.setAiReply((String) result.get("advice"));
                }
                if (result.get("mood") != null) {
                    bizMoodDiary.setSentiment((String) result.get("mood"));
                }
                if (result.get("score") != null) {
                    bizMoodDiary.setScore(new BigDecimal(result.get("score").toString()));
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            bizMoodDiary.setAiReply("AI分析失败");
            bizMoodDiary.setSentiment("未知");
            bizMoodDiary.setScore(BigDecimal.valueOf(0.5));
        }

        return bizMoodDiary;
    }
    public static CompletableFuture<BizMoodDiary> testSentimentAsync(BizMoodDiary diary) {
        return CompletableFuture.supplyAsync(() -> testSentiment(diary));
    }
}
