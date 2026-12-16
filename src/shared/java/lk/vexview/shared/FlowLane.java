package lk.vexview.shared;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.ToIntFunction;

public final class FlowLane {
    private static final int GAP = 10;
    private static final int LINE_HEIGHT = 10;
    private static final int GLYPH_HEIGHT = 8;
    private static final int ORIGINAL_ALPHA = 0x79;
    private final Deque<Message> waiting = new ArrayDeque<>();
    private final Deque<Message> visible = new ArrayDeque<>();
    private int alpha;
    private int pixels;
    private int lines = 1;

    public static Message read(String[] fields) {
        if (fields.length != 6 || !fields[4].startsWith("aervexhorn:1:") || !fields[3].equals(fields[5])) {
            return null;
        }
        String[] style = fields[4].split(":", 5);
        if (style.length != 4) return null;
        try {
            int alpha = Integer.parseInt(style[2]);
            int pixels = Integer.parseInt(style[3]);
            if (alpha < 0 || alpha > 255 || pixels < LINE_HEIGHT
                    || !fields[3].equals(Boolean.toString(alpha > 0))) return null;
            return new Message(fields[2], alpha, pixels);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public void add(Message message) {
        waiting.addLast(message);
    }

    public boolean move(int screenWidth, ToIntFunction<String> measure) {
        for (Message message : visible) message.distance++;
        while (!visible.isEmpty() && visible.getFirst().distance > screenWidth + visible.getFirst().width) {
            visible.removeFirst();
        }
        // distance 从右边缘算起, 前一条的末尾留出间距后才让下一条进入.
        Message tail = visible.peekLast();
        if (!waiting.isEmpty() && (tail == null || tail.distance > tail.width + GAP)) {
            Message next = waiting.removeFirst();
            for (String line : next.text) next.width = Math.max(next.width, measure.applyAsInt(line));
            visible.addLast(next);
            alpha = next.alpha;
            pixels = next.pixels;
        }
        if (visible.isEmpty()) return false;
        lines = 1;
        for (Message message : visible) lines = Math.max(lines, message.text.length);
        return true;
    }

    public void draw(int width, int height, int y, int color, Background background, Text font) {
        int rows = Math.min(lines, Math.max(1, height / LINE_HEIGHT));
        int bar = Math.min(height, Math.max(pixels, rows * LINE_HEIGHT));
        int top = Math.max(0, Math.min(y, height - bar));
        int opacity = Math.round((color >>> 24) * alpha / (float) ORIGINAL_ALPHA);
        if (opacity > 0) background.draw(0, top, width, top + bar, opacity << 24);
        for (Message message : visible) {
            int count = Math.min(rows, message.text.length);
            int textHeight = (count - 1) * LINE_HEIGHT + GLYPH_HEIGHT;
            float textY = top + Math.max(0, bar - textHeight) * 0.5f;
            for (int i = 0; i < count; i++) {
                font.draw(message.text[i], width - message.distance, textY + i * LINE_HEIGHT, 0xFFFFFF);
            }
        }
    }

    public interface Background {
        void draw(int left, int top, int right, int bottom, int color);
    }

    public interface Text {
        void draw(String text, int x, float y, int color);
    }

    public static final class Message {
        private final String[] text;
        private final int alpha;
        private final int pixels;
        private int width;
        private int distance = 1;

        private Message(String text, int alpha, int pixels) {
            this.text = text.split("\\r?\\n", -1);
            for (int i = 0; i < this.text.length; i++) this.text[i] += "\u00a7f";
            this.alpha = alpha;
            this.pixels = pixels;
        }
    }
}
