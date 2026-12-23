package sh.aki.japanesechat.convert;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Kana to kanji with Google Input Tools. The service is unofficial, so every failure simply
 * means "no kanji" and the caller falls back to kana. Results are cached.
 */
public final class GoogleInputTools {

    private static final int CACHE_SIZE = 2000;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private final Map<String, String> cache = Collections.synchronizedMap(new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > CACHE_SIZE;
        }
    });
    private final Rest rest = new Rest(2, 30_000);
    private final String url;

    public GoogleInputTools() {
        this("https://inputtools.google.com/request?itc=ja-t-i0-und&num=1&cp=0&cs=1&ie=utf-8&oe=utf-8&text=");
    }

    GoogleInputTools(String url) {
        this.url = url;
    }

    /** Blocks until {@link System#nanoTime()} reaches {@code deadline} at most. Never call it on the main thread. */
    public Optional<String> convert(String kana, long deadline) {
        String hit = cache.get(kana);
        if (hit != null) {
            return Optional.of(hit);
        }
        if (rest.resting(System.currentTimeMillis())) {
            return Optional.empty();
        }
        long left = deadline - System.nanoTime();
        if (left <= 0) {
            return Optional.empty();
        }
        CompletableFuture<HttpResponse<String>> answer = null;
        try {
            URI uri = URI.create(url + URLEncoder.encode(kana, StandardCharsets.UTF_8));
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofNanos(left)).GET().build();
            // The timeout of a request ends with the headers; get() also covers an answer that stops halfway.
            answer = http.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> response = answer.get(left, TimeUnit.NANOSECONDS);
            if (response.statusCode() != 200) {
                rest.failed(System.currentTimeMillis());
                return Optional.empty();
            }
            rest.worked();
            Optional<String> result = parse(response.body());
            result.ifPresent(r -> cache.put(kana, r));
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception e) {
            rest.failed(System.currentTimeMillis());
            return Optional.empty();
        } finally {
            if (answer != null) {
                answer.cancel(true);
            }
        }
    }

    /** {@code ["SUCCESS",[["input",["candidate",...],...]],...]} */
    static Optional<String> parse(String json) {
        try {
            JsonArray root = JsonParser.parseString(json).getAsJsonArray();
            if (!"SUCCESS".equals(root.get(0).getAsString())) {
                return Optional.empty();
            }
            StringBuilder out = new StringBuilder();
            for (var segment : root.get(1).getAsJsonArray()) {
                JsonArray candidates = segment.getAsJsonArray().get(1).getAsJsonArray();
                if (candidates.isEmpty()) {
                    return Optional.empty();
                }
                out.append(candidates.get(0).getAsString());
            }
            return out.isEmpty() ? Optional.empty() : Optional.of(out.toString());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
