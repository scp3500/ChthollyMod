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
 * Signature starlight pillar + crimson/sky-blue border aura for The_Happiest (星神形态).
 */
public class HappiestStarlightEffect extends AbstractGameEffect {
    private final float x;
    private final float y;
    private final TextureAtlas.AtlasRegion pillarImg = ImageMaster.VERTICAL_AURA;
    private boolean triggered = false;

    public HappiestStarlightEffect(float x, float y) {
        this.x = x;
        this.y = y;
        this.duration = this.startingDuration = 1.15F;
        this.renderBehind = true;
        this.color = new Color(0.55F, 0.85F, 1.0F, 0.0F);
    }

    @Override
    public void update() {
        if (!this.triggered) {
            this.triggered = true;
            if (AbstractDungeon.effectsQueue != null) {
                AbstractDungeon.effectsQueue.add(new BorderLongFlashEffect(new Color(1.0F, 0.35F, 0.45F, 0.85F), true));
                AbstractDungeon.effectsQueue.add(new BorderLongFlashEffect(new Color(0.35F, 0.82F, 1.0F, 0.75F), true));
                for (int i = 0; i < 20; i++) {
                    AbstractDungeon.effectsQueue.add(new MemoryTransformParticle(this.x, this.y + 160.0F * Settings.scale, i % 2 == 0));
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
        float alpha = p < 0.25F
                ? Interpolation.pow2Out.apply(0.0F, 0.85F, p / 0.25F)
                : Interpolation.pow2In.apply(0.85F, 0.0F, (p - 0.25F) / 0.75F);
        float scaleX = (1.3F + 0.6F * p) * Settings.scale;
        float scaleY = (2.8F + 0.8F * p) * Settings.scale;

        sb.setBlendFunction(770, 1);
        this.color.a = alpha;
        sb.setColor(this.color);
        sb.draw(
                this.pillarImg,
                this.x - this.pillarImg.packedWidth / 2.0F,
                this.y - 20.0F * Settings.scale,
                this.pillarImg.packedWidth / 2.0F,
                0.0F,
                this.pillarImg.packedWidth,
                this.pillarImg.packedHeight,
                scaleX,
                scaleY,
                0.0F
        );
        sb.setBlendFunction(770, 771);
    }

    @Override
    public void dispose() {
    }
}
