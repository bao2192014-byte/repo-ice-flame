package com.example.bloxfruits.client.hud;

import com.example.bloxfruits.network.Network;

/** Plain data holder: no client-only imports, so it is safe to reference from the packet class. */
public final class ClientFruitData {
    public static Network.Sync state;
    public static void accept(Network.Sync s) { state = s; }
}
