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
        int headpatTicks
) {
    public boolean isBeingHeadpatted() {
        return headpatTicks > 0;
    }
}
