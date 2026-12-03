package chthollyMod;

import basemod.AutoAdd;
import basemod.BaseMod;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import basemod.helpers.RelicType;
import basemod.interfaces.*;
import cards.AbstractChthollyCard;
import characters.chtholly;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.*;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToDrawPileEffect;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import patches_cht.AbstractCardEnum;
import patches_cht.ThmodClassEnum;
import potions.MagicPotion;
import potions.PracticePotion;
import potions.TrendsPotion;
import relics.*;
import util.Cht_Helper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Properties;

@SpireInitializer
public class chthollyMod implements
        AddAudioSubscriber,
        PostBattleSubscriber,
        PostDungeonInitializeSubscriber,
        EditCharactersSubscriber,
        PostInitializeSubscriber,
        EditRelicsSubscriber,
        EditCardsSubscriber,
        EditStringsSubscriber,
        EditKeywordsSubscriber,
        PostEnergyRechargeSubscriber {

    public static final String MOD_ID = "Chtholly";
    private static final String MOD_BADGE = "img/UI_Chtholly/badge.png";
    public static final Logger logger = LogManager.getLogger(chthollyMod.class.getName());

    // 攻击、技能、能力牌的背景图片 (512)
    private static final String ATTACK_CC = "img/512/bg_attack_CHT_s.png";
    private static final String SKILL_CC = "img/512/bg_skill_CHT_s.png";
    private static final String POWER_CC = "img/512/bg_power_CHT_s.png";
    private static final String ENERGY_ORB_CC = "img/512/CHTOrb.png";

    // 攻击、技能、能力牌的背景图片 (1024)
    private static final String ATTACK_CC_PORTRAIT = "img/1024/bg_attack_CHT.png";
    private static final String SKILL_CC_PORTRAIT = "img/1024/bg_skill_CHT.png";
    private static final String POWER_CC_PORTRAIT = "img/1024/bg_power_CHT.png";
    private static final String ENERGY_ORB_CC_PORTRAIT = "img/1024/CHTOrb.png";
    public static final String CARD_ENERGY_ORB = "img/UI_Chtholly/energyOrb.png";

    // 选英雄界面的角色图标、选英雄时的背景图片
    private static final String MY_CHARACTER_BUTTON = "img/charSelect/ChthollyButton.png";
    private static final String CHARACTER_PORTRAIT = "img/charSelect/ChthollyPortrait.png";

    public static final Color SILVER = CardHelper.getColor(200, 200, 200);
    public static final Color BLUE = CardHelper.getColor(135, 206, 235);

    public static ArrayList<AbstractCard> recyclecards = new ArrayList<>();
    public static Properties configDefault = new Properties();
    public static boolean changed_tinyHouse = true;
    public static SpireConfig config = null;

    public static String makeID(String id) {
        return MOD_ID + ":" + id;
    }

    public chthollyMod() {
        BaseMod.subscribe(this);
        BaseMod.addColor(
                AbstractCardEnum.Chtho_COLOR,
                BLUE, BLUE, BLUE, BLUE, BLUE, BLUE, BLUE,
                ATTACK_CC, SKILL_CC, POWER_CC, ENERGY_ORB_CC,
                ATTACK_CC_PORTRAIT, SKILL_CC_PORTRAIT, POWER_CC_PORTRAIT, ENERGY_ORB_CC_PORTRAIT,
                CARD_ENERGY_ORB
        );
        configDefault.setProperty("changed_tinyHouse", "True");
        try {
            config = new SpireConfig("chthollyMod", "ChthollyConfig", configDefault);
            config.load();
            changed_tinyHouse = config.getBool("changed_tinyHouse");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void initialize() {
        new chthollyMod();
    }

    @Override
    public void receiveAddAudio() {
        BaseMod.addAudio("SELECT_CTH", "audio/sound/test.ogg");
        BaseMod.addAudio("SCAR", "audio/sound/sc.ogg");
    }

    @Override
    public void receiveEditCharacters() {
        BaseMod.addCharacter(
                new chtholly("Chtholly"),
                MY_CHARACTER_BUTTON,
                CHARACTER_PORTRAIT,
                ThmodClassEnum.Seles_CLASS
        );
    }

    @Override
    public void receiveEditCards() {
        new AutoAdd(MOD_ID)
                .packageFilter(AbstractChthollyCard.class)
                .setDefaultSeen(true)
                .cards();
    }

    @Override
    public void receivePostDungeonInitialize() {
        recyclecards.clear();
        Cht_Helper.isPlay = false;
        if (changed_tinyHouse) {
            AbstractDungeon.bossRelicPool.remove("Tiny House");
        }
    }

    @Override
    public void receivePostBattle(AbstractRoom r) {
        recyclecards.clear();
        Cht_Helper.isPlay = false;
    }

    @Override
    public void receiveEditKeywords() {
        String keywordsPath;
        if (Settings.language == Settings.GameLanguage.ZHS) {
            keywordsPath = "localization/zhs/ThMod_Seles_keywords-zh.json";
        } else if (Settings.language == Settings.GameLanguage.ZHT) {
            keywordsPath = "localization/zht/ThMod_Seles_keywords-zht.json";
        } else {
            keywordsPath = "localization/eng/ThMod_Seles_keywords-eng.json";
        }

        Gson gson = new Gson();
        String keywordStrings = Gdx.files.internal(keywordsPath).readString(String.valueOf(StandardCharsets.UTF_8));
        Keywords keywords = gson.fromJson(keywordStrings, Keywords.class);
        if (keywords != null && keywords.keywords != null) {
            for (Keyword key : keywords.keywords) {
                logger.info("Loading keyword: " + key.NAMES[0]);
                BaseMod.addKeyword(key.NAMES, key.DESCRIPTION);
            }
        }
    }

    @Override
    public void receiveEditStrings() {
        String relic, card, power, potion;
        if (Settings.language == Settings.GameLanguage.ZHS) {
            card = "localization/zhs/ThMod_Seles_cards-zh.json";
            relic = "localization/zhs/ThMod_Seles_relics-zh.json";
            power = "localization/zhs/ThMod_Seles_powers-zh.json";
            potion = "localization/zhs/ThMod_Seles_potions-zh.json";
        } else if (Settings.language == Settings.GameLanguage.ZHT) {
            card = "localization/zht/ThMod_Seles_cards-zht.json";
            relic = "localization/zht/ThMod_Seles_relics-zht.json";
            power = "localization/zht/ThMod_Seles_powers-zht.json";
            potion = "localization/zht/ThMod_Seles_potions-zht.json";
        } else {
            card = "localization/eng/ThMod_Seles_cards-eng.json";
            relic = "localization/eng/ThMod_Seles_relics-eng.json";
            power = "localization/eng/ThMod_Seles_powers-eng.json";
            potion = "localization/eng/ThMod_Seles_potions-eng.json";
        }

        BaseMod.loadCustomStringsFile(RelicStrings.class, relic);
        BaseMod.loadCustomStringsFile(CardStrings.class, card);
        BaseMod.loadCustomStringsFile(PowerStrings.class, power);
        BaseMod.loadCustomStringsFile(PotionStrings.class, potion);
    }

    @Override
    public void receiveEditRelics() {
        BaseMod.addRelicToCustomPool(new C_Se(), AbstractCardEnum.Chtho_COLOR);
        BaseMod.addRelicToCustomPool(new Crystal_Brooch(), AbstractCardEnum.Chtho_COLOR);
        BaseMod.addRelicToCustomPool(new Grimoire(), AbstractCardEnum.Chtho_COLOR);
        BaseMod.addRelicToCustomPool(new C_Plus(), AbstractCardEnum.Chtho_COLOR);
        BaseMod.addRelicToCustomPool(new GreyHat(), AbstractCardEnum.Chtho_COLOR);
        BaseMod.addRelicToCustomPool(new Tailsman_Yellow(), AbstractCardEnum.Chtho_COLOR);
        UnlockTracker.markRelicAsSeen(Crystal_Brooch.ID);
        UnlockTracker.markRelicAsSeen(Grimoire.ID);
        UnlockTracker.markRelicAsSeen(C_Plus.ID);
        UnlockTracker.markRelicAsSeen(GreyHat.ID);
        UnlockTracker.markRelicAsSeen(Tailsman_Yellow.ID);
        if (changed_tinyHouse) {
            BaseMod.addRelic(new TinyHouse_New(), RelicType.SHARED);
            UnlockTracker.markRelicAsSeen(TinyHouse_New.ID);
        }
    }

    public void receiveEditPotions() {
        BaseMod.addPotion(PracticePotion.class, null, null, null, PracticePotion.POTION_ID, ThmodClassEnum.Seles_CLASS);
        BaseMod.addPotion(TrendsPotion.class, null, null, null, TrendsPotion.POTION_ID, ThmodClassEnum.Seles_CLASS);
        BaseMod.addPotion(MagicPotion.class, null, null, null, MagicPotion.POTION_ID, ThmodClassEnum.Seles_CLASS);
    }

    @Override
    public void receivePostInitialize() {
        receiveEditPotions();

        ModPanel settingsPanel = new ModPanel();
        String labelText;
        if (Settings.language == Settings.GameLanguage.ZHS) {
            labelText = "启用新版小屋子(重启以生效)";
        } else if (Settings.language == Settings.GameLanguage.ZHT) {
            labelText = "啟用新版小屋子(重啟以生效)";
        } else {
            labelText = "Enable New TinyHouse (Restart Required)";
        }

        ModLabeledToggleButton changedTinyHouseButton = new ModLabeledToggleButton(
                labelText,
                350.0F,
                700.0F,
                Settings.CREAM_COLOR,
                FontHelper.charDescFont,
                changed_tinyHouse,
                settingsPanel,
                (label) -> {},
                (button) -> {
                    changed_tinyHouse = button.enabled;
                    try {
                        config.setBool("changed_tinyHouse", changed_tinyHouse);
                        config.save();
                    } catch (Exception e) {
                        logger.error("Failed to save ChthollyConfig", e);
                    }
                }
        );

        settingsPanel.addUIElement(changedTinyHouseButton);
        Texture badgeTexture = ImageMaster.loadImage(MOD_BADGE);
        BaseMod.registerModBadge(
                badgeTexture,
                "ChthollyMod",
                "某珂学家",
                "纵使日薄西山, 即使看不见未来, 此时此刻的光辉, 盼君勿忘。",
                settingsPanel
        );
    }

    @Override
    public void receivePostEnergyRecharge() {
        for (AbstractCard c : recyclecards) {
            AbstractCard card = c.makeStatEquivalentCopy();
            AbstractDungeon.effectList.add(
                    new ShowCardAndAddToDrawPileEffect(
                            card, Settings.WIDTH / 2.0F, Settings.HEIGHT / 2.0F, false, true, true
                    )
            );
        }
        recyclecards.clear();
    }

    static class Keywords {
        Keyword[] keywords;
    }
}
