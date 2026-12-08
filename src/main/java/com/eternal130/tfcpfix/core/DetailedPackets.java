package com.eternal130.tfcpfix.core;

/**
 * Packet types added by the addon for detailed blocks. The original update and
 * activate types stay on the TerraFirmaCraft+ tile entity.
 */
public final class DetailedPackets {
    /** Carries several removed voxel indices in one update. */
    public static final byte PACKET_UPDATE_MANY = 2;

    private DetailedPackets() {
    }
}
