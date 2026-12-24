package mediaportal.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class PopularityService {
    private static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");
    private final StringRedisTemplate redis;

    public PopularityService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public record PopularItem(String type, long id, long views) {
    }

    private String ratingKey(LocalDate date) {
        return "popular:" + date;
    }

    // При ответе из кеша getById не выполняется, поэтому просмотр считаем в контроллере.
    public void recordView(String type, Long id) {
        LocalDate today = LocalDate.now(MOSCOW);
        String key = ratingKey(today);
        redis.opsForZSet().incrementScore(key, type + ":" + id, 1);
        redis.expireAt(key, today.plusDays(1).atStartOfDay(MOSCOW).toInstant());
    }

    public void remove(String type, Long id) {
        redis.opsForZSet().remove(ratingKey(LocalDate.now(MOSCOW)), type + ":" + id);
    }

    public List<PopularItem> getTop() {
        String key = ratingKey(LocalDate.now(MOSCOW));
        var entries = redis.opsForZSet().reverseRangeWithScores(key, 0, 9);
        List<PopularItem> top = new ArrayList<>();
        for (var entry : entries) {
            String[] parts = entry.getValue().split(":"); // например, article:5
            String type = parts[0];
            long id = Long.parseLong(parts[1]);
            long views = entry.getScore().longValue();
            top.add(new PopularItem(type, id, views));
        }
        return top;
    }
}
