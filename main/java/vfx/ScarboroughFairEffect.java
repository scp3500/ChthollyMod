package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/**
 * Dreamy 4-color herb shimmer (Parsley green, Sage lavender, Rosemary gold, Thyme sky-blue)
 * drifting gently across the screen when playing Scarborough_Fair.
 */
public class ScarboroughFairEffect extends AbstractGameEffect {
    private static final Color[] HERB_COLORS = new Color[] {
            new Color(0.42F, 0.92F, 0.56F, 1.0F), // Parsley
            new Color(0.76F, 0.58F, 1.00F, 1.0F), // Sage
            new Color(1.00F, 0.86F, 0.45F, 1.0F), // Rosemary
            new Color(0.45F, 0.88F, 1.00F, 1.0F)  // Thyme
    };

    private float spawnTimer = 0.0F;

    public ScarboroughFairEffect() {
        this.duration = this.startingDuration = 1.4F;
    }

    @Override
    public void update() {
        float dt = Gdx.graphics.getDeltaTime();
        this.duration -= dt;
        this.spawnTimer -= dt;
        if (this.spawnTimer <= 0.0F && AbstractDungeon.effectsQueue != null) {
            this.spawnTimer = 0.045F;
            Color c = HERB_COLORS[MathUtils.random(HERB_COLORS.length - 1)].cpy();
            AbstractDungeon.effectsQueue.add(new HerbShimmer(c));
        }
        if (this.duration <= 0.0F) {
            this.isDone = true;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
    }

    @Override
    public void dispose() {
    }

    private static class HerbShimmer extends AbstractGameEffect {
        private final TextureAtlas.AtlasRegion img = ImageMaster.GLOW_SPARK_2;
        private float x, y;
        private final float vx, vy, phase;

        HerbShimmer(Color c) {
            this.color = c;
            this.x = MathUtils.random(Settings.WIDTH * 0.08F, Settings.WIDTH * 0.92F);
            this.y = MathUtils.random(Settings.HEIGHT * 0.18F, Settings.HEIGHT * 0.82F);
            this.vx = MathUtils.random(-35.0F, 45.0F) * Settings.scale;
            this.vy = MathUtils.random(25.0F, 75.0F) * Settings.scale;
            this.phase = MathUtils.random(0.0F, MathUtils.PI2);
            this.duration = this.startingDuration = MathUtils.random(0.95F, 1.65F);
            this.scale = MathUtils.random(0.55F, 1.25F) * Settings.scale;
            this.rotation = MathUtils.random(0.0F, 360.0F);
        }

        @Override
        public void update() {
            float dt = Gdx.graphics.getDeltaTime();
            this.duration -= dt;
            if (this.duration <= 0.0F) {
                this.isDone = true;
                return;
            }
            float p = 1.0F - (this.duration / this.startingDuration);
            this.x += (this.vx + MathUtils.sin(p * 5.0F + this.phase) * 32.0F * Settings.scale) * dt;
            this.y += this.vy * dt;
            this.rotation += 25.0F * dt;
            this.color.a = p < 0.25F
                    ? Interpolation.fade.apply(0.0F, 0.9F, p / 0.25F)
                    : Interpolation.fade.apply(0.9F, 0.0F, (p - 0.25F) / 0.75F);
        }

        @Override
        public void render(SpriteBatch sb) {
            sb.setBlendFunction(770, 1);
            sb.setColor(this.color);
            sb.draw(
                    this.img,
                    this.x - this.img.packedWidth / 2.0F,
                    this.y - this.img.packedHeight / 2.0F,
                    this.img.packedWidth / 2.0F,
                    this.img.packedHeight / 2.0F,
                    this.img.packedWidth,
                    this.img.packedHeight,
                    this.scale,
                    this.scale,
                    this.rotation
            );
            sb.setBlendFunction(770, 771);
        }

        @Override
        public void dispose() {
        }
    }
}
