package sh.aki.japanesechat.convert;

/**
 * Leaves a service alone for a while after it failed a few times in a row, so that messages do not each wait for
 * an answer that is not coming. After the pause one failure is enough for the next one.
 */
final class Rest {

    private final int failures;
    private final long millis;
    private int failed;
    private long until;

    Rest(int failures, long millis) {
        this.failures = failures;
        this.millis = millis;
    }

    synchronized boolean resting(long now) {
        return now < until;
    }

    synchronized void failed(long now) {
        if (++failed >= failures) {
            until = now + millis;
        }
    }

    synchronized void worked() {
        failed = 0;
        until = 0;
    }
}
