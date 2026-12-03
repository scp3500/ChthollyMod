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

import java.util.concurrent.CompletableFuture;

@AutoAdd.Ignore
public class Red_Card extends AbstractChthollyCard {
    public static final String ID = "Chtholly:Red_Card";
    private static final CardStrings cardStrings;
    public StringBuilder sb = new StringBuilder();

    public Red_Card() {
        super("Chtholly:Red_Card", cardStrings.NAME, "img/cards_Chtholly/Red_Card.png", -2, cardStrings.DESCRIPTION, AbstractCard.CardType.STATUS, AbstractCard.CardColor.COLORLESS, AbstractCard.CardRarity.COMMON, AbstractCard.CardTarget.NONE);
    }

    public void use(AbstractPlayer p, AbstractMonster m) {
    }

    public void onChoseThisOption() {
        this.addToBot(new DiscoveryAction_N(1, Cht_Helper.CardType.RED));
    }

    public void upgrade() {
    }

    public AbstractCard makeCopy() {
        return new Red_Card();
    }

    static {
        cardStrings = CardCrawlGame.languagePack.getCardStrings("Chtholly:Red_Card");
    }
}
