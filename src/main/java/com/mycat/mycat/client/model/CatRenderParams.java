package com.mycat.mycat.client.model;

/**
 * Per-frame animation parameters passed to CatEarsModel and CatTailModel.
 */
public record CatRenderParams(
        float ageInTicks,
        float walkAnimationPos,
        float walkAnimationSpeed,
        boolean crouching,
        boolean frozen,
        boolean sitting,
        int headpatTicks,
        int hugTicks
) {
    public boolean isBeingHeadpatted() {
        return headpatTicks > 0;
    }

    public boolean isHugging() {
        return hugTicks > 0;
    }
}
