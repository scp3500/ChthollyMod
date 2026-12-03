package power;

import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.lang.reflect.Field;

public class The_Happiest_Power extends AbstractPower {
    public static final String POWER_ID = "Chtholly:The_Happiest";
    private static final PowerStrings powerStrings;
    public static final String NAME;
    public static final String[] DESCRIPTIONS;
    public static int count;

    public The_Happiest_Power(AbstractCreature owner, int turns) {
        this.name = NAME;
        this.ID = "Chtholly:The_Happiest";
        this.owner = owner;
        this.amount = turns;
        this.updateDescription();
        this.loadRegion("intangible");
        this.priority = 99;
    }

    public void playApplyPowerSfx() {
        CardCrawlGame.sound.play("POWER_INTANGIBLE", 0.05F);
    }

    public float atDamageFinalReceive(float damage, DamageInfo.DamageType type) {
        damage = changeDamageToZero(damage);
        return damage;
    }

    public float atDamageReceive(float damage, DamageInfo.DamageType damageType) {
        damage = changeDamageToZero(damage);
        return damage;
    }

    private float changeDamageToZero(float damage) {
        for (AbstractMonster monster : (AbstractDungeon.getMonsters()).monsters) {
            if (damage >= this.owner.currentHealth) {
                damage = 0;
            }
            if (!monster.isDeadOrEscaped() && !monster.halfDead && monster.getIntentBaseDmg() > 0) {

                Field intentMultiAmtField;
                try {
                    intentMultiAmtField = AbstractMonster.class.getDeclaredField("intentMultiAmt");
                    intentMultiAmtField.setAccessible(true);
                    int intentMultiAmt = intentMultiAmtField.getInt(monster);
                    if (damage * (intentMultiAmt + 1) >= this.owner.currentHealth) {
                        damage = 0;
                    }
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return damage;
    }

    public void updateDescription() {
        this.description = DESCRIPTIONS[0];
    }

    public void atEndOfRound() {
        this.flash();
        if (this.amount == 0) {
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, "Chtholly:The_Happiest"));
        } else {
            this.addToBot(new ReducePowerAction(this.owner, this.owner, "Chtholly:The_Happiest", 1));
        }

    }

    static {
        powerStrings = CardCrawlGame.languagePack.getPowerStrings("Chtholly:The_Happiest");
        NAME = powerStrings.NAME;
        DESCRIPTIONS = powerStrings.DESCRIPTIONS;
    }
}
