package com.eternal130.tfcpfix.core;

/**
 * Selection state of a detailed block. It lives on the tile entity so the
 * client and the server cannot overwrite each other's selected sub-block.
 */
public interface DetailedSelection {
    int getSelX();

    int getSelY();

    int getSelZ();

    void setSelX(int x);

    void setSelY(int y);

    void setSelZ(int z);

    void resetSelection();
}
