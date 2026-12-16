/*
 * Decompiled with CFR 0.152.
 */
package lk.vexview.mc1122.net.packet;

import lk.vexview.mc1122.net.packet.Packet;

public class PacketDownload
extends Packet {
    public PacketDownload(String string) {
        super("downloadfailed", string, "null");
    }
}
