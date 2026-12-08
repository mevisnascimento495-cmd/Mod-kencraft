package dev.kosmx.playerAnim.impl.neoforge;

/**
 * Binary-compatible shim for the upstream Player Animator platform hook.
 * BendyLib's optional model-bending path is disabled in this Forge port.
 */
public final class HelperImpl {
    private HelperImpl() {
    }

    public static boolean isBendyLibPresent() {
        return false;
    }
}
