package dev.nxnative.android;

/** JVM tests for central world boss PvP, dynamic sanctuary and cosmetic reward rules. */
public final class EclipseJunctionWorldRulesJvmTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    public static void main(String[] args) {
        EclipseJunctionWorldState rebuilding = new EclipseJunctionWorldState(
                "cycle-001", EclipseJunctionWorldState.BossPhase.RECONSTITUTING, 1L);
        check(rebuilding.isRefireScrapyardSafe(), "scrapyard safe while boss reconstitutes");
        check(rebuilding.isSafeZone(EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD),
                "only scrapyard is safe during reconstitution");
        check(!rebuilding.isSafeZone(EclipseJunctionWorldState.Zone.UNMOORED_QUARTER),
                "housing district never becomes sanctuary");

        EclipseJunctionWorldState alive = rebuilding.withAuthoritativeSnapshot(
                "cycle-001", EclipseJunctionWorldState.BossPhase.ALIVE, 2L);
        check(alive.isRefireScrapyardSafe(), "scrapyard remains safe while boss is alive");

        BossChallengeRules.Challenge challenge = BossChallengeRules.Challenge.start("cycle-001");
        challenge = challenge.recordBossDamage("first-attacker", alive.getBossPhase());
        check("first-attacker".equals(challenge.getFirstAttackerId()), "first boss attacker recorded");
        challenge = challenge.recordBossDamage("assist-attacker", alive.getBossPhase());
        check(BossChallengeRules.isPublicHuntTarget(challenge, "first-attacker", 200L),
                "initiator is marked for everyone");
        check(BossChallengeRules.isPublicHuntTarget(challenge, "assist-attacker", 200L),
                "players who also damage boss join marked attacker list");
        check(!BossChallengeRules.isPublicHuntTarget(challenge, "bystander", 200L),
                "bystanders are not marked");
        check(!BossChallengeRules.mayEnterSanctuary(
                alive, challenge, "first-attacker", 200L),
                "marked boss attacker cannot use sanctuary to escape");
        check(BossChallengeRules.mayEnterSanctuary(
                alive, challenge, "bystander", 200L),
                "unmarked player can use the only sanctuary");

        check(!BossChallengeRules.mayAttackInEclipseJunction(
                "same-city-hunter", "same-city-bystander", true,
                EclipseJunctionWorldState.Zone.OUTER_STREETS,
                EclipseJunctionWorldState.Zone.OUTER_STREETS,
                alive, challenge, 200L),
                "same-city PvP stays closed for unmarked players");
        check(BossChallengeRules.mayAttackInEclipseJunction(
                "same-city-hunter", "first-attacker", true,
                EclipseJunctionWorldState.Zone.OUTER_STREETS,
                EclipseJunctionWorldState.Zone.OUTER_STREETS,
                alive, challenge, 200L),
                "same-city players can attack the boss initiator");
        check(BossChallengeRules.mayAttackInEclipseJunction(
                "enemy-city-hunter", "bystander", false,
                EclipseJunctionWorldState.Zone.BOSS_CORE,
                EclipseJunctionWorldState.Zone.BOSS_CORE,
                alive, challenge, 200L),
                "enemy-city players can fight outside sanctuary");
        check(!BossChallengeRules.mayAttackInEclipseJunction(
                "hunter", "bystander", false,
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                alive, challenge, 200L),
                "no PvP inside active sanctuary");

        EclipseJunctionWorldState defeated = alive.withAuthoritativeSnapshot(
                "cycle-001", EclipseJunctionWorldState.BossPhase.DEFEATED, 3L);
        check(!defeated.isRefireScrapyardSafe(), "scrapyard becomes PvP after boss is defeated");
        check(BossChallengeRules.mayAttackInEclipseJunction(
                "same-city-a", "same-city-b", true,
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                defeated, challenge, 300L),
                "scrapyard becomes PvP after boss defeat");

        challenge = challenge.closeAfterBossDefeat(1_000L);
        check(BossChallengeRules.isPublicHuntTarget(challenge, "first-attacker", 2_000L),
                "initiator remains publicly huntable during post-boss loot window");
        check(!BossChallengeRules.isPublicHuntTarget(
                challenge, "first-attacker",
                1_000L + BossChallengeRules.POST_BOSS_HUNT_WINDOW_MS + 1L),
                "boss provoker mark expires after loot window");
        challenge = challenge.clearExpired(
                1_000L + BossChallengeRules.POST_BOSS_HUNT_WINDOW_MS + 1L);
        check(challenge.getMarkedProvokerIds().isEmpty(), "expired marks are cleared");

        BossRewardDefinition weapon = new BossRewardDefinition(
                "zeroheart-glitched-blade",
                "零心・神機錯亂者發光長刃",
                BossRewardDefinition.RewardType.PROFESSION_WEAPON_APPEARANCE,
                BossRewardDefinition.Profession.GLITCHED,
                BossRewardDefinition.LifeSkill.CRAFTING,
                2.0,
                true,
                true);
        check(weapon.hasGlowingAppearance(), "ultra-rare glowing cosmetic supported");
        check(weapon.getAttackBonus() == 0, "cosmetic must not increase attack");
        check(weapon.getDefenseBonus() == 0, "cosmetic must not increase defense");
        check(weapon.getHealthBonus() == 0, "cosmetic must not increase health");
        check(weapon.getCombatDamageBonus() == 0, "cosmetic must not increase combat damage");
        check(weapon.getCombatCriticalBonus() == 0, "cosmetic must not increase critical");
        check(!weapon.canAttackTargets(), "cyber pet / cosmetic cannot attack");
        check(weapon.getLifeSkillBonusPercent() == 2.0, "life skill modifier available");
        check(BossRewardDefinition.capCombinedLifeSkillBonusPercent(
                new double[]{2.0, 2.0, 2.0}) == 5.0, "combined life skill bonus is capped");

        BossRewardDefinition pet = new BossRewardDefinition(
                "zeroheart-lumen-pet",
                "零心・流光賽博寵物",
                BossRewardDefinition.RewardType.CYBER_PET,
                null,
                BossRewardDefinition.LifeSkill.GATHERING,
                1.0,
                true,
                true);
        check(!pet.canAttackTargets(), "cyber pet is a life-skill companion, not a combat pet");

        expectIllegalArgument(() -> new BossRewardDefinition(
                "over-cap", "invalid", BossRewardDefinition.RewardType.CYBER_PET,
                null, BossRewardDefinition.LifeSkill.GATHERING, 9.0, true, true),
                "single life skill bonus is bounded");

        try {
            challenge.recordBossDamage("late-attacker", EclipseJunctionWorldState.BossPhase.DEFEATED);
            throw new AssertionError("cannot attack a defeated boss");
        } catch (IllegalStateException expected) {
            // Expected.
        }

        try {
            alive.withAuthoritativeSnapshot(
                    "cycle-001", EclipseJunctionWorldState.BossPhase.ALIVE, 2L);
            throw new AssertionError("stale world revisions must be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("ok");
    }
}
