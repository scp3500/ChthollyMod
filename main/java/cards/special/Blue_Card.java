package cards.special;

import action.DiscoveryAction_N;
import cards.AbstractChthollyCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import util.Cht_Helper;

public class Blue_Card extends AbstractChthollyCard {
    public static final String ID = "Blue_Card";
    private static final CardStrings cardStrings;

    public Blue_Card() {
        super("Blue_Card", cardStrings.NAME, "img/cards_Chtholly/Blue_Card.png", -2, cardStrings.DESCRIPTION, AbstractCard.CardType.STATUS, AbstractCard.CardColor.COLORLESS, AbstractCard.CardRarity.COMMON, AbstractCard.CardTarget.NONE);
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
    }

    public void onChoseThisOption() {
        this.addToBot(new DiscoveryAction_N(1, Cht_Helper.CardType.BLUE));
    }

    public void upgrade() {
    }

    public AbstractCard makeCopy() {
        return new Blue_Card();
    }

    static {
        cardStrings = CardCrawlGame.languagePack.getCardStrings("Blue_Card");
    }
}
