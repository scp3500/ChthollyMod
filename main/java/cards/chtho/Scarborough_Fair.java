package cards.chtho;

import cards.AbstractChthollyCard;
import chthollyMod.chthollyMod;
import com.badlogic.gdx.Gdx;
import com.megacrit.cardcrawl.actions.watcher.ChooseOneAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import patches_cht.AbstractCardEnum;
import util.Cht_Helper;

import java.util.ArrayList;

public class Scarborough_Fair extends AbstractChthollyCard {
    public static final String ID = chthollyMod.makeID("Scarborough_Fair");
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    private static final float PREVIEW_ROTATE_INTERVAL = 1.2F;

    private final AbstractCard[] previewCards;
    private int previewIndex = 0;
    private float previewTimer = PREVIEW_ROTATE_INTERVAL;

    public Scarborough_Fair() {
        super(
                ID,
                cardStrings.NAME,
                "img/cards_Chtholly/Scarborough_Fair.png",
                2,
                cardStrings.DESCRIPTION,
                CardType.SKILL,
                AbstractCardEnum.Chtho_COLOR,
                CardRarity.UNCOMMON,
                CardTarget.SELF
        );
        this.previewCards = new AbstractCard[] {
                new Parsley_N(),
                new Sage_N(),
                new Rosemary_N(),
                new Thyme_N()
        };
        this.cardsToPreview = this.previewCards[0];
        this.exhaust = true;
    }

    @Override
    public void update() {
        super.update();
        if (this.hb.hovered) {
            this.previewTimer -= Gdx.graphics.getDeltaTime();
            if (this.previewTimer <= 0.0F) {
                this.previewTimer = PREVIEW_ROTATE_INTERVAL;
                this.previewIndex = (this.previewIndex + 1) % this.previewCards.length;
                this.cardsToPreview = this.previewCards[this.previewIndex];
            }
        }
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        ArrayList<AbstractCard> stanceChoices = new ArrayList<>();
        stanceChoices.add(new Parsley_N());
        stanceChoices.add(new Sage_N());
        stanceChoices.add(new Rosemary_N());
        stanceChoices.add(new Thyme_N());
        if (this.upgraded) {
            for (AbstractCard c : stanceChoices) {
                c.upgrade();
            }
        }
        addToBot(new ChooseOneAction(stanceChoices));
        if (!Cht_Helper.isPlay) {
            CardCrawlGame.sound.playA("SCAR", 0.0F);
        }
        Cht_Helper.isPlay = true;
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            initializeDescription();
            for (AbstractCard c : this.previewCards) {
                c.upgrade();
            }
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new Scarborough_Fair();
    }
}
