package com.halfsword.ultratech.util;

/** Pure internal-edge rule; endpoint INPUT/OUTPUT routing is a separate concern. */
public final class ConduitLinkRules {
    private ConduitLinkRules() {
    }

    public static boolean canLink(boolean firstHasKind, int firstMode, boolean secondHasKind, int secondMode) {
        return firstHasKind && secondHasKind && enabled(firstMode) && enabled(secondMode);
    }

    private static boolean enabled(int mode) {
        // Persisted SideModeBlockEntity values: DISABLED=0, INPUT=1, OUTPUT=2, BOTH=3.
        // INPUT and OUTPUT intentionally do not create directed internal edges.
        return mode >= 1 && mode <= 3;
    }
}
