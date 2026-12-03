package power;



import chthollyMod.chthollyMod;
import util.Cht_Helper;
import characters.chtholly;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.RainingGoldEffect;
import com.megacrit.cardcrawl.vfx.combat.LightningEffect;

public class Lose_Memory_Power extends AbstractPower {
    public static final String POWER_ID = "Chtholly:Lose_Memory";
    private static final PowerStrings powerStrings;
    private static int GET_POWER = 1;

    public static int amount_N;
    public boolean flag = false;

    public Lose_Memory_Power(AbstractCreature owner, int amount) {
        this.name = powerStrings.NAME;
        this.ID = "Chtholly:Lose_Memory";
        this.owner = owner;
        this.amount = amount;
        this.updateDescription();
        this.loadRegion("mantra");
        this.type = PowerType.BUFF;
        GameActionManager var10000 = AbstractDungeon.actionManager;
        var10000.mantraGained += amount;
    }

    public void playApplyPowerSfx() {
        CardCrawlGame.sound.play("POWER_MANTRA", 0.05F);
    }

    public void updateDescription() {
        this.description = powerStrings.DESCRIPTIONS[0] + powerStrings.DESCRIPTIONS[1];
    }

    public void stackPower(int stackAmount) {
        int count = 1;
        count++;
        //super.stackPower(stackAmount);
        if (this.amount == -1) {
            chthollyMod.logger.debug("Lose_Memory_Power stackPower called with amount == -1");
        } else {
            this.fontScale = 8.0F;
            //表示不获得失忆
            if (this.owner.getPower("Chtholly:Guard") != null && stackAmount > 0) {
                this.owner.getPower("Chtholly:Guard").flash();
                this.owner.gainGold(stackAmount);
                AbstractDungeon.effectList.add(new RainingGoldEffect(stackAmount * 2, true));
            }
            //判断每次获取失忆时获取格挡
            else if (this.owner.getPower("Chtholly:Unforgettable") != null && stackAmount > 0) {
                this.owner.getPower("Chtholly:Unforgettable").flash();
                this.addToBot(new GainBlockAction(this.owner, this.owner.getPower("Chtholly:Unforgettable").amount, Settings.FAST_MODE));
                this.amount += stackAmount;
                if (stackAmount > 0 && !this.flag && AbstractDungeon.player.hasRelic("Chtholly:Crystal_Brooch")) {
                    this.flag = true;
                    this.addToBot(new GainEnergyAction(1));
                    AbstractRelic r = AbstractDungeon.player.getRelic("Chtholly:Crystal_Brooch");
                    this.addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, r));
                    r.flash();
                }
            }
            //表示获得失忆
            else {
                this.amount += stackAmount;
                if (stackAmount > 0 && !this.flag && AbstractDungeon.player.hasRelic("Chtholly:Crystal_Brooch")) {
                    this.flag = true;
                    this.addToBot(new GainEnergyAction(1));
                    AbstractRelic r = AbstractDungeon.player.getRelic("Chtholly:Crystal_Brooch");
                    this.addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, r));
                    r.flash();
                }
            }
        }
        amount_N += stackAmount;
        if ((this.amount >= 0 && this.amount < 5) || AbstractDungeon.player.getPower("Chtholly:Lose_Memory") == null) {
            AbstractDungeon.player.img = Cht_Helper.getTexture(chtholly.SELES_STAND);
        }
        if (this.amount == 5) {
            AbstractDungeon.player.img = Cht_Helper.getTexture(chtholly.SELES_STAND_Mid);
        }
        if (this.amount > 5 && this.amount < 10) {
            AbstractDungeon.player.img = Cht_Helper.getTexture(chtholly.SELES_STAND_Mid);
            addToBot((AbstractGameAction) new ApplyPowerAction((AbstractCreature) this.owner, (AbstractCreature) this.owner, new StrengthPower((AbstractCreature) this.owner, count), count));
        }
        if (this.amount >= 10) {
            AbstractDungeon.player.img = Cht_Helper.getTexture(chtholly.SELES_STAND_End);
            addToBot((AbstractGameAction) new VFXAction((AbstractGameEffect) new LightningEffect(this.owner.hb.cX, this.owner.hb.cY)));
            //addToBot((AbstractGameAction) new LoseHPAction(this.owner, this.owner, 99999));
            addToBot((AbstractGameAction) new ApplyPowerAction((AbstractCreature) this.owner, (AbstractCreature) this.owner, (AbstractPower) new EndTurnDeathPower_New((AbstractCreature) this.owner)));
            addToBot((AbstractGameAction) new ApplyPowerAction((AbstractCreature) this.owner, (AbstractCreature) this.owner, new StrengthPower((AbstractCreature) this.owner, count), count));
            //addToBot((AbstractGameAction) new RemoveSpecificPowerAction(this.owner, this.owner, "Chtholly:Lose_Memory"));
            if (this.amount != 10) {
                this.amount -= 10;
            }
            if (this.amount < 0) {
                this.addToTop(new RemoveSpecificPowerAction(this.owner, this.owner, "Chtholly:Lose_Memory"));
                AbstractDungeon.player.img = Cht_Helper.getTexture(chtholly.SELES_STAND);
            }
        }
        if (this.amount <= 0) {
            this.addToTop(new RemoveSpecificPowerAction(this.owner, this.owner, "Chtholly:Lose_Memory"));
            AbstractDungeon.player.img = Cht_Helper.getTexture(chtholly.SELES_STAND);
        }
    }

    public void atStartOfTurn() {
        this.flag = false;
    }

    static {
        powerStrings = CardCrawlGame.languagePack.getPowerStrings("Chtholly:Lose_Memory");
    }
}

