package cards.chtho;

import cards.AbstractChthollyCard;
import characters.chtholly;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import patches_cht.AbstractCardEnum;

public class Relive_N extends AbstractChthollyCard {
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("Chtholly:Relive_N");
    public static final String ID = "Chtholly:Relive_N";

    public Relive_N() {
        super(ID, cardStrings.NAME, "img/cards_Chtholly/Relive_N.png", 1, cardStrings.DESCRIPTION, CardType.SKILL, AbstractCardEnum.Chtho_COLOR, CardRarity.RARE, CardTarget.SELF);
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
        this.exhaust = true;
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
        if (p.getPower("Chtholly:Lose_Memory") != null) {
            p.increaseMaxHp(p.getPower("Chtholly:Lose_Memory").amount / 2, false);
            this.addToTop(new RemoveSpecificPowerAction(p, p, "Chtholly:Lose_Memory"));
            if (p instanceof chtholly) { ((chtholly) p).setHairStage(chtholly.SKIN_BLUE); }
        }
        if (p.getPower("Chtholly:EndTurnDeathPower_New") != null) {
            this.addToTop(new RemoveSpecificPowerAction(p, p, "Chtholly:EndTurnDeathPower_New"));
        }
    }

    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.selfRetain = true;
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            initializeDescription();
        }
    }


    public AbstractCard makeCopy() {
        return new Relive_N();
    }
}
