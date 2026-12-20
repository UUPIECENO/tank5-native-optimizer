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
        check(!rebuilding.canEnterRefireScrapyard(true),
                "marked boss challenger cannot use sanctuary to escape");

        EclipseJunctionWorldState alive = rebuilding.withAuthoritativeSnapshot(
                "cycle-001", EclipseJunctionWorldState.BossPhase.ALIVE, 2L);
        check(alive.isRefireScrapyardSafe(), "scrapyard remains safe while boss is alive");
        check(!BossChallengeRules.mayAttackInEclipseJunction(
                "player-a", "player-b",
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                alive, false, 100L), "players cannot attack each other in sanctuary");
        check(BossChallengeRules.mayAttackInEclipseJunction(
                "player-a", "player-b",
                EclipseJunctionWorldState.Zone.BOSS_CORE,
                EclipseJunctionWorldState.Zone.BOSS_CORE,
                alive, false, 100L), "open central city is PvP outside sanctuary");

        BossChallengeRules.Challenge challenge = BossChallengeRules.Challenge.start("cycle-001");
        challenge = challenge.recordBossDamage("first-attacker", alive.getBossPhase());
        check("first-attacker".equals(challenge.getFirstAttackerId()), "first boss attacker recorded");
        challenge = challenge.recordBossDamage("assist-attacker", alive.getBossPhase());
        check(challenge.isMarked("first-attacker", 200L), "initiator is marked");
        check(challenge.isMarked("assist-attacker", 200L), "other boss attackers are marked");
        check(!challenge.isMarked("bystander", 200L), "bystanders are not marked");
        check(!BossChallengeRules.mayEnterSanctuary(alive, true),
                "marked boss attackers cannot enter sanctuary");
        check(BossChallengeRules.mayEnterSanctuary(alive, false),
                "unmarked players can use the only sanctuary");

        EclipseJunctionWorldState defeated = alive.withAuthoritativeSnapshot(
                "cycle-001", EclipseJunctionWorldState.BossPhase.DEFEATED, 3L);
        check(!defeated.isRefireScrapyardSafe(), "scrapyard becomes PvP after boss is defeated");
        check(BossChallengeRules.mayAttackInEclipseJunction(
                "player-a", "player-b",
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                EclipseJunctionWorldState.Zone.REFIRE_SCRAPYARD,
                defeated, false, 300L), "scrapyard becomes PvP after boss defeat");

        challenge = challenge.closeAfterBossDefeat(1_000L);
        check(challenge.isMarkedDuringPostBossWindow("first-attacker", 2_000L),
                "provoker remains huntable during post-boss loot window");
        check(!challenge.isMarkedDuringPostBossWindow(
                "first-attacker", 1_000L + BossChallengeRules.POST_BOSS_HUNT_WINDOW_MS + 1L),
                "provoker mark expires after public hunt window");

        BossRewardDefinition weapon = new BossRewardDefinition(
                "zeroheart-chaos-blade",
                "零心・裂界長刃",
                BossRewardDefinition.RewardType.PROFESSION_WEAPON_APPEARANCE,
                BossRewardDefinition.Profession.CHAOS_WRAITH,
                BossRewardDefinition.LifeSkill.CRAFTING,
                2.0,
                true,
                true);
        check(weapon.hasGlowingAppearance(), "ultra-rare glowing cosmetic supported");
        check(weapon.getAttackBonus() == 0, "cosmetic must not increase attack");
        check(weapon.getDefenseBonus() == 0, "cosmetic must not increase defense");
        check(weapon.getHealthBonus() == 0, "cosmetic must not increase health");
        check(weapon.getCombatDamageBonus() == 0, "cosmetic must not increase combat damage");
        check(!weapon.canAttackTargets(), "cyber pet / cosmetic cannot attack");
        check(weapon.getLifeSkillBonusPercent() == 2.0, "life skill modifier available");

        expectIllegalArgument(() -> new BossRewardDefinition(
                "over-cap", "invalid", BossRewardDefinition.RewardType.CYBER_PET,
                null, BossRewardDefinition.LifeSkill.GATHERING, 9.0, true, true),
                "life skill bonus is bounded");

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
