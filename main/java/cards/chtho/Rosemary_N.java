package cards.chtho;

import action.MyExhumeAction;
import cards.AbstractChthollyCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import patches_cht.AbstractCardEnum;
import power.Lose_Memory_Power;

public class Rosemary_N extends AbstractChthollyCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Chtholly:Rosemary_N");
    public static final String ID = "Chtholly:Rosemary_N";

    public Rosemary_N() {
        super(ID, cardStrings.NAME, "img/cards_Chtholly/Rosemary_N.png", 1, cardStrings.DESCRIPTION, CardType.SKILL, AbstractCardEnum.Chtho_COLOR, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseMagicNumber = 4;
        this.magicNumber = this.baseMagicNumber;
        this.exhaust = true;
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
        onChoseThisOption();
    }

    public void onChoseThisOption() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p.getPower("Chtholly:Lose_Memory") != null && p.getPower("Chtholly:Lose_Memory").amount <= this.magicNumber) {
            this.addToTop(new RemoveSpecificPowerAction(p, p, "Chtholly:Lose_Memory"));
        }else {
            addToBot(new ApplyPowerAction(p, p, new Lose_Memory_Power(p, -this.magicNumber), -this.magicNumber));
        }
        this.addToBot(new MyExhumeAction(false));
    }

    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(2);
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }


    public AbstractCard makeCopy() {
        return new Rosemary_N();
    }
}

