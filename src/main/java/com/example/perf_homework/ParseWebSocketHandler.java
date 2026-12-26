package com.example.perf_homework;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ParseWebSocketHandler extends TextWebSocketHandler {

    private static final Pattern DELAY_PATTERN =
            Pattern.compile("\"delayMs\"\\s*:\\s*(\\d+)");

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(4);

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        long delayMs = 5000;

        Matcher matcher = DELAY_PATTERN.matcher(payload);
        if (matcher.find()) {
            delayMs = Long.parseLong(matcher.group(1));
        }

        long finalDelayMs = delayMs;

        scheduler.schedule(() -> {
            try {
                String json = "{\"status\":\"DONE\",\"mode\":\"websocket\",\"data\":"
                        + generateParsedDataJson() + "}";
                synchronized (session) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(json));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, finalDelayMs, TimeUnit.MILLISECONDS);
    }

    public static List<Map<String, Object>> generateParsedData() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", i);
            item.put("title", "Java Developer #" + i);
            item.put("company", "Company-" + i);
            item.put("salary", 100000 + i * 10000);
            list.add(item);
        }
        return list;
    }

    public static String generateParsedDataJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 1; i <= 10; i++) {
            if (i > 1) sb.append(",");
            sb.append("{\"id\":").append(i)
                    .append(",\"title\":\"Java Developer #").append(i).append("\"")
                    .append(",\"company\":\"Company-").append(i).append("\"")
                    .append(",\"salary\":").append(100000 + i * 10000)
                    .append("}");
        }
        sb.append("]");
        return sb.toString();
    }
}