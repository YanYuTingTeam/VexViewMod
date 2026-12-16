/*
 * Decompiled with CFR 0.152.
 */
package lk.vexview.mc1122.net.packet;

import lk.vexview.mc1122.net.packet.Packet;

public class PacketKeyPress
extends Packet {
    public PacketKeyPress(String string) {
        super("key_press", string, "null");
    }
}
