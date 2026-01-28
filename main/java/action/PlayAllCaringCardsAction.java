package action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class PlayAllCaringCardsAction extends AbstractGameAction {
    public  AbstractCard card;
    public PlayAllCaringCardsAction(AbstractCard card) {
        this.card = card;
    }
    @Override
    public void update() {
        AbstractMonster m = (AbstractDungeon.getCurrRoom()).monsters.getRandomMonster(null, true, AbstractDungeon.cardRandomRng);

        if (this.card.exhaust || this.card.type == AbstractCard.CardType.POWER) {
            this.card.purgeOnUse = true;
            AbstractDungeon.actionManager.addCardQueueItem(new CardQueueItem(this.card, m, card.energyOnUse, true, true), true);
        } else {
            AbstractCard tmp = this.card.makeSameInstanceOf();
            AbstractDungeon.player.limbo.addToBottom(tmp);
            tmp.current_x = this.card.current_x;
            tmp.current_y = this.card.current_y;
            tmp.target_x = (float) Settings.WIDTH / 2.0F - 300.0F * Settings.scale;
            tmp.target_y = (float)Settings.HEIGHT / 2.0F;
            if (m != null) {
                tmp.calculateCardDamage(m);
            }
            tmp.purgeOnUse = true;
            AbstractDungeon.actionManager.addCardQueueItem(new CardQueueItem(tmp, m, card.energyOnUse, true, true), true);
            AbstractDungeon.player.hand.moveToDeck(this.card, true);
        }
        this.isDone = true;
    }
}
