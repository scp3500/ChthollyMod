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
 * Ice-blue & violet expanding magic aura ring + swirling rune sparks for CardTagEnum.Magic cards.
 */
public class MagicAuraEffect extends AbstractGameEffect {
    private final float x;
    private final float y;
    private final int intensity;
    private final TextureAtlas.AtlasRegion ringImg = ImageMaster.WHITE_RING;
    private boolean spawned = false;

    public MagicAuraEffect(float x, float y, int intensity) {
        this.x = x;
        this.y = y;
        this.intensity = Math.max(1, Math.min(intensity, 6));
        this.duration = this.startingDuration = 0.48F;
        this.color = new Color(0.55F, 0.45F, 1.0F, 0.85F);
    }

    @Override
    public void update() {
        if (!this.spawned) {
            this.spawned = true;
            if (AbstractDungeon.effectsQueue != null) {
                int sparks = 8 + this.intensity * 4;
                for (int i = 0; i < sparks; i++) {
                    AbstractDungeon.effectsQueue.add(new MagicRuneSpark(this.x, this.y, this.intensity));
                }
            }
        }
        this.duration -= Gdx.graphics.getDeltaTime();
        if (this.duration <= 0.0F) {
            this.isDone = true;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        float progress = 1.0F - (this.duration / this.startingDuration);
        float sc = (0.35F + (0.95F + this.intensity * 0.12F) * Interpolation.pow2Out.apply(progress)) * Settings.scale;
        this.color.a = Interpolation.pow2Out.apply(0.85F, 0.0F, progress);

        sb.setBlendFunction(770, 1);
        sb.setColor(this.color);
        sb.draw(
                this.ringImg,
                this.x - this.ringImg.packedWidth / 2.0F,
                this.y - this.ringImg.packedHeight / 2.0F,
                this.ringImg.packedWidth / 2.0F,
                this.ringImg.packedHeight / 2.0F,
                this.ringImg.packedWidth,
                this.ringImg.packedHeight,
                sc,
                sc * 0.55F,
                0.0F
        );
        sb.setBlendFunction(770, 771);
    }

    @Override
    public void dispose() {
    }

    private static class MagicRuneSpark extends AbstractGameEffect {
        private final TextureAtlas.AtlasRegion img = ImageMaster.GLOW_SPARK;
        private float angle;
        private float radius;
        private final float cx, cy;
        private final float angularSpeed;
        private final float radialSpeed;
        private float liftY;

        MagicRuneSpark(float cx, float cy, int intensity) {
            this.cx = cx;
            this.cy = cy;
            this.angle = MathUtils.random(0.0F, MathUtils.PI2);
            this.radius = MathUtils.random(25.0F, 65.0F) * Settings.scale;
            this.angularSpeed = MathUtils.random(3.0F, 6.0F);
            this.radialSpeed = MathUtils.random(40.0F, 95.0F + intensity * 18.0F) * Settings.scale;
            this.duration = this.startingDuration = MathUtils.random(0.42F, 0.72F);
            this.scale = MathUtils.random(0.45F, 0.95F) * Settings.scale;
            this.color = MathUtils.randomBoolean(0.55F)
                    ? new Color(0.65F, 0.35F, 1.0F, 1.0F)
                    : new Color(0.32F, 0.85F, 1.0F, 1.0F);
        }

        @Override
        public void update() {
            float dt = Gdx.graphics.getDeltaTime();
            this.duration -= dt;
            if (this.duration <= 0.0F) {
                this.isDone = true;
                return;
            }
            this.angle += this.angularSpeed * dt;
            this.radius += this.radialSpeed * dt;
            this.liftY += 55.0F * Settings.scale * dt;
            this.color.a = this.duration / this.startingDuration;
        }

        @Override
        public void render(SpriteBatch sb) {
            float px = this.cx + MathUtils.cos(this.angle) * this.radius;
            float py = this.cy + MathUtils.sin(this.angle) * this.radius * 0.45F + this.liftY;
            sb.setBlendFunction(770, 1);
            sb.setColor(this.color);
            sb.draw(
                    this.img,
                    px - this.img.packedWidth / 2.0F,
                    py - this.img.packedHeight / 2.0F,
                    this.img.packedWidth / 2.0F,
                    this.img.packedHeight / 2.0F,
                    this.img.packedWidth,
                    this.img.packedHeight,
                    this.scale,
                    this.scale,
                    this.angle * MathUtils.radiansToDegrees
            );
            sb.setBlendFunction(770, 771);
        }

        @Override
        public void dispose() {
        }
    }
}
