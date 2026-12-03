//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package power;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import patches_cht.CardTagEnum;

public class Magic_ImpactPower extends AbstractPower {
    public static final String POWER_ID = "Chtholly:Magic_Impact";
    private static final PowerStrings powerStrings;
    public static final String NAME;
    public static final String[] DESCRIPTIONS;
    private boolean justApplied = false;
    public static int number;
    public int count = 0;

    public Magic_ImpactPower(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = "Chtholly:Magic_Impact";
        this.owner = owner;
        this.amount = amount;
        this.updateDescription();
        this.loadRegion("thorns");
        this.type = PowerType.BUFF;
    }

    public void atStartOfTurn() {
        this.count = 0;
        for (AbstractCard card : AbstractDungeon.player.masterDeck.group) {
            if (card.hasTag(CardTagEnum.Magic)) {
                this.count++;
            }
        }
    }

    public void updateDescription() {
        int count2 = 0;
        for (AbstractCard card : AbstractDungeon.player.masterDeck.group) {
            if (card.hasTag(CardTagEnum.Magic)) {
                count2++;
            }
        }
        this.description = DESCRIPTIONS[0] + count2 * 3 + DESCRIPTIONS[1];
    }

    public int onLoseHp(int damageAmount) {
        AbstractMonster m = AbstractDungeon.getRandomMonster();
        if (this.count != 0){
            addToTop((AbstractGameAction) new DamageAction(m, new DamageInfo(this.owner, this.count * 3, DamageInfo.DamageType.THORNS), AbstractGameAction.AttackEffect.SLASH_HORIZONTAL, true));
        }
        this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, "Chtholly:Magic_Impact"));
        return damageAmount;
    }

    static {
        powerStrings = CardCrawlGame.languagePack.getPowerStrings("Chtholly:Magic_Impact");
        NAME = powerStrings.NAME;
        DESCRIPTIONS = powerStrings.DESCRIPTIONS;
    }
}

