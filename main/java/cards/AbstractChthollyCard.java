package cards;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import patches_cht.CardTagEnum;

public abstract class AbstractChthollyCard extends CustomCard {
    public AbstractChthollyCard(String id, String name, String img, int cost, String rawDescription, CardType type, CardColor color, CardRarity rarity, CardTarget target) {
        super(id, name, img, cost, rawDescription, type, color, rarity, target);
    }


    public void triggerOnGlowCheck() {
        if(this.hasTag(CardTagEnum.Magic)) {
            this.glowColor =  CardHelper.getColor(166,60,204).cpy();
        }
    }
}
