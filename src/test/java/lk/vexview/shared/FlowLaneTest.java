package lk.vexview.shared;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.*;

public class FlowLaneTest {
    private final FlowLane lane = new FlowLane();
    private final List<String> drawn = new ArrayList<>();
    private int bars;
    private int alpha;
    private int top;
    private int bottom;

    private static FlowLane.Message message(String text, int opacity, int pixels) {
        String bg = Boolean.toString(opacity > 0);
        String packet = "<FlowView><#>15<#>" + text + "<#>" + bg + "<#>aervexhorn:1:" + opacity + ":" + pixels + "<#>" + bg;
        return FlowLane.read(packet.split("<#>", 7));
    }

    private void draw(int width, int height, int y, int color) {
        drawn.clear();
        bars = 0;
        lane.draw(width, height, y, color, (left, t, right, b, argb) -> {
            bars++;
            assertEquals(0, left);
            assertEquals(width, right);
            top = t;
            bottom = b;
            alpha = argb >>> 24;
        }, (text, x, lineY, rgb) -> {
            assertEquals(0xFFFFFF, rgb);
            drawn.add(text + "@" + x + "," + lineY);
        });
    }

    @Test
    public void oneBackgroundAndTenPixelsBetweenMessages() {
        lane.add(message("§l甲", 121, 14));
        lane.add(message("B", 121, 14));
        for (int i = 0; i < 19; i++) assertTrue(lane.move(64, text -> 9));
        draw(64, 480, 72, 0x79000000);
        assertEquals(Arrays.asList("§l甲§f@45,75.0"), drawn);
        assertTrue(lane.move(64, text -> 6));
        draw(64, 480, 72, 0x79000000);
        assertEquals(Arrays.asList("§l甲§f@44,75.0", "B§f@63,75.0"), drawn);
        assertEquals(1, bars);
        assertEquals(72, top);
        assertEquals(86, bottom);
        assertEquals(121, alpha);
        draw(100, 480, 72, 0x07000000);
        assertEquals(Arrays.asList("§l甲§f@80,75.0", "B§f@99,75.0"), drawn);
        assertEquals(7, alpha);
    }

    @Test
    public void keepsGlyphsAtNegativeXAndFinishesAfterLastMessage() {
        lane.add(message("甲乙", 166, 20));
        for (int i = 0; i < 41; i++) assertTrue(lane.move(40, text -> 16));
        draw(40, 100, 100, 0x79000000);
        assertEquals(Arrays.asList("甲乙§f@-1,86.0"), drawn);
        assertEquals(166, alpha);
        assertEquals(100, bottom);
        lane.add(message("C", 166, 20));
        assertTrue(lane.move(40, text -> 5));
        draw(40, 100, 100, 0x79000000);
        assertEquals(Arrays.asList("甲乙§f@-2,86.0", "C§f@39,86.0"), drawn);
        for (int i = 0; i < 44; i++) assertTrue(lane.move(40, text -> 5));
        assertFalse(lane.move(40, text -> 5));
        draw(40, 100, 100, 0x07000000);
        assertTrue(drawn.isEmpty());
        assertEquals(1, bars);
        assertTrue(alpha < 166);
        lane.add(message("D", 0, 14));
        assertTrue(lane.move(40, text -> 5));
        draw(40, 100, 15, 0x79000000);
        assertEquals(Arrays.asList("D§f@39,18.0"), drawn);
        assertEquals(0, bars);
    }

    @Test
    public void multilineSpacingUsesTheWidestLineAndClipsAtTheBottom() {
        lane.add(message("a\r\n长文本\nb", 255, 14));
        lane.add(message("Z", 255, 14));
        for (int i = 0; i < 35; i++) assertTrue(lane.move(70, text -> text.startsWith("长") ? 24 : 6));
        draw(70, 100, 99, 0x79000000);
        assertEquals(Arrays.asList("a§f@35,71.0", "长文本§f@35,81.0", "b§f@35,91.0", "Z§f@69,81.0"), drawn);
        assertEquals(255, alpha);
        assertEquals(30, bottom - top);
        draw(70, 20, 19, 0x79000000);
        assertEquals(Arrays.asList("a§f@35,1.0", "长文本§f@35,11.0", "Z§f@69,6.0"), drawn);
    }

    @Test
    public void centersSingleLineOnOddBackgroundHeight() {
        lane.add(message("[大喇叭] [SVIP+]", 166, 13));
        assertTrue(lane.move(320, text -> 96));
        draw(320, 240, 36, 0x79000000);
        assertEquals(36, top);
        assertEquals(49, bottom);
        assertEquals(Arrays.asList("[大喇叭] [SVIP+]§f@319,38.5"), drawn);
    }

    @Test
    public void ignoresUnknownAndInvalidExtensions() {
        assertNull(FlowLane.read("<FlowView><#>15<#>A<#>true".split("<#>")));
        for (String style : Arrays.asList("aervexhorn:2:111:14", "aervexhorn:1:abc:14", "aervexhorn:1:0:14", "other")) {
            assertNull(FlowLane.read(("<FlowView><#>15<#>A<#>true<#>" + style + "<#>true").split("<#>")));
        }
        assertNull(message("A", 256, 14));
        assertNull(message("A", -1, 14));
        assertNull(message("A", 121, -1));
    }
}
