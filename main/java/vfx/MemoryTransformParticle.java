package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/**
 * Rising glowing spirit ember spawned around Chtholly's hair during dynamic hair-color transitions.
 */
public class MemoryTransformParticle extends AbstractGameEffect {
    private final TextureAtlas.AtlasRegion img;
    private float x;
    private float y;
    private final float vX;
    private final float vY;
    private final float swayFreq;
    private final float swayPhase;
    private final Color startColor;
    private final Color endColor;

    public MemoryTransformParticle(float originX, float originY, boolean toRed) {
        this.img = ImageMaster.GLOW_SPARK_2;
        this.duration = this.startingDuration = MathUtils.random(0.75F, 1.35F);
        this.x = originX + MathUtils.random(-52.0F, 52.0F) * Settings.scale;
        this.y = originY + MathUtils.random(-35.0F, 48.0F) * Settings.scale;
        this.vX = MathUtils.random(-22.0F, 22.0F) * Settings.scale;
        this.vY = MathUtils.random(45.0F, 105.0F) * Settings.scale;
        this.swayFreq = MathUtils.random(3.5F, 6.5F);
        this.swayPhase = MathUtils.random(0.0F, MathUtils.PI2);
        this.scale = MathUtils.random(0.45F, 1.15F) * Settings.scale;
        this.rotation = MathUtils.random(0.0F, 360.0F);
        if (toRed) {
            this.startColor = new Color(0.35F, 0.78F, 1.0F, 1.0F);
            this.endColor = new Color(1.0F, 0.25F, 0.22F, 1.0F);
        } else {
            this.startColor = new Color(1.0F, 0.30F, 0.25F, 1.0F);
            this.endColor = new Color(0.35F, 0.80F, 1.0F, 1.0F);
        }
        this.color = this.startColor.cpy();
        this.renderBehind = MathUtils.randomBoolean(0.35F);
    }

    @Override
    public void update() {
        float dt = Gdx.graphics.getDeltaTime();
        this.duration -= dt;
        if (this.duration <= 0.0F) {
            this.isDone = true;
            return;
        }
        float progress = 1.0F - (this.duration / this.startingDuration);
        this.x += (this.vX + MathUtils.sin(progress * this.swayFreq + this.swayPhase) * 28.0F * Settings.scale) * dt;
        this.y += this.vY * dt;
        this.rotation += 45.0F * dt;

        // Smooth color shift from startColor -> endColor
        this.color.r = Interpolation.fade.apply(this.startColor.r, this.endColor.r, progress);
        this.color.g = Interpolation.fade.apply(this.startColor.g, this.endColor.g, progress);
        this.color.b = Interpolation.fade.apply(this.startColor.b, this.endColor.b, progress);
        // Fade in quickly, fade out smoothly
        if (progress < 0.2F) {
            this.color.a = Interpolation.fade.apply(0.0F, 0.95F, progress / 0.2F);
        } else {
            this.color.a = Interpolation.fade.apply(0.95F, 0.0F, (progress - 0.2F) / 0.8F);
        }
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
