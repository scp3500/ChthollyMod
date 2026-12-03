package power;

import characters.chtholly;
import chthollyMod.chthollyMod;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.RainingGoldEffect;
import com.megacrit.cardcrawl.vfx.combat.LightningEffect;

public class Lose_Memory_Power extends AbstractPower {
    public static final String POWER_ID = "Chtholly:Lose_Memory";
    private static final PowerStrings powerStrings;
    public static int amount_N;
    public boolean flag = false;

    public Lose_Memory_Power(AbstractCreature owner, int amount) {
        this.name = powerStrings.NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.updateDescription();
        this.loadRegion("mantra");
        this.type = PowerType.BUFF;
        GameActionManager var10000 = AbstractDungeon.actionManager;
        var10000.mantraGained += amount;
        syncHairStage();
    }

    private void syncHairStage() {
        if (!(AbstractDungeon.player instanceof chtholly)) {
            return;
        }
        chtholly c = (chtholly) AbstractDungeon.player;
        if (this.amount >= 10) {
            c.setHairStage(chtholly.SKIN_RED);
        } else if (this.amount >= 5) {
            c.setHairStage(chtholly.SKIN_MID);
        } else {
            c.setHairStage(chtholly.SKIN_BLUE);
        }
    }

    @Override
    public void onRemove() {
        if (AbstractDungeon.player instanceof chtholly) {
            ((chtholly) AbstractDungeon.player).setHairStage(chtholly.SKIN_BLUE);
        }
    }

    @Override
    public void playApplyPowerSfx() {
        CardCrawlGame.sound.play("POWER_MANTRA", 0.05F);
    }

    @Override
    public void updateDescription() {
        this.description = powerStrings.DESCRIPTIONS[0] + powerStrings.DESCRIPTIONS[1];
    }

    @Override
    public void stackPower(int stackAmount) {
        int count = 2;
        if (this.amount == -1) {
            chthollyMod.logger.debug("Lose_Memory_Power stackPower called with amount == -1");
        } else {
            this.fontScale = 8.0F;
            if (this.owner.getPower("Chtholly:Guard") != null && stackAmount > 0) {
                this.owner.getPower("Chtholly:Guard").flash();
                this.owner.gainGold(stackAmount);
                AbstractDungeon.effectList.add(new RainingGoldEffect(stackAmount * 2, true));
            } else if (this.owner.getPower("Chtholly:Unforgettable") != null && stackAmount > 0) {
                this.owner.getPower("Chtholly:Unforgettable").flash();
                this.addToBot(new GainBlockAction(this.owner, this.owner.getPower("Chtholly:Unforgettable").amount, Settings.FAST_MODE));
                this.amount += stackAmount;
                triggerCrystalBrooch(stackAmount);
            } else {
                this.amount += stackAmount;
                triggerCrystalBrooch(stackAmount);
            }
        }
        amount_N += stackAmount;

        if (this.amount > 5 && this.amount < 10) {
            addToBot(new ApplyPowerAction(this.owner, this.owner, new StrengthPower(this.owner, count), count));
        }
        if (this.amount >= 10) {
            if (AbstractDungeon.player instanceof chtholly) {
                ((chtholly) AbstractDungeon.player).setHairStage(chtholly.SKIN_RED);
            }
            addToBot(new VFXAction(new LightningEffect(this.owner.hb.cX, this.owner.hb.cY)));
            addToBot(new ApplyPowerAction(this.owner, this.owner, new EndTurnDeathPower_New(this.owner)));
            addToBot(new ApplyPowerAction(this.owner, this.owner, new StrengthPower(this.owner, count), count));
            if (this.amount != 10) {
                this.amount -= 10;
            }
            if (this.amount < 0) {
                this.addToTop(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
            }
        } else {
            syncHairStage();
        }
        if (this.amount <= 0) {
            this.addToTop(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
            if (AbstractDungeon.player instanceof chtholly) {
                ((chtholly) AbstractDungeon.player).setHairStage(chtholly.SKIN_BLUE);
            }
        }
    }

    private void triggerCrystalBrooch(int stackAmount) {
        if (stackAmount > 0 && !this.flag && AbstractDungeon.player.hasRelic("Chtholly:Crystal_Brooch")) {
            this.flag = true;
            this.addToBot(new GainEnergyAction(1));
            AbstractRelic r = AbstractDungeon.player.getRelic("Chtholly:Crystal_Brooch");
            this.addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, r));
            r.flash();
        }
    }

    @Override
    public void atStartOfTurn() {
        this.flag = false;
    }

    static {
        powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    }
}
