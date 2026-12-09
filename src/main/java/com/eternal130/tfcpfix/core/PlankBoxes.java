package com.eternal130.tfcpfix.core;

/**
 * The collision boxes of the planks of a wood construct block, in block
 * coordinates. The tile entity implements this through the addon's Mixin
 * because the TFC class itself does not declare the method.
 */
public interface PlankBoxes {
    /**
     * The box of every plank in ascending plank number, each in an
     * {@code Object[1]} as the collision ray trace expects. The boxes are
     * shared, so callers must only read them.
     */
    Object[][] plankBoxes();
}
