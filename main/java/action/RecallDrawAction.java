package action;

import chthollyMod.chthollyMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class RecallDrawAction extends AbstractGameAction {
    private final int maxAmount;

    public RecallDrawAction(AbstractPlayer source, int maxAmount) {
        this.setValues(this.target, source);
        this.actionType = ActionType.WAIT;
        this.maxAmount = maxAmount;
    }

    @Override
    public void update() {
        AbstractPower loseMemory = AbstractDungeon.player.getPower(chthollyMod.makeID("Lose_Memory"));
        if (loseMemory != null && loseMemory.amount > 0) {
            int drawCount = Math.min(this.maxAmount, loseMemory.amount);
            if (drawCount > 0) {
                this.addToTop(new DrawCardAction(this.source, drawCount));
            }
        }
        this.isDone = true;
    }
}
