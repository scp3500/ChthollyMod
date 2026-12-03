package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.BorderLongFlashEffect;

/**
 * Pure sky-blue cleansing ripple ring for Relive_N (涅槃重生) when purifying Lose_Memory.
 */
public class MemoryPurifyEffect extends AbstractGameEffect {
    private final float x;
    private final float y;
    private final TextureAtlas.AtlasRegion ringImg = ImageMaster.WHITE_RING;
    private boolean triggered = false;

    public MemoryPurifyEffect(float x, float y) {
        this.x = x;
        this.y = y;
        this.duration = this.startingDuration = 0.72F;
        this.color = new Color(0.35F, 0.85F, 1.0F, 0.95F);
    }

    @Override
    public void update() {
        if (!this.triggered) {
            this.triggered = true;
            if (AbstractDungeon.effectsQueue != null) {
                AbstractDungeon.effectsQueue.add(new BorderLongFlashEffect(new Color(0.35F, 0.85F, 1.0F, 0.75F), true));
                for (int i = 0; i < 16; i++) {
                    AbstractDungeon.effectsQueue.add(new MemoryTransformParticle(this.x, this.y, false));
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
        float p = 1.0F - (this.duration / this.startingDuration);
        float sc = (0.4F + 2.4F * Interpolation.pow2Out.apply(p)) * Settings.scale;
        this.color.a = Interpolation.pow2Out.apply(0.95F, 0.0F, p);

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
                sc,
                0.0F
        );
        sb.setBlendFunction(770, 771);
    }

    @Override
    public void dispose() {
    }
}
