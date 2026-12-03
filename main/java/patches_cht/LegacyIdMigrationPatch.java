package patches_cht;

import chthollyMod.chthollyMod;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.PotionHelper;
import com.megacrit.cardcrawl.helpers.RelicLibrary;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Backward-compatibility migration patch for pre-0.0.3 save files.
 * Redirects legacy unprefixed ChthollyMod card/relic/potion IDs to "Chtholly:<id>"
 * only when no other mod owns the unprefixed ID.
 */
public class LegacyIdMigrationPatch {

    private static final Set<String> LEGACY_CARD_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "Adjust_Sword",
            "Alert_N",
            "Avg_Strike",
            "Blue_Card",
            "Brilliance_N",
            "Butter_Cake",
            "Chop_Of_Death",
            "Combo_Attack",
            "Concern_N",
            "Confidence_N",
            "Defend_Chtholly",
            "Emergency_Cooking",
            "Endure_Eve",
            "Experience_N",
            "Fearless_Of_Death",
            "Fight_Battle",
            "Flying_Slash",
            "Fully_Armed",
            "Get_Energy",
            "Get_Memory",
            "Green_Card",
            "Hone_N",
            "Illusory_Ruckus",
            "Insight_N",
            "Look_Back",
            "Lose_Memory",
            "Magic_Avoid",
            "Magic_Block",
            "Magic_Boundless",
            "Magic_Chain",
            "Magic_Circle",
            "Magic_Cover",
            "Magic_Draw",
            "Magic_Fire",
            "Magic_Flammability",
            "Magic_Focus",
            "Magic_Freely",
            "Magic_Hash",
            "Magic_Illusion",
            "Magic_Increase",
            "Magic_Out",
            "Magic_Overflow",
            "Magic_Tap",
            "Many_Lives",
            "Memory_Erosion",
            "More_Amazonian",
            "Narrow_Escape",
            "On_Rush",
            "Ow_Forces",
            "Parsley_N",
            "Practice_Cooking",
            "Printf_Cht",
            "Probe_N",
            "Purple_Card",
            "Recall_N",
            "Red_Card",
            "Redemption_N",
            "Relive_N",
            "Remained_Image",
            "Remember_N",
            "Reminiscing_Past",
            "Rosemary_N",
            "Sage_N",
            "SavePower_Cht",
            "Scarborough_Fair",
            "Seek_N",
            "Selfless_N",
            "Simplify_Life",
            "Slash",
            "Sleep_N",
            "Some_Kicks",
            "Spin_Destiny",
            "Stop_N",
            "Strike_Chtholly",
            "Sword_LPT",
            "Tenacity_N",
            "The_Happiest",
            "The_Last_Bullets",
            "Thyme_N",
            "Touch_And_Go",
            "Unforgettable_N",
            "Wings_Of_Fairy",
            "illusion_Body"
    )));

    private static final Set<String> LEGACY_RELIC_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "C_Plus",
            "C_Se",
            "Crystal_Brooch",
            "GreyHat",
            "Grimoire",
            "Tailsman_Yellow",
            "TinyHouse_New"
    )));

    private static final Set<String> LEGACY_POTION_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "MagicPotion",
            "PracticePotion",
            "TrendsPotion"
    )));

    private static String remapCardId(String key) {
        if (key != null && !CardLibrary.cards.containsKey(key) && LEGACY_CARD_IDS.contains(key)) {
            return chthollyMod.makeID(key);
        }
        return key;
    }

    private static String remapRelicId(String key) {
        if (key != null && !RelicLibrary.isARelic(key) && LEGACY_RELIC_IDS.contains(key)) {
            return chthollyMod.makeID(key);
        }
        return key;
    }

    @SpirePatch(clz = CardLibrary.class, method = "getCard", paramtypez = {String.class})
    public static class GetCardPatch {
        public static void Prefix(@ByRef String[] key) {
            key[0] = remapCardId(key[0]);
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "getCard", paramtypez = {AbstractPlayer.PlayerClass.class, String.class})
    public static class GetCardWithClassPatch {
        public static void Prefix(AbstractPlayer.PlayerClass plyrClass, @ByRef String[] key) {
            key[0] = remapCardId(key[0]);
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "getCopy", paramtypez = {String.class, int.class, int.class})
    public static class GetCopyPatch {
        public static void Prefix(@ByRef String[] key, int upgradeTime, int misc) {
            key[0] = remapCardId(key[0]);
        }
    }

    @SpirePatch(clz = RelicLibrary.class, method = "getRelic", paramtypez = {String.class})
    public static class GetRelicPatch {
        public static void Prefix(@ByRef String[] key) {
            key[0] = remapRelicId(key[0]);
        }
    }

    @SpirePatch(clz = PotionHelper.class, method = "getPotion", paramtypez = {String.class})
    public static class GetPotionPatch {
        public static void Prefix(@ByRef String[] name) {
            if (name[0] != null && LEGACY_POTION_IDS.contains(name[0])) {
                name[0] = chthollyMod.makeID(name[0]);
            }
        }
    }
}
