package characters;

import basemod.abstracts.CustomPlayer;
import cards.chtho.Combo_Attack;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.esotericsoftware.spine.AnimationState;
import com.esotericsoftware.spine.Slot;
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
import vfx.CardVfxHelper;
import vfx.MemoryTransformParticle;

import java.util.ArrayList;
import java.util.List;

public class chtholly extends CustomPlayer {
    private static final int ENERGY_PER_TURN = 3;

    private static final String SELES_SHOULDER_2 = "img/char_Chtholly/shoulder2.png";
    private static final String SELES_SHOULDER_1 = "img/char_Chtholly/shoulder1.png";
    private static final String SELES_CORPSE = "img/char_Chtholly/fallen.png";
    public static final String SELES_STAND = "img/char_Chtholly/Sele_1.png";
    public static final String SELES_STAND_Mid = "img/char_Chtholly/Sele_2.png";
    public static final String SELES_STAND_End = "img/char_Chtholly/Sele_3.png";

    private static final String SPINE_ATLAS = "img/char_Chtholly/chtholly.atlas";
    private static final String SPINE_JSON = "img/char_Chtholly/chtholly.json";

    public static final String SKIN_BLUE = "blue";
    public static final String SKIN_MID = "mid";
    public static final String SKIN_RED = "red";

    private static final float HAIR_TRANSITION_DUR = 1.15F;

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

    // 动态发色渐变状态
    private String baseHairStage = SKIN_BLUE;
    private String targetHairStage = SKIN_BLUE;
    private float hairTransitionTimer = 0.0F;
    private float particleSpawnTimer = 0.0F;

    public chtholly(String name) {
        super(name, ThmodClassEnum.Seles_CLASS, ORB_TEXTURES, ORB_VFX, LAYER_SPEED, null, null);
        this.dialogX = this.drawX + 0.0F * Settings.scale;
        this.dialogY = this.drawY + 220.0F * Settings.scale;
        initializeClass(
                null,
                SELES_SHOULDER_2,
                SELES_SHOULDER_1,
                SELES_CORPSE,
                getLoadout(),
                0.0F, 5.0F, 240.0F, 300.0F,
                new EnergyManager(ENERGY_PER_TURN)
        );
        this.loadAnimation(SPINE_ATLAS, SPINE_JSON, 1.0F);
        this.stateData.setDefaultMix(0.18F);
        applyHairStageImmediate(SKIN_BLUE);
        AnimationState.TrackEntry e = this.state.setAnimation(0, "idle", true);
        e.setTime(e.getEndTime() * MathUtils.random());
        e.setTimeScale(1.0F);
    }

    private void setHairSlotAttachments(String suffix, String stage) {
        if (this.skeleton == null) {
            return;
        }
        this.skeleton.setAttachment("hair_L_" + suffix, "hair_L_" + stage);
        this.skeleton.setAttachment("hair_R_" + suffix, "hair_R_" + stage);
        this.skeleton.setAttachment("head_" + suffix, "head_" + stage);
    }

    private void setHairSlotAlpha(String suffix, float alpha) {
        if (this.skeleton == null) {
            return;
        }
        float clamped = MathUtils.clamp(alpha, 0.0F, 1.0F);
        Slot sL = this.skeleton.findSlot("hair_L_" + suffix);
        Slot sR = this.skeleton.findSlot("hair_R_" + suffix);
        Slot sH = this.skeleton.findSlot("head_" + suffix);
        if (sL != null) sL.getColor().a = clamped;
        if (sR != null) sR.getColor().a = clamped;
        if (sH != null) sH.getColor().a = clamped;
    }

    private void applyHairStageImmediate(String stage) {
        this.baseHairStage = stage;
        this.targetHairStage = stage;
        this.hairTransitionTimer = 0.0F;
        setHairSlotAttachments("base", stage);
        setHairSlotAttachments("overlay", stage);
        setHairSlotAlpha("base", 1.0F);
        setHairSlotAlpha("overlay", 0.0F);
    }

    /**
     * Dynamically transition Chtholly's hair/eye color ("blue" / "mid" / "red")
     * with a 1.15s smooth cross-fade, glowing spirit ember particles, and hair flare.
     */
    public void setHairStage(String stage) {
        if (stage == null || stage.equals(this.targetHairStage)) {
            return;
        }
        String previous = this.targetHairStage;
        this.baseHairStage = previous;
        this.targetHairStage = stage;
        this.hairTransitionTimer = HAIR_TRANSITION_DUR;
        this.particleSpawnTimer = 0.0F;

        setHairSlotAttachments("base", this.baseHairStage);
        setHairSlotAttachments("overlay", this.targetHairStage);
        setHairSlotAlpha("base", 1.0F);
        setHairSlotAlpha("overlay", 0.0F);

        playOneShotAnimation("transform");

        // Initial burst of glowing memory particles around Chtholly's hair
        if (AbstractDungeon.effectsQueue != null) {
            boolean toRed = !SKIN_BLUE.equals(stage);
            float headX = this.drawX;
            float headY = this.drawY + 205.0F * Settings.scale;
            for (int i = 0; i < 12; i++) {
                AbstractDungeon.effectsQueue.add(new MemoryTransformParticle(headX, headY, toRed));
            }
        }
    }

    private void playOneShotAnimation(String animName) {
        if (this.state != null) {
            this.state.setAnimation(0, animName, false);
            this.state.addAnimation(0, "idle", true, 0.0F);
        }
    }

    @Override
    public void renderPlayerImage(SpriteBatch sb) {
        if (this.hairTransitionTimer > 0.0F) {
            float dt = Gdx.graphics.getDeltaTime();
            this.hairTransitionTimer = Math.max(0.0F, this.hairTransitionTimer - dt);
            float rawProgress = 1.0F - (this.hairTransitionTimer / HAIR_TRANSITION_DUR);
            float blend = Interpolation.pow2.apply(rawProgress);

            setHairSlotAlpha("base", 1.0F - blend);
            setHairSlotAlpha("overlay", blend);

            // Spawn trailing spirit embers throughout the color transition
            this.particleSpawnTimer -= dt;
            if (this.particleSpawnTimer <= 0.0F && AbstractDungeon.effectsQueue != null) {
                this.particleSpawnTimer = 0.06F;
                boolean toRed = !SKIN_BLUE.equals(this.targetHairStage);
                float headX = this.drawX;
                float headY = this.drawY + 205.0F * Settings.scale;
                AbstractDungeon.effectsQueue.add(new MemoryTransformParticle(headX, headY, toRed));
            }

            if (this.hairTransitionTimer == 0.0F) {
                applyHairStageImmediate(this.targetHairStage);
            }
        }
        super.renderPlayerImage(sb);
    }

    @Override
    public void applyPreCombatLogic() {
        super.applyPreCombatLogic();
        applyHairStageImmediate(SKIN_BLUE);
        if (this.state != null) {
            this.state.setAnimation(0, "idle", true);
        }
    }

    @Override
    public void useFastAttackAnimation() {
        super.useFastAttackAnimation();
        playOneShotAnimation("attack");
    }

    @Override
    public void useSlowAttackAnimation() {
        super.useSlowAttackAnimation();
        playOneShotAnimation("attack");
    }

    @Override
    public void useCard(AbstractCard c, AbstractMonster monster, int energyOnUse) {
        super.useCard(c, monster, energyOnUse);
        if (c != null) {
            if (c.type == AbstractCard.CardType.ATTACK) {
                playOneShotAnimation("attack");
            } else if (c.type == AbstractCard.CardType.SKILL || c.type == AbstractCard.CardType.POWER) {
                playOneShotAnimation("skill");
            }
            CardVfxHelper.triggerForCard(c, this, monster);
        }
    }

    @Override
    public void damage(DamageInfo info) {
        super.damage(info);
        if (this.lastDamageTaken > 0) {
            playOneShotAnimation("hit");
        }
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
