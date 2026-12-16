/*
 * Decompiled with CFR 0.152.
 */
package lk.vexview.mc1122.net.packet;

import lk.vexview.mc1122.net.packet.Packet;

public class PacketTextField
extends Packet {
    public PacketTextField(String string, int n) {
        super("fieldtext", string, n + "");
    }
}
