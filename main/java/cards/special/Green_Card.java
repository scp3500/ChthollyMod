package cards.special;


import basemod.AutoAdd;
import action.DiscoveryAction_N;
import cards.AbstractChthollyCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import util.Cht_Helper;

@AutoAdd.Ignore
public class Green_Card extends AbstractChthollyCard {
    public static final String ID = "Chtholly:Green_Card";
    private static final CardStrings cardStrings;

    public Green_Card() {
        super("Chtholly:Green_Card", cardStrings.NAME, "img/cards_Chtholly/Green_Card.png", -2, cardStrings.DESCRIPTION, AbstractCard.CardType.STATUS, AbstractCard.CardColor.COLORLESS, AbstractCard.CardRarity.COMMON, AbstractCard.CardTarget.NONE);
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
    }

    public void onChoseThisOption() {
        this.addToBot(new DiscoveryAction_N(1, Cht_Helper.CardType.GREEN));
    }

    public void upgrade() {
    }

    public AbstractCard makeCopy() {
        return new Green_Card();
    }

    static {
        cardStrings = CardCrawlGame.languagePack.getCardStrings("Chtholly:Green_Card");
    }
}
