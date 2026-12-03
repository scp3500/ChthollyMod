package vfx;

import chthollyMod.chthollyMod;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import patches_cht.CardTagEnum;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Central dispatcher for card-specific visual effects in ChthollyMod.
 */
public final class CardVfxHelper {

    private static final Set<String> HEAVY_CROSS_CARDS = new HashSet<>(Arrays.asList(
            chthollyMod.makeID("Chop_Of_Death"),
            chthollyMod.makeID("Selfless_N"),
            chthollyMod.makeID("Alert_N")
    ));

    private static final Set<String> SWORD_SLASH_CARDS = new HashSet<>(Arrays.asList(
            chthollyMod.makeID("Strike_Chtholly"),
            chthollyMod.makeID("Slash"),
            chthollyMod.makeID("Flying_Slash"),
            chthollyMod.makeID("Combo_Attack"),
            chthollyMod.makeID("Remained_Image"),
            chthollyMod.makeID("Some_Kicks"),
            chthollyMod.makeID("Sword_LPT"),
            chthollyMod.makeID("The_Last_Bullets"),
            chthollyMod.makeID("Touch_And_Go"),
            chthollyMod.makeID("Endure_Eve"),
            chthollyMod.makeID("Avg_Strike"),
            chthollyMod.makeID("Hone_N")
    ));

    private CardVfxHelper() {
    }

    public static void triggerForCard(AbstractCard card, AbstractPlayer player, AbstractMonster target) {
        if (card == null || player == null || AbstractDungeon.effectsQueue == null) {
            return;
        }

        String id = card.cardID;
        float px = player.hb.cX;
        float py = player.hb.cY;
        float tx = target != null ? target.hb.cX : Settings.WIDTH * 0.72F;
        float ty = target != null ? target.hb.cY : py;

        // 1. Signature showcase cards
        if (chthollyMod.makeID("Scarborough_Fair").equals(id)) {
            AbstractDungeon.effectsQueue.add(new ScarboroughFairEffect());
        } else if (chthollyMod.makeID("The_Happiest").equals(id)) {
            AbstractDungeon.effectsQueue.add(new HappiestStarlightEffect(player.drawX, player.drawY));
        } else if (chthollyMod.makeID("Relive_N").equals(id)) {
            AbstractDungeon.effectsQueue.add(new MemoryPurifyEffect(px, py));
        }

        // 2. Heavy crimson-cyan cross-slash finishers
        if (HEAVY_CROSS_CARDS.contains(id)) {
            if (target != null) {
                AbstractDungeon.effectsQueue.add(new SenioriousSlashEffect(tx, ty, true));
            } else if (AbstractDungeon.getCurrRoom() != null && AbstractDungeon.getCurrRoom().monsters != null) {
                for (AbstractMonster m : AbstractDungeon.getCurrRoom().monsters.monsters) {
                    if (!m.isDeadOrEscaped()) {
                        AbstractDungeon.effectsQueue.add(new SenioriousSlashEffect(m.hb.cX, m.hb.cY, true));
                    }
                }
            }
        } else if (SWORD_SLASH_CARDS.contains(id)) {
            AbstractDungeon.effectsQueue.add(new SenioriousSlashEffect(tx, ty, false));
        }

        // 3. Magic-series cards (auto-scales intensity with timesUpgraded, e.g. Magic_Fire)
        if (card.hasTag(CardTagEnum.Magic)) {
            int intensity = 1 + Math.max(0, card.timesUpgraded);
            float fx = (card.type == AbstractCard.CardType.ATTACK && target != null) ? tx : px;
            float fy = (card.type == AbstractCard.CardType.ATTACK && target != null) ? ty : player.drawY + 60.0F * Settings.scale;
            AbstractDungeon.effectsQueue.add(new MagicAuraEffect(fx, fy, intensity));
        }
    }
}
