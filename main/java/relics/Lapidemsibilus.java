package relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;

public class Lapidemsibilus extends CustomRelic {
    public static final String ID = "Lapidemsibilus";
    private static final String IMG = "img/relics_Chtholly/GreyHat.png";
    private static final String IMG_OTL = "img/relics_Chtholly/outline/GreyHat.png";

    //调用父类的构造方法，传参为super(遗物ID,遗物全图，遗物白底图，遗物稀有度，获得遗物时的音效)
    public Lapidemsibilus() {
        super(ID, ImageMaster.loadImage(IMG), ImageMaster.loadImage(IMG_OTL), RelicTier.SHOP, LandingSound.FLAT);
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

    @Override
    public String getUpdatedDescription() {
        return this.DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new Lapidemsibilus();
    }
}
