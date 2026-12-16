/*
 * Decompiled with CFR 0.152.
 */
package lk.vexview.mc1122.net.packet;

import lk.vexview.mc1122.net.packet.Packet;

public class PacketWindow
extends Packet {
    public PacketWindow(String string) {
        super("client_window", string, "");
    }
}
