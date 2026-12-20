package dev.nxnative.android;

/**
 * A non-combat world-boss cosmetic reward definition.
 *
 * The actual reward roll and asset creation must happen on the authoritative
 * world service / ICP asset ledger, never in this Android client model.
 */
public final class BossRewardDefinition {
    public enum RewardType {
        PROFESSION_WEAPON_APPEARANCE,
        PROFESSION_ARMOR_APPEARANCE,
        CYBER_PET
    }

    public enum Profession {
        BREAKER,
        SIGNALIST,
        GHOST,
        INTERFACE,
        MERCHANT,
        GLITCHED
    }

    public enum LifeSkill {
        CRAFTING,
        GATHERING,
        MERCHANT_TRADE,
        COOKING,
        HOUSING_DECORATION,
        EXPLORATION
    }

    public static final double MAX_SINGLE_LIFE_SKILL_BONUS_PERCENT = 3.0;
    public static final double MAX_COMBINED_LIFE_SKILL_BONUS_PERCENT = 5.0;

    private final String rewardTemplateId;
    private final String displayName;
    private final RewardType rewardType;
    private final Profession profession;
    private final LifeSkill lifeSkill;
    private final double lifeSkillBonusPercent;
    private final boolean glowingAppearance;
    private final boolean tradeable;

    public BossRewardDefinition(
            String rewardTemplateId,
            String displayName,
            RewardType rewardType,
            Profession profession,
            LifeSkill lifeSkill,
            double lifeSkillBonusPercent,
            boolean glowingAppearance,
            boolean tradeable) {
        if (rewardTemplateId == null || rewardTemplateId.trim().isEmpty()) {
            throw new IllegalArgumentException("rewardTemplateId must not be empty");
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("displayName must not be empty");
        }
        if (rewardType == null || lifeSkill == null) {
            throw new IllegalArgumentException("rewardType and lifeSkill are required");
        }
        if (Double.isNaN(lifeSkillBonusPercent) || Double.isInfinite(lifeSkillBonusPercent)
                || lifeSkillBonusPercent < 0.0
                || lifeSkillBonusPercent > MAX_SINGLE_LIFE_SKILL_BONUS_PERCENT) {
            throw new IllegalArgumentException("life-skill bonus must be between 0 and 3 percent");
        }
        if (rewardType == RewardType.CYBER_PET && profession != null) {
            throw new IllegalArgumentException("cyber pets are not profession-locked");
        }
        if (rewardType != RewardType.CYBER_PET && profession == null) {
            throw new IllegalArgumentException("profession appearance requires a profession");
        }

        this.rewardTemplateId = rewardTemplateId;
        this.displayName = displayName;
        this.rewardType = rewardType;
        this.profession = profession;
        this.lifeSkill = lifeSkill;
        this.lifeSkillBonusPercent = lifeSkillBonusPercent;
        this.glowingAppearance = glowingAppearance;
        this.tradeable = tradeable;
    }

    public String getRewardTemplateId() { return rewardTemplateId; }
    public String getDisplayName() { return displayName; }
    public RewardType getRewardType() { return rewardType; }
    public Profession getProfession() { return profession; }
    public LifeSkill getLifeSkill() { return lifeSkill; }
    public double getLifeSkillBonusPercent() { return lifeSkillBonusPercent; }
    public boolean hasGlowingAppearance() { return glowingAppearance; }
    public boolean isTradeable() { return tradeable; }

    /** Combined appearance/pet effects are capped to protect the game economy. */
    public static double capCombinedLifeSkillBonusPercent(double[] bonuses) {
        if (bonuses == null) return 0.0;
        double total = 0.0;
        for (double bonus : bonuses) {
            if (Double.isNaN(bonus) || Double.isInfinite(bonus) || bonus < 0.0) {
                throw new IllegalArgumentException("life-skill bonus values must be finite and non-negative");
            }
            total += bonus;
        }
        return Math.min(total, MAX_COMBINED_LIFE_SKILL_BONUS_PERCENT);
    }

    /** All boss cosmetics and cyber pets have zero combat power by construction. */
    public int getAttackBonus() { return 0; }
    public int getDefenseBonus() { return 0; }
    public int getHealthBonus() { return 0; }
    public int getCombatDamageBonus() { return 0; }
    public int getCombatCriticalBonus() { return 0; }
    public boolean canAttackTargets() { return false; }
}
