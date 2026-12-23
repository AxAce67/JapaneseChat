package sh.aki.japanesechat.convert;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoogleInputToolsTest {

    @Test
    void parsesCandidates() {
        assertEquals(Optional.of("今日は"), GoogleInputTools.parse(
                "[\"SUCCESS\",[[\"きょうは\",[\"今日は\",\"京は\"],[],{\"candidate_type\":[0,0]}]]]"));
        assertEquals(Optional.of("今日はいい天気"), GoogleInputTools.parse(
                "[\"SUCCESS\",[[\"きょうは\",[\"今日は\"]],[\"いいてんき\",[\"いい天気\"]]]]"));
    }

    @Test
    void failuresAreEmpty() {
        assertEquals(Optional.empty(), GoogleInputTools.parse("[\"FAILED_TO_PARSE_REQUEST_BODY\"]"));
        assertEquals(Optional.empty(), GoogleInputTools.parse("[\"SUCCESS\",[[\"x\",[]]]]"));
        assertEquals(Optional.empty(), GoogleInputTools.parse("<html>"));
        assertEquals(Optional.empty(), GoogleInputTools.parse("[]"));
    }

    @Test
    @Timeout(10)
    void doesNotWaitForAnAnswerThatStopsHalfway() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread t = new Thread(() -> {
                try {
                    Socket s = server.accept(); // stays open
                    s.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 100\r\n\r\n[".getBytes(StandardCharsets.US_ASCII));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
            t.setDaemon(true);
            t.start();
            GoogleInputTools tools = new GoogleInputTools("http://127.0.0.1:" + server.getLocalPort() + "/?text=");
            long start = System.nanoTime();
            assertEquals(Optional.empty(), tools.convert("きょう", start + 500_000_000L));
            assertTrue(System.nanoTime() - start < 3_000_000_000L);
        }
    }
}
