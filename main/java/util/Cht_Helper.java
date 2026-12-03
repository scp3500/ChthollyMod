package util;

import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import patches_cht.AbstractCardEnum;
import patches_cht.CardTagEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Cht_Helper {
    public static boolean isPlay = false;

    private static final Map<String, Texture> TEXTURE_CACHE = new HashMap<>();

    private Cht_Helper() {
    }

    /**
     * Cache-backed texture loader to avoid leaking GPU VRAM when swapping character sprites.
     */
    public static Texture getTexture(String path) {
        Texture tex = TEXTURE_CACHE.get(path);
        if (tex == null) {
            tex = ImageMaster.loadImage(path);
            if (tex != null) {
                TEXTURE_CACHE.put(path, tex);
            }
        }
        return tex;
    }

    public static ArrayList<AbstractCard> getTrueCards(CardType type) {
        List<AbstractCard> pool = getPool(type);
        ArrayList<AbstractCard> result = new ArrayList<>();
        if (pool.isEmpty()) {
            return result;
        }
        Set<String> seen = new HashSet<>();
        int targetCount = Math.min(3, pool.size());
        int attempts = 0;
        while (result.size() < targetCount && attempts < targetCount * 20) {
            attempts++;
            AbstractCard candidate = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
            if (seen.add(candidate.cardID)) {
                result.add(candidate.makeCopy());
            }
        }
        return result;
    }

    private static List<AbstractCard> getPool(CardType type) {
        List<AbstractCard> pool = new ArrayList<>();
        for (AbstractCard c : CardLibrary.getAllCards()) {
            if (type == CardType.MAGIC) {
                if (c.color == AbstractCardEnum.Chtho_COLOR && c.hasTag(CardTagEnum.Magic)) {
                    pool.add(c);
                }
                continue;
            }
            if (c.rarity == AbstractCard.CardRarity.BASIC
                    || c.rarity == AbstractCard.CardRarity.SPECIAL
                    || c.rarity == AbstractCard.CardRarity.CURSE
                    || c.type == AbstractCard.CardType.STATUS
                    || c.type == AbstractCard.CardType.CURSE
                    || c.hasTag(AbstractCard.CardTags.HEALING)) {
                continue;
            }
            if (matchesColor(c.color, type)) {
                pool.add(c);
            }
        }
        return pool;
    }

    private static boolean matchesColor(AbstractCard.CardColor color, CardType type) {
        switch (type) {
            case RED:
                return color == AbstractCard.CardColor.RED;
            case GREEN:
                return color == AbstractCard.CardColor.GREEN;
            case BLUE:
                return color == AbstractCard.CardColor.BLUE;
            case PURPLE:
                return color == AbstractCard.CardColor.PURPLE;
            default:
                return false;
        }
    }

    private static AbstractCard pickRandom(CardType type) {
        List<AbstractCard> pool = getPool(type);
        if (pool.isEmpty()) {
            return AbstractDungeon.returnTrulyRandomCardInCombat().makeCopy();
        }
        int rng = AbstractDungeon.cardRandomRng.random(pool.size() - 1);
        return pool.get(rng).makeCopy();
    }

    public static AbstractCard getMagicCard() {
        return pickRandom(CardType.MAGIC);
    }

    public static AbstractCard getRedCard() {
        return pickRandom(CardType.RED);
    }

    public static AbstractCard getGreenCard() {
        return pickRandom(CardType.GREEN);
    }

    public static AbstractCard getBlueCard() {
        return pickRandom(CardType.BLUE);
    }

    public static AbstractCard getPurpleCard() {
        return pickRandom(CardType.PURPLE);
    }

    public static AbstractCard getCard(CardType cardType) {
        return pickRandom(cardType);
    }

    public enum CardType {
        MAGIC,
        RED,
        GREEN,
        BLUE,
        PURPLE
    }
}
