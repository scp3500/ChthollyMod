package characters;

import basemod.abstracts.CustomPlayer;
import cards.chtho.Combo_Attack;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.cutscenes.CutscenePanel;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.beyond.SpireHeart;
import com.megacrit.cardcrawl.events.city.Vampires;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import patches_cht.AbstractCardEnum;
import patches_cht.ThmodClassEnum;
import util.Cht_Helper;

import java.util.ArrayList;
import java.util.List;

public class chtholly extends CustomPlayer {
    // 初始能量
    private static final int ENERGY_PER_TURN = 3;
    // 篝火背影、死亡立绘、三阶段站立立绘
    private static final String SELES_SHOULDER_2 = "img/char_Chtholly/shoulder2.png";
    private static final String SELES_SHOULDER_1 = "img/char_Chtholly/shoulder1.png";
    private static final String SELES_CORPSE = "img/char_Chtholly/fallen.png";
    public static final String SELES_STAND = "img/char_Chtholly/Sele_1.png";
    public static final String SELES_STAND_Mid = "img/char_Chtholly/Sele_2.png";
    public static final String SELES_STAND_End = "img/char_Chtholly/Sele_3.png";

    private static final String[] ORB_TEXTURES = new String[] {
            "img/UI_Chtholly/EPanel/layer5.png", "img/UI_Chtholly/EPanel/layer4.png",
            "img/UI_Chtholly/EPanel/layer3.png", "img/UI_Chtholly/EPanel/layer2.png",
            "img/UI_Chtholly/EPanel/layer1.png", "img/UI_Chtholly/EPanel/layer0.png",
            "img/UI_Chtholly/EPanel/layer5d.png", "img/UI_Chtholly/EPanel/layer4d.png",
            "img/UI_Chtholly/EPanel/layer3d.png", "img/UI_Chtholly/EPanel/layer2d.png",
            "img/UI_Chtholly/EPanel/layer1d.png"
    };
    private static final String ORB_VFX = "img/UI_Chtholly/energyBlueVFX.png";
    private static final float[] LAYER_SPEED = new float[] {
            -40.0F, -32.0F, 20.0F, -20.0F, 0.0F, -10.0F, -8.0F, 5.0F, -5.0F, 0.0F
    };

    private static final int STARTING_HP = 75;
    private static final int MAX_HP = 75;
    private static final int STARTING_GOLD = 99;
    private static final int HAND_SIZE = 0;
    private static final int ASCENSION_MAX_HP_LOSS = 5;

    public static final Color SILVER = CardHelper.getColor(200, 200, 200);

    // 程序化整图微动态参数（零拆件无接缝）
    private static final float ATTACK_ANIM_DUR = 0.34F;
    private static final float CAST_ANIM_DUR = 0.28F;
    private static final float HIT_ANIM_DUR = 0.28F;
    private static final float CROSSFADE_DUR = 0.45F;

    private float idleTimer = 0.0F;
    private float attackTimer = 0.0F;
    private float castTimer = 0.0F;
    private float hitTimer = 0.0F;

    // 失忆切立绘时的交叉淡入淡出状态
    private Texture lastRenderedImg = null;
    private Texture fadeFromImg = null;
    private float crossfadeTimer = 0.0F;
    private final Color renderColor = new Color(1.0F, 1.0F, 1.0F, 1.0F);

    public chtholly(String name) {
        super(name, ThmodClassEnum.Seles_CLASS, ORB_TEXTURES, ORB_VFX, LAYER_SPEED, null, null);
        this.dialogX = this.drawX + 0.0F * Settings.scale;
        this.dialogY = this.drawY + 220.0F * Settings.scale;
        initializeClass(
                SELES_STAND,
                SELES_SHOULDER_2,
                SELES_SHOULDER_1,
                SELES_CORPSE,
                getLoadout(),
                0.0F, 5.0F, 240.0F, 300.0F,
                new EnergyManager(ENERGY_PER_TURN)
        );
        this.lastRenderedImg = this.img;
    }

    @Override
    public void applyPreCombatLogic() {
        super.applyPreCombatLogic();
        this.img = Cht_Helper.getTexture(chtholly.SELES_STAND);
        this.lastRenderedImg = this.img;
        this.fadeFromImg = null;
        this.crossfadeTimer = 0.0F;
        this.attackTimer = 0.0F;
        this.castTimer = 0.0F;
        this.hitTimer = 0.0F;
    }

    @Override
    public void useFastAttackAnimation() {
        super.useFastAttackAnimation();
        this.attackTimer = ATTACK_ANIM_DUR;
    }

    @Override
    public void useSlowAttackAnimation() {
        super.useSlowAttackAnimation();
        this.attackTimer = ATTACK_ANIM_DUR;
    }

    @Override
    public void useCard(AbstractCard c, AbstractMonster monster, int energyOnUse) {
        super.useCard(c, monster, energyOnUse);
        if (c != null) {
            if (c.type == AbstractCard.CardType.ATTACK) {
                this.attackTimer = ATTACK_ANIM_DUR;
            } else if (c.type == AbstractCard.CardType.SKILL || c.type == AbstractCard.CardType.POWER) {
                this.castTimer = CAST_ANIM_DUR;
            }
        }
    }

    @Override
    public void damage(DamageInfo info) {
        super.damage(info);
        if (this.lastDamageTaken > 0) {
            this.hitTimer = HIT_ANIM_DUR;
        }
    }

    @Override
    public void renderPlayerImage(SpriteBatch sb) {
        if (this.img == null) {
            super.renderPlayerImage(sb);
            return;
        }

        float dt = Gdx.graphics.getDeltaTime();
        this.idleTimer += dt;

        // 检测立绘变化（如失忆阶段切换），触发平滑交叉淡入淡出
        if (this.lastRenderedImg != null && this.lastRenderedImg != this.img) {
            this.fadeFromImg = this.lastRenderedImg;
            this.crossfadeTimer = CROSSFADE_DUR;
            this.castTimer = Math.max(this.castTimer, CAST_ANIM_DUR * 0.7F);
        }
        this.lastRenderedImg = this.img;

        if (this.attackTimer > 0.0F) {
            this.attackTimer = Math.max(0.0F, this.attackTimer - dt);
        }
        if (this.castTimer > 0.0F) {
            this.castTimer = Math.max(0.0F, this.castTimer - dt);
        }
        if (this.hitTimer > 0.0F) {
            this.hitTimer = Math.max(0.0F, this.hitTimer - dt);
        }
        if (this.crossfadeTimer > 0.0F) {
            this.crossfadeTimer = Math.max(0.0F, this.crossfadeTimer - dt);
            if (this.crossfadeTimer == 0.0F) {
                this.fadeFromImg = null;
            }
        }

        // 1. 待机呼吸（脚底锚定，柔和体积守恒缩放 + 极轻微摆动）
        float breath = MathUtils.sin(this.idleTimer * 2.25F);
        float sway = MathUtils.sin(this.idleTimer * 1.45F);
        float scaleX = 1.0F - 0.006F * breath;
        float scaleY = 1.0F + 0.018F * breath;
        float offsetX = 0.0F;
        float offsetY = 0.0F;
        float rotation = 0.65F * sway;

        // 2. 攻击前冲回弹
        if (this.attackTimer > 0.0F) {
            float progress = 1.0F - (this.attackTimer / ATTACK_ANIM_DUR);
            float punch;
            if (progress < 0.28F) {
                punch = Interpolation.pow2Out.apply(progress / 0.28F);
            } else {
                punch = Interpolation.pow2In.apply(1.0F - (progress - 0.28F) / 0.72F);
            }
            float dir = this.flipHorizontal ? -1.0F : 1.0F;
            offsetX += dir * 38.0F * Settings.scale * punch;
            rotation -= dir * 6.0F * punch;
            scaleX += 0.035F * punch;
            scaleY -= 0.02F * punch;
        }

        // 3. 技能/能力施法轻抬
        if (this.castTimer > 0.0F) {
            float progress = 1.0F - (this.castTimer / CAST_ANIM_DUR);
            float lift = MathUtils.sin(progress * MathUtils.PI);
            offsetY += 12.0F * Settings.scale * lift;
            scaleX += 0.025F * lift;
            scaleY += 0.025F * lift;
        }

        // 4. 受击后仰震退 + 轻微泛红
        float hitFlash = 0.0F;
        if (this.hitTimer > 0.0F) {
            float progress = 1.0F - (this.hitTimer / HIT_ANIM_DUR);
            float recoil = MathUtils.sin(progress * MathUtils.PI);
            float dir = this.flipHorizontal ? -1.0F : 1.0F;
            offsetX -= dir * 22.0F * Settings.scale * recoil;
            rotation += dir * 5.5F * recoil;
            hitFlash = recoil;
        }

        // 计算最终叠加颜色（保留原版 tint 颜色与透明度）
        Color baseTint = this.tint != null ? this.tint.color : Color.WHITE;
        this.renderColor.set(baseTint);
        if (hitFlash > 0.0F) {
            this.renderColor.g = MathUtils.lerp(this.renderColor.g, 0.55F, hitFlash * 0.75F);
            this.renderColor.b = MathUtils.lerp(this.renderColor.b, 0.55F, hitFlash * 0.75F);
        }

        if (this.fadeFromImg != null && this.crossfadeTimer > 0.0F) {
            float fadeOutAlpha = this.crossfadeTimer / CROSSFADE_DUR;
            float fadeInAlpha = 1.0F - fadeOutAlpha;

            Color prevColor = new Color(this.renderColor);
            prevColor.a *= fadeOutAlpha;
            drawSpriteAnchored(sb, this.fadeFromImg, prevColor, offsetX, offsetY, scaleX, scaleY, rotation);

            Color nextColor = new Color(this.renderColor);
            nextColor.a *= fadeInAlpha;
            drawSpriteAnchored(sb, this.img, nextColor, offsetX, offsetY, scaleX, scaleY, rotation);
        } else {
            drawSpriteAnchored(sb, this.img, this.renderColor, offsetX, offsetY, scaleX, scaleY, rotation);
        }
        sb.setColor(Color.WHITE);
    }

    private void drawSpriteAnchored(
            SpriteBatch sb,
            Texture tex,
            Color color,
            float offsetX,
            float offsetY,
            float scaleX,
            float scaleY,
            float rotation
    ) {
        float w = tex.getWidth() * Settings.scale;
        float h = tex.getHeight() * Settings.scale;
        float x = this.drawX - w / 2.0F + this.animX + offsetX;
        float y = this.drawY + this.animY + offsetY;
        sb.setColor(color);
        sb.draw(
                tex,
                x, y,
                w / 2.0F, 0.0F,
                w, h,
                scaleX, scaleY,
                rotation,
                0, 0,
                tex.getWidth(), tex.getHeight(),
                this.flipHorizontal, this.flipVertical
        );
    }

    @Override
    public ArrayList<String> getStartingDeck() {
        ArrayList<String> retVal = new ArrayList<>();
        retVal.add("Chtholly:Strike_Chtholly");
        retVal.add("Chtholly:Strike_Chtholly");
        retVal.add("Chtholly:Strike_Chtholly");
        retVal.add("Chtholly:Strike_Chtholly");
        retVal.add("Chtholly:Defend_Chtholly");
        retVal.add("Chtholly:Defend_Chtholly");
        retVal.add("Chtholly:Defend_Chtholly");
        retVal.add("Chtholly:Defend_Chtholly");
        retVal.add("Chtholly:Combo_Attack");
        retVal.add("Chtholly:Brilliance_N");
        return retVal;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList<String> retVal = new ArrayList<>();
        retVal.add("Chtholly:C_Se");
        UnlockTracker.markRelicAsSeen("Chtholly:C_Se");
        return retVal;
    }

    @Override
    public CharSelectInfo getLoadout() {
        String title;
        String flavor;
        if (Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT) {
            title = "珂朵莉";
            flavor = "世界第一幸福的女孩";
        } else {
            title = "Chtholly";
            flavor = "The happiest girl in the world.";
        }

        return new CharSelectInfo(
                title, flavor, STARTING_HP, MAX_HP, HAND_SIZE,
                STARTING_GOLD, ASCENSION_MAX_HP_LOSS, this,
                getStartingRelics(), getStartingDeck(), false
        );
    }

    @Override
    public String getTitle(PlayerClass playerClass) {
        if (Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT) {
            return "珂朵莉";
        }
        return "Chtholly";
    }

    @Override
    public AbstractCard.CardColor getCardColor() {
        return AbstractCardEnum.Chtho_COLOR;
    }

    @Override
    public Color getCardRenderColor() {
        return Color.ROYAL;
    }

    @Override
    public AbstractCard getStartCardForEvent() {
        return new Combo_Attack();
    }

    @Override
    public Color getCardTrailColor() {
        return Color.ROYAL;
    }

    @Override
    public int getAscensionMaxHPLoss() {
        return ASCENSION_MAX_HP_LOSS;
    }

    @Override
    public BitmapFont getEnergyNumFont() {
        return FontHelper.energyNumFontBlue;
    }

    @Override
    public void doCharSelectScreenSelectEffect() {
        CardCrawlGame.sound.playA("SELECT_CTH", 0.0F);
        CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.MED, ScreenShake.ShakeDur.SHORT, true);
    }

    @Override
    public void updateOrb(int orbCount) {
        this.energyOrb.updateOrb(orbCount);
    }

    @Override
    public String getCustomModeCharacterButtonSoundKey() {
        return "SELECT_CTH";
    }

    @Override
    public String getLocalizedCharacterName() {
        if (Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT) {
            return "珂朵莉";
        }
        return "Chtholly";
    }

    @Override
    public AbstractPlayer newInstance() {
        return new chtholly(this.name);
    }

    @Override
    public String getSpireHeartText() {
        return SpireHeart.DESCRIPTIONS[10];
    }

    @Override
    public Color getSlashAttackColor() {
        return Color.BLUE;
    }

    @Override
    public AbstractGameAction.AttackEffect[] getSpireHeartSlashEffect() {
        return new AbstractGameAction.AttackEffect[] {
                AbstractGameAction.AttackEffect.SLASH_HEAVY,
                AbstractGameAction.AttackEffect.FIRE,
                AbstractGameAction.AttackEffect.SLASH_DIAGONAL,
                AbstractGameAction.AttackEffect.SLASH_HEAVY,
                AbstractGameAction.AttackEffect.FIRE,
                AbstractGameAction.AttackEffect.SLASH_DIAGONAL
        };
    }

    @Override
    public String getVampireText() {
        return Vampires.DESCRIPTIONS[1];
    }

    @Override
    public void applyEndOfTurnTriggers() {
        super.applyEndOfTurnTriggers();
    }

    @Override
    public List<CutscenePanel> getCutscenePanels() {
        List<CutscenePanel> panels = new ArrayList<>();

        if (AbstractDungeon.player.hasRelic("Chtholly:GreyHat")) {
            panels.add(new CutscenePanel("images/scenes/ironclad1.png"));
            panels.add(new CutscenePanel("images/scenes/ironclad2.png"));
            panels.add(new CutscenePanel("images/scenes/ironclad3.png"));
        } else {
            panels.add(new CutscenePanel("img/ending_cht/ending_1.png"));
            panels.add(new CutscenePanel("img/ending_cht/ending_2.png"));
            panels.add(new CutscenePanel("img/ending_cht/ending_3.png"));
        }

        return panels;
    }
}
