package vfx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/**
 * Seniorious greatsword slash VFX: pale-pink + glowing cyan fissure arc with crystalline sparks.
 * Set heavyCross=true for Chop_Of_Death / Selfless_N crimson-cyan double cross-slash.
 */
public class SenioriousSlashEffect extends AbstractGameEffect {
    private final float x;
    private final float y;
    private final float angle;
    private final boolean heavyCross;
    private final TextureAtlas.AtlasRegion slashImg;
    private final Color coreColor;
    private final Color glowColor;
    private boolean spawnedSparks = false;

    public SenioriousSlashEffect(float x, float y, boolean heavyCross) {
        this.x = x;
        this.y = y;
        this.heavyCross = heavyCross;
        this.slashImg = heavyCross ? ImageMaster.ATK_SLASH_HEAVY : ImageMaster.ATK_SLASH_D;
        this.angle = heavyCross ? -35.0F : MathUtils.random(-48.0F, -18.0F);
        this.duration = this.startingDuration = heavyCross ? 0.42F : 0.30F;
        this.scale = (heavyCross ? 1.55F : 1.15F) * Settings.scale;
        this.coreColor = new Color(1.0F, 0.86F, 0.94F, 1.0F);
        this.glowColor = heavyCross
                ? new Color(1.0F, 0.25F, 0.35F, 0.95F)
                : new Color(0.28F, 0.88F, 1.0F, 0.95F);
    }

    @Override
    public void update() {
        if (!this.spawnedSparks) {
            this.spawnedSparks = true;
            if (this.heavyCross) {
                CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.MED, ScreenShake.ShakeDur.SHORT, false);
            }
            if (AbstractDungeon.effectsQueue != null) {
                int count = this.heavyCross ? 18 : 10;
                for (int i = 0; i < count; i++) {
                    AbstractDungeon.effectsQueue.add(new SlashSpark(this.x, this.y, this.heavyCross));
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
        float alpha = progress < 0.25F
                ? Interpolation.fade.apply(0.0F, 1.0F, progress / 0.25F)
                : Interpolation.pow2Out.apply(1.0F, 0.0F, (progress - 0.25F) / 0.75F);
        float curScale = this.scale * (0.75F + 0.45F * Interpolation.pow2Out.apply(progress));

        sb.setBlendFunction(770, 1);
        drawSlash(sb, this.angle, curScale, alpha, this.glowColor, this.coreColor);
        if (this.heavyCross) {
            Color cyan = new Color(0.30F, 0.90F, 1.0F, alpha);
            drawSlash(sb, this.angle + 85.0F, curScale * 0.95F, alpha, cyan, this.coreColor);
        }
        sb.setBlendFunction(770, 771);
    }

    private void drawSlash(SpriteBatch sb, float rot, float sc, float alpha, Color outer, Color inner) {
        outer.a = alpha * 0.9F;
        sb.setColor(outer);
        sb.draw(
                this.slashImg,
                this.x - this.slashImg.packedWidth / 2.0F,
                this.y - this.slashImg.packedHeight / 2.0F,
                this.slashImg.packedWidth / 2.0F,
                this.slashImg.packedHeight / 2.0F,
                this.slashImg.packedWidth,
                this.slashImg.packedHeight,
                sc * 1.18F,
                sc * 1.18F,
                rot
        );
        inner.a = alpha;
        sb.setColor(inner);
        sb.draw(
                this.slashImg,
                this.x - this.slashImg.packedWidth / 2.0F,
                this.y - this.slashImg.packedHeight / 2.0F,
                this.slashImg.packedWidth / 2.0F,
                this.slashImg.packedHeight / 2.0F,
                this.slashImg.packedWidth,
                this.slashImg.packedHeight,
                sc * 0.85F,
                sc * 0.85F,
                rot
        );
    }

    @Override
    public void dispose() {
    }

    private static class SlashSpark extends AbstractGameEffect {
        private final TextureAtlas.AtlasRegion img = ImageMaster.GLOW_SPARK_2;
        private float x, y, vx, vy;

        SlashSpark(float ox, float oy, boolean crimsonAccent) {
            this.x = ox + MathUtils.random(-25.0F, 25.0F) * Settings.scale;
            this.y = oy + MathUtils.random(-25.0F, 25.0F) * Settings.scale;
            float a = MathUtils.random(0.0F, MathUtils.PI2);
            float spd = MathUtils.random(120.0F, crimsonAccent ? 360.0F : 260.0F) * Settings.scale;
            this.vx = MathUtils.cos(a) * spd;
            this.vy = MathUtils.sin(a) * spd;
            this.duration = this.startingDuration = MathUtils.random(0.28F, 0.55F);
            this.scale = MathUtils.random(0.45F, 1.0F) * Settings.scale;
            this.rotation = MathUtils.random(0.0F, 360.0F);
            if (crimsonAccent && MathUtils.randomBoolean(0.45F)) {
                this.color = new Color(1.0F, 0.30F, 0.38F, 1.0F);
            } else if (MathUtils.randomBoolean(0.5F)) {
                this.color = new Color(0.32F, 0.90F, 1.0F, 1.0F);
            } else {
                this.color = new Color(1.0F, 0.82F, 0.92F, 1.0F);
            }
        }

        @Override
        public void update() {
            float dt = Gdx.graphics.getDeltaTime();
            this.duration -= dt;
            if (this.duration <= 0.0F) {
                this.isDone = true;
                return;
            }
            this.x += this.vx * dt;
            this.y += this.vy * dt;
            this.vx *= 0.94F;
            this.vy *= 0.94F;
            this.color.a = this.duration / this.startingDuration;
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
