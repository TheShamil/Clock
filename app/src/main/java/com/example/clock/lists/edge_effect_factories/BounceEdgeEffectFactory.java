package com.example.clock.lists.edge_effect_factories;

import android.graphics.Canvas;

import androidx.annotation.NonNull;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import androidx.recyclerview.widget.RecyclerView;

// Factory that adds to recycler view a bounce animation when it scrolls.
public class BounceEdgeEffectFactory extends RecyclerView.EdgeEffectFactory {
    // The magnitude of translation distance while the list is over-scrolled.
    private static final float OVERSCROLL_TRANSLATION_MAGNITUDE = 0.3f;
    // The magnitude of translation distance when the list reaches the edge on fling.
    private static final float FLING_TRANSLATION_MAGNITUDE = 0.3f;

    @NonNull
    @Override
    protected android.widget.EdgeEffect createEdgeEffect(@NonNull RecyclerView view, int direction) {
        return new android.widget.EdgeEffect(view.getContext()) {
            // A reference to the [SpringAnimation] for this RecyclerView used to bring the item back after the over-scroll effect.
            private SpringAnimation animation;

            @Override
            public void onPull(float deltaDistance) {
                super.onPull(deltaDistance);
                handlePull(deltaDistance);
            }

            @Override
            public void onPull(float deltaDistance, float displacement) {
                super.onPull(deltaDistance, displacement);
                handlePull(deltaDistance);
            }

            private void handlePull(float deltaDistance) {
                // Translate the recyclerView with the distance.
                float sign = direction == DIRECTION_BOTTOM ? -1 : 1;
                float translationYDelta = sign * view.getWidth() * deltaDistance * OVERSCROLL_TRANSLATION_MAGNITUDE;
                view.setTranslationY(view.getTranslationY() + translationYDelta);

                if (animation != null) animation.cancel();
            }

            @Override
            public void onRelease() {
                super.onRelease();
                // The finger is lifted. Start the animation to bring translation back to the resting state.
                if (view.getTranslationY() != 0f) {
                    animation = createAnimation();
                    animation.start();
                }
            }

            @Override
            public void onAbsorb(int velocity) {
                super.onAbsorb(velocity);
                // The list has reached the edge on fling.
                float sign = direction == DIRECTION_BOTTOM ? -1 : 1;
                float translationVelocity = sign * velocity * FLING_TRANSLATION_MAGNITUDE;

                if (animation != null) animation.cancel();
                animation = createAnimation();
                animation.setStartVelocity(translationVelocity);
                animation.start();
            }

            private SpringAnimation createAnimation() {
                return new SpringAnimation(view, SpringAnimation.TRANSLATION_Y).setSpring(new SpringForce()
                        .setFinalPosition(0)
                        .setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY)
                        .setStiffness(SpringForce.STIFFNESS_LOW));
            }

            @Override
            public boolean draw(Canvas canvas) {
                return false;
            }

            @Override
            public boolean isFinished() {
                return animation == null || !animation.isRunning();
            }
        };
    }
}