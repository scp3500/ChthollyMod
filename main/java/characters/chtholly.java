package characters;


import util.Cht_Helper;
import  basemod.abstracts.CustomPlayer;
import cards.chtho.Combo_Attack;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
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
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import patches_cht.ThmodClassEnum;
import patches_cht.AbstractCardEnum;
import java.util.ArrayList;
import java.util.List;

public class chtholly extends CustomPlayer {
    //初始能量
    private static final int ENERGY_PER_TURN = 3;
    //以下图片依次作用为[篝火休息处的角色背影2，篝火休息处的角色背影1，角色死亡后倒下的图片，角色平常站立时的图片]
    private static final String SELES_SHOULDER_2 = "img/char_Chtholly/shoulder2.png";
    private static final String SELES_SHOULDER_1 = "img/char_Chtholly/shoulder1.png";
    private static final String SELES_CORPSE = "img/char_Chtholly/fallen.png";
    public static final String SELES_STAND = "img/char_Chtholly/Sele_1.png";
    public static final String SELES_STAND_Mid = "img/char_Chtholly/Sele_2.png";
    public static final String SELES_STAND_End = "img/char_Chtholly/Sele_3.png";
    //各种素材，不是很懂
    private static final String[] ORB_TEXTURES = new String[] {"img/UI_Chtholly/EPanel/layer5.png", "img/UI_Chtholly/EPanel/layer4.png", "img/UI_Chtholly/EPanel/layer3.png", "img/UI_Chtholly/EPanel/layer2.png", "img/UI_Chtholly/EPanel/layer1.png", "img/UI_Chtholly/EPanel/layer0.png", "img/UI_Chtholly/EPanel/layer5d.png", "img/UI_Chtholly/EPanel/layer4d.png", "img/UI_Chtholly/EPanel/layer3d.png", "img/UI_Chtholly/EPanel/layer2d.png", "img/UI_Chtholly/EPanel/layer1d.png"};
    private static final String ORB_VFX = "img/UI_Chtholly/energyBlueVFX.png";
    private static final float[] LAYER_SPEED = new float[] { -40.0F, -32.0F, 20.0F, -20.0F, 0.0F, -10.0F, -8.0F, 5.0F, -5.0F, 0.0F };
    //初始生命，最大生命，初始金币,初始的充能球栏位（机器人）,最后一个应该是进阶14时的最大生命值下降
    private static final int STARTING_HP = 75;
    private static final int MAX_HP = 75;
    private static final int STARTING_GOLD = 99;
    private static final int HAND_SIZE = 0;
    private static final int ASCENSION_MAX_HP_LOSS = 5;
    //返回一个颜色
    public static final Color SILVER = CardHelper.getColor(200, 200, 200);

    public chtholly(String name) {
        //构造方法，初始化参数
        super(name, ThmodClassEnum.Seles_CLASS, ORB_TEXTURES, ORB_VFX, LAYER_SPEED, (String)null, (String)null);
        this.dialogX = this.drawX + 0.0F * Settings.scale;
        this.dialogY = this.drawY + 220.0F * Settings.scale;
        initializeClass(SELES_STAND, SELES_SHOULDER_2, SELES_SHOULDER_1, SELES_CORPSE,
                         getLoadout(),
                         0.0F, 5.0F, 240.0F, 300.0F,
                         new EnergyManager(ENERGY_PER_TURN));
        /*this.loadAnimation("img/char_Seles/1.atlas", "img/char_Seles/sele_1.json", 1.0F);
        AnimationState.TrackEntry e = this.state.setAnimation(0, "idle", true);
        e.setTime(e.getEndTime() * MathUtils.random());
        e.setTimeScale(1.0F);*/
    }

    @Override
    public void applyPreCombatLogic() {
        super.applyPreCombatLogic();
        this.img = Cht_Helper.getTexture(chtholly.SELES_STAND);
    }

    @Override
    public ArrayList<String> getStartingDeck() {
        //添加初始卡组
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
        //retVal.add("Chtholly:Magic_Out");
        return retVal;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        //添加初始遗物
        ArrayList<String> retVal = new ArrayList<>();
        retVal.add("Chtholly:C_Se");
        UnlockTracker.markRelicAsSeen("Chtholly:C_Se");
        return retVal;
    }

    @Override
    public CharSelectInfo getLoadout() {
        //选英雄界面的文字描述
        String title="";
        String flavor="";
        if (Settings.language == Settings.GameLanguage.ZHS) {
            title = "珂朵莉";
            flavor = "世界第一幸福的女孩";
        } else if (Settings.language == Settings.GameLanguage.ZHT) {
            //当设定为中国台湾省，title和flavor为繁体描述
            title = "珂朵莉";
            flavor = "世界第一幸福的女孩";
        } else {
            //其他用英文替代
            title = "Chtholly";
            flavor = "The happiest girl in the world.";
        }

        return new CharSelectInfo(title, flavor, STARTING_HP, MAX_HP,HAND_SIZE , STARTING_GOLD, ASCENSION_MAX_HP_LOSS, this, getStartingRelics(), getStartingDeck(), false);
    }


    @Override
    public String getTitle(PlayerClass playerClass) {
        //应该是进游戏后左上角的角色名
        String title="";
        if (Settings.language == Settings.GameLanguage.ZHS) {
            title = "珂朵莉";
        } else if (Settings.language == Settings.GameLanguage.ZHT) {
            title = "珂朵莉";
        } else {
            title = "Chtholly";
        }

        return title;
    }

    @Override

    public AbstractCard.CardColor getCardColor() {
        //选择卡牌颜色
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
    public void updateOrb(int orbCount) {
        this.energyOrb.updateOrb(orbCount);
    }
    @Override
    public String getCustomModeCharacterButtonSoundKey() {
        return "SELECT_CTH";
    }

    @Override
    public String getLocalizedCharacterName() {
        String char_name;
        if (Settings.language == Settings.GameLanguage.ZHS) {
            char_name = "珂朵莉";
        } else if (Settings.language == Settings.GameLanguage.ZHT) {
            char_name = "珂朵莉";
        } else {
            char_name = "Chtholly";
        }
        return char_name;
    }

    @Override
    public AbstractPlayer newInstance() {
        return (AbstractPlayer)new chtholly(this.name);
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
        return new AbstractGameAction.AttackEffect[]{AbstractGameAction.AttackEffect.SLASH_HEAVY, AbstractGameAction.AttackEffect.FIRE, AbstractGameAction.AttackEffect.SLASH_DIAGONAL, AbstractGameAction.AttackEffect.SLASH_HEAVY, AbstractGameAction.AttackEffect.FIRE, AbstractGameAction.AttackEffect.SLASH_DIAGONAL};
    }

    @Override
    public String getVampireText() {
        return Vampires.DESCRIPTIONS[1];
    }
    public void applyEndOfTurnTriggers() {
        super.applyEndOfTurnTriggers();
    }

    //碎心动画
    public List<CutscenePanel> getCutscenePanels() {
        List<CutscenePanel> panels = new ArrayList<>();

        if(AbstractDungeon.player.hasRelic("Chtholly:GreyHat")) {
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
