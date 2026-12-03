package relics;

import basemod.abstracts.CustomRelic;
import com.evacipated.cardcrawl.mod.stslib.relics.BetterOnLoseHpRelic;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

public class Tailsman_Yellow extends CustomRelic implements BetterOnLoseHpRelic {
    public static final String ID = "Chtholly:Tailsman_Yellow";
    private static final String IMG = "img/relics_Chtholly/Tailsman_Yellow.png";
    private static final String IMG_OTL = "img/relics_Chtholly/outline/Tailsman_Yellow.png";

    //调用父类的构造方法，传参为super(遗物ID,遗物全图，遗物白底图，遗物稀有度，获得遗物时的音效)
    public Tailsman_Yellow() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.UNCOMMON, LandingSound.MAGICAL);
        this.counter = 2;
    }

    @Override
    public int betterOnLoseHp(DamageInfo damageInfo, int i) {
        if(AbstractDungeon.currMapNode != null && (AbstractDungeon.getCurrRoom()).phase == AbstractRoom.RoomPhase.EVENT && !this.usedUp) {
            this.flash();
            this.use();
            return 0;
        }
        return i;
    }

    public void setCounter(int setCounter) {
        this.counter = setCounter;
        if (setCounter == 0) {
            usedUp();
        } else if (setCounter == 1) {
            this.description = this.DESCRIPTIONS[1];
        }
    }

    @Override
    public void atBattleStart() {
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
    }

    @Override
    public void onVictory() {
    }

    public void use() {
        flash();
        this.counter--;
        if (this.counter == 0) {
            setCounter(0);
        } else {
            this.description = this.DESCRIPTIONS[1];
        }
    }
    public boolean canSpawn() {
        return (Settings.isEndless || AbstractDungeon.floorNum <= 48);
    }

    @Override
    public String getUpdatedDescription() {
        return this.DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return (AbstractRelic)new Tailsman_Yellow();
    }
}