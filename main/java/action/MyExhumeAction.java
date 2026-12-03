package action;

import com.megacrit.cardcrawl.actions.unique.ExhumeAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.UIStrings;

import java.util.ArrayList;
import java.util.Iterator;

import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.cardRandomRng;

public class MyExhumeAction extends ExhumeAction {
    private final AbstractPlayer p;
    private final boolean upgrade;
    private static final UIStrings uiStrings;
    public static final String[] TEXT;
    private final ArrayList<AbstractCard> exhumes = new ArrayList<>();

    public MyExhumeAction(boolean upgrade) {
        super(upgrade);
        this.upgrade = upgrade;
        this.p = AbstractDungeon.player;
        this.setValues(this.p, AbstractDungeon.player, this.amount);
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = Settings.ACTION_DUR_FAST;
    }

    @Override
    public void update() {
        Iterator<AbstractCard> iterator;
        AbstractCard derp;

        if (AbstractDungeon.player.hand.size() == 10) {
            AbstractDungeon.player.createHandIsFullDialog();
            this.isDone = true;
        } else if (this.p.exhaustPile.isEmpty()) {
            this.isDone = true;
        } else if (this.p.exhaustPile.size() == 1) {
            if ((this.p.exhaustPile.group.get(0)).cardID.equals("Exhume") || (this.p.exhaustPile.group.get(0)).cardID.equals("Chtholly:Rosemary_N")) {
                this.isDone = true;
            } else {
                AbstractCard card = this.p.exhaustPile.getTopCard();
                card.unfadeOut();
                addCardToHand(card);
                this.p.exhaustPile.removeCard(card);

                card.unhover();
                card.fadingOut = false;
                this.isDone = true;
            }
        } else {
            iterator = this.p.exhaustPile.group.iterator();

            while (iterator.hasNext()) {
                derp = iterator.next();
                derp.stopGlowing();
                derp.unhover();
                derp.unfadeOut();
            }

            iterator = this.p.exhaustPile.group.iterator();

            while (iterator.hasNext()) {
                derp = iterator.next();
                if (derp.cardID.equals("Exhume") || derp.cardID.equals("Chtholly:Rosemary_N")) {
                    iterator.remove();
                    this.exhumes.add(derp);
                }
            }

            if (this.p.exhaustPile.isEmpty()) {
                this.p.exhaustPile.group.addAll(this.exhumes);
                this.exhumes.clear();
                this.isDone = true;
            } else {
                AbstractCard card = this.p.exhaustPile.getRandomCard(cardRandomRng);
                card.unfadeOut();
                addCardToHand(card);
                this.p.exhaustPile.removeCard(card);

                card.unhover();
                card.fadingOut = false;
                this.isDone = true;
            }
        }
    }

    private void addCardToHand(AbstractCard card) {
        this.p.hand.addToHand(card);
        if (AbstractDungeon.player.hasPower("Corruption") && card.type == AbstractCard.CardType.SKILL) {
            card.setCostForTurn(-9);
        }

        if (this.upgrade && card.canUpgrade()) {
            card.upgrade();
        }
    }

    static {
        uiStrings = CardCrawlGame.languagePack.getUIString("ExhumeAction");
        TEXT = uiStrings.TEXT;
    }
}
