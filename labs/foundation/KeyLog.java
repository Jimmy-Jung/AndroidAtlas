// 정준영 · 2026-12-21
import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class KeyLog implements Closeable {
    private final List<Integer> keys;
    private boolean closed;

    public KeyLog(List<Integer> keys) {
        this.keys = new ArrayList<>(keys);
    }

    public static int first(List<? extends Number> input) {
        return input.get(0).intValue();
    }

    public static void replay(List<? extends Number> input, List<? super Integer> output) {
        for (Number key : input) output.add(key.intValue());
    }

    public String read() throws IOException {
        if (closed) throw new IOException("closed");
        if (keys.isEmpty()) return null;
        if (keys.contains(-1)) throw new IOException("broken");
        return keys.toString();
    }

    public void visit(Consumer<String> callback) throws IOException {
        callback.accept(read());
    }

    @Override public void close() {
        closed = true;
    }

    public boolean isClosed() {
        return closed;
    }
}
