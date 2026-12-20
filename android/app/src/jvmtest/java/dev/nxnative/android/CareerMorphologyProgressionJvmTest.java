package dev.nxnative.android;

import java.util.Arrays;
import java.util.Collections;

/** JVM tests for six-city prosthetic careers, smuggling, Contract Zero and death penalties. */
public final class CareerMorphologyProgressionJvmTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private static void expectIllegalState(Runnable action, String message) {
        try { action.run(); throw new AssertionError(message); }
        catch (IllegalStateException expected) { }
    }
    private static void expectIllegalArgument(Runnable action, String message) {
        try { action.run(); throw new AssertionError(message); }
        catch (IllegalArgumentException expected) { }
    }

    public static void main(String[] args) {
        CareerMorphologyProgression.PlayerCharacter human =
                CareerMorphologyProgression.createCharacter("human-001",
                        CareerMorphologyProgression.City.RAINPORT);
        check(human.getBodyState() == CareerMorphologyProgression.BodyState.PURE_HUMAN_FLESH,
                "new character starts as pure human flesh");
        check(human.isHiddenProfessionEligible(),
                "new character has Contract Zero eligibility");
        check(human.getActiveProfession() == null && human.getLifeSkills().isEmpty(),
                "new character has no profession prosthesis or professional life skills");

        CareerMorphologyProgression.Profession[] all =
                CareerMorphologyProgression.Profession.values();
        check(all.length == 18, "six cities each expose three profession lines");
        for (CareerMorphologyProgression.City city : CareerMorphologyProgression.City.values()) {
            int count = 0;
            for (CareerMorphologyProgression.Profession profession : all) {
                if (profession.getCity() == city) {
                    count++;
                    check(profession.getProsthesis() != null && !profession.getProsthesis().isEmpty(),
                            "every city profession has a signature prosthesis");
                    check(profession.getSkills().split("／").length == 4,
                            "each profession has four signature skills including an ultimate");
                }
            }
            check(count == 3, "each city has exactly three signature profession tracks");
        }

        expectIllegalArgument(() -> CareerMorphologyProgression.acceptContractZero(
                human, CareerMorphologyProgression.EncounterSite.CITY_MENTOR_CLINIC,
                true, "wrong-place", 1L),
                "Contract Zero cannot be accepted at a city clinic");
        expectIllegalState(() -> CareerMorphologyProgression.acceptContractZero(
                human, CareerMorphologyProgression.EncounterSite.ZEROHEART_CORE,
                false, "no-consent", 1L),
                "hidden over-augmentation requires explicit risk consent");

        // Ordinary career at birth city permanently closes hidden profession eligibility.
        CareerMorphologyProgression.completeProfessionTrialAndInstallProsthesis(
                human, CareerMorphologyProgression.Profession.TIDE_BREAKER,
                CareerMorphologyProgression.EncounterSite.CITY_MENTOR_CLINIC,
                "rainport-mentor-trial-01", 1L);
        check(human.getBodyState()
                        == CareerMorphologyProgression.BodyState.PROFESSION_AUGMENTED_HUMAN,
                "career trial installs the profession-specific prosthesis");
        check(human.getActiveProfession()
                        == CareerMorphologyProgression.Profession.TIDE_BREAKER,
                "Tide Breaker becomes the active profession");
        check(human.getLifeSkills().contains(CareerMorphologyProgression.LifeSkill.WATERWAY_NAVIGATION),
                "career installs associated life skills");
        check(!human.isHiddenProfessionEligible(),
                "first career prosthesis permanently closes Contract Zero");
        expectIllegalState(() -> CareerMorphologyProgression.acceptContractZero(
                human, CareerMorphologyProgression.EncounterSite.ZEROHEART_CORE,
                true, "too-late", 2L),
                "already augmented humans cannot accept the hidden profession");

        // Cross-city profession cannot be taken without all four smuggling stages.
        CareerMorphologyProgression.PlayerCharacter smuggler =
                CareerMorphologyProgression.createCharacter("human-002",
                        CareerMorphologyProgression.City.RAINPORT);
        expectIllegalState(() -> CareerMorphologyProgression.completeProfessionTrialAndInstallProsthesis(
                smuggler, CareerMorphologyProgression.Profession.MECHWRIGHT,
                CareerMorphologyProgression.EncounterSite.CITY_MENTOR_CLINIC,
                "skip-border", 1L),
                "cannot transfer to Ironwake without smuggling");
        CareerMorphologyProgression.SmugglingRoute route =
                CareerMorphologyProgression.beginSmugglingRoute(smuggler, "route-iron-01",
                        CareerMorphologyProgression.City.IRONWAKE, 1L);
        expectIllegalState(() -> CareerMorphologyProgression.completeSmugglingStage(
                smuggler, route.getRouteId(),
                CareerMorphologyProgression.SmugglingStage.FALSE_IDENTITY,
                "wrong-order", 2L),
                "smuggling stages cannot be skipped");
        long revision = 2L;
        CareerMorphologyProgression.SmugglingStage[] stages =
                CareerMorphologyProgression.SmugglingStage.values();
        for (CareerMorphologyProgression.SmugglingStage stage : stages) {
            CareerMorphologyProgression.completeSmugglingStage(
                    smuggler, route.getRouteId(), stage, "receipt-" + stage.name(), revision++);
        }
        check(route.isCompleted()
                        && smuggler.getCurrentCity() == CareerMorphologyProgression.City.IRONWAKE,
                "four verified stages complete the route and move the character to the target city");
        CareerMorphologyProgression.completeProfessionTrialAndInstallProsthesis(
                smuggler, CareerMorphologyProgression.Profession.MECHWRIGHT,
                CareerMorphologyProgression.EncounterSite.CITY_MENTOR_CLINIC,
                "iron-mechwright-trial", revision++);
        check(smuggler.getActiveProfession()
                        == CareerMorphologyProgression.Profession.MECHWRIGHT,
                "special target-city trial grants the Ironwake profession");
        check(smuggler.getBodyState()
                        == CareerMorphologyProgression.BodyState.PROFESSION_AUGMENTED_HUMAN,
                "cross-city profession requires the Mechwright prosthesis operation");

        CareerMorphologyProgression.PlayerCharacter ordinaryTraveler =
                CareerMorphologyProgression.createCharacter("human-traveler-01",
                        CareerMorphologyProgression.City.RAINPORT);
        CareerMorphologyProgression.travelToCity(ordinaryTraveler,
                CareerMorphologyProgression.City.IRONWAKE, "verified-travel-only", 1L);
        expectIllegalState(() -> CareerMorphologyProgression.completeProfessionTrialAndInstallProsthesis(
                ordinaryTraveler, CareerMorphologyProgression.Profession.MECHWRIGHT,
                CareerMorphologyProgression.EncounterSite.CITY_MENTOR_CLINIC,
                "travel-is-not-smuggling", 2L),
                "ordinary travel does not satisfy the cross-city profession smuggling requirement");
        final long tooLateContractRevision = revision + 1L;
        expectIllegalState(() -> CareerMorphologyProgression.acceptContractZero(
                smuggler, CareerMorphologyProgression.EncounterSite.ZEROHEART_CORE,
                true, "no-return-to-pure-flesh", tooLateContractRevision),
                "replacing a prosthesis never restores hidden-class eligibility");

        // Pure human can accept Contract Zero only at ZEROHEART core.
        CareerMorphologyProgression.PlayerCharacter glitched =
                CareerMorphologyProgression.createCharacter("human-003",
                        CareerMorphologyProgression.City.NULLSIGNAL);
        CareerMorphologyProgression.acceptContractZero(glitched,
                CareerMorphologyProgression.EncounterSite.ZEROHEART_CORE,
                true, "contract-zero-consent", 1L);
        check(glitched.getBodyState()
                        == CareerMorphologyProgression.BodyState.GLITCHED_OVERMODIFIED_HUMAN,
                "Contract Zero transforms the pure human into an overmodified human, not a robot");
        check(glitched.isContractZeroAccepted() && !glitched.isHiddenProfessionEligible(),
                "hidden profession remains permanently installed");
        check(glitched.getHiddenTrees().size() == 3,
                "three unique hidden skill trees unlock");
        check(glitched.getInstalledForbiddenModules() == 4
                        && glitched.getPsychosisLoad() == 36,
                "hidden profession begins with excessive body modifications and elevated instability");
        check(glitched.getPsychosisStage()
                        == CareerMorphologyProgression.PsychosisStage.SENSORY_DRIFT,
                "starting neural load has visible sensory drift");

        // The profession is strong, but repeated overdrive can trigger a controlled breakdown.
        check(glitched.getOverdriveCombatBonusPercent() >= 18,
                "overmodified body provides a major combat surge");
        long next = 2L;
        CareerMorphologyProgression.OverdriveResult burst1 =
                CareerMorphologyProgression.activateOverdrive(glitched,
                        CareerMorphologyProgression.OverdriveIntensity.LIMIT_BREAK, next++);
        CareerMorphologyProgression.OverdriveResult burst2 =
                CareerMorphologyProgression.activateOverdrive(glitched,
                        CareerMorphologyProgression.OverdriveIntensity.LIMIT_BREAK, next++);
        check(burst2.getStageAfter()
                        == CareerMorphologyProgression.PsychosisStage.CRITICAL
                        || burst2.isBreakdownTriggered(),
                "limit-break pushes the hidden profession toward critical psychosis");
        CareerMorphologyProgression.OverdriveResult burst3 =
                CareerMorphologyProgression.activateOverdrive(glitched,
                        CareerMorphologyProgression.OverdriveIntensity.LIMIT_BREAK, next++);
        if (!burst3.isBreakdownTriggered()) {
            CareerMorphologyProgression.OverdriveResult burst4 =
                    CareerMorphologyProgression.activateOverdrive(glitched,
                            CareerMorphologyProgression.OverdriveIntensity.LIMIT_BREAK, next++);
            check(burst4.isBreakdownTriggered(),
                    "continued limit-break eventually triggers breakdown");
        } else {
            check(burst3.getForcedBreakdownSeconds() == 12,
                    "breakdown has a bounded twelve-second forced response");
        }
        check(glitched.isInBreakdown() && glitched.getNeuralScars() > 0,
                "breakdown adds a neural scar and recovery window");
        check(glitched.getPsychosisLoad()
                        >= CareerMorphologyProgression.PsychosisStage.FRACTURE.getMin(),
                "breakdown never resets neural load to perfectly calm");
        CareerMorphologyProgression.groundAtSafehouse(glitched, "grounding-01", next++);
        CareerMorphologyProgression.tickBreakdown(glitched, 20, next++);
        check(!glitched.isInBreakdown(),
                "grounding and elapsed recovery end temporary breakdown");

        // Treatment is gameplay/story only and limited to Ashenwake / Glassgarden.
        final long wrongClinicRevision = next + 1L;
        expectIllegalArgument(() -> CareerMorphologyProgression.treatNeuralScar(
                glitched, CareerMorphologyProgression.City.RAINPORT,
                "wrong-clinic", wrongClinicRevision),
                "ordinary clinics cannot treat hidden-class neural scars");
        CareerMorphologyProgression.travelToCity(glitched,
                CareerMorphologyProgression.City.ASHENWAKE,
                "verified-travel-to-neural-clinic", next++);
        boolean treated = CareerMorphologyProgression.treatNeuralScar(
                glitched, CareerMorphologyProgression.City.ASHENWAKE,
                "earned-clinic-treatment", next++);
        check(treated && glitched.getNeuralScars() == 0,
                "neural scar can be treated through gameplay, not payment");

        CareerMorphologyProgression.allocateHiddenSkillNode(glitched,
                CareerMorphologyProgression.HiddenSkillTree.NEURAL_RAMPAGE, next++);
        CareerMorphologyProgression.addHiddenResonance(glitched, 75, next++);

        // Normal profession death never drops equipment or CRED.
        CareerMorphologyProgression.PlayerCharacter ordinary =
                CareerMorphologyProgression.createCharacter("human-004",
                        CareerMorphologyProgression.City.IRONWAKE);
        CareerMorphologyProgression.completeProfessionTrialAndInstallProsthesis(
                ordinary, CareerMorphologyProgression.Profession.MECHWRIGHT,
                CareerMorphologyProgression.EncounterSite.CITY_MENTOR_CLINIC,
                "ordinary-trial", 1L);
        CareerMorphologyProgression.DeathPenaltyRecord ordinaryDeath =
                CareerMorphologyProgression.applyVerifiedDeath(ordinary, "death-ordinary-01",
                        Arrays.asList("weapon", "body", "arm"), null, 2L);
        check(ordinaryDeath.getDroppedEquippedSlotId() == null
                        && ordinaryDeath.getDroppedItemLifetimeSeconds() == 0,
                "ordinary profession death never drops gear");
        check(ordinaryDeath.getCredLost() == 0L
                        && ordinaryDeath.getRespawnFatigueSeconds() == 30,
                "ordinary death preserves CRED and applies only a short recovery penalty");

        // Hidden profession death drops at most one server-selected equipped item.
        CareerMorphologyProgression.DeathPenaltyRecord glitchedDeath =
                CareerMorphologyProgression.applyVerifiedDeath(glitched, "death-glitched-01",
                        Arrays.asList("weapon", "body", "arm", "leg"), "body", next++);
        check("body".equals(glitchedDeath.getDroppedEquippedSlotId())
                        && glitchedDeath.getDroppedItemLifetimeSeconds() == 180,
                "hidden profession death drops one eligible equipped item for 180 seconds");
        check(glitchedDeath.getCombatLevelAfter() == 1
                        && glitchedDeath.getHiddenRankAfter() == 1
                        && glitchedDeath.getAllocatedNodesAfter() == 0
                        && glitchedDeath.getResonanceAfter() == 0
                        && glitchedDeath.getOverdriveAfter() == 0,
                "hidden death resets combat progression, allocated nodes, resonance and overdrive");
        check(glitched.getNeuralScars() == 1,
                "hidden death adds one persistent neural scar");
        check(glitched.isContractZeroAccepted()
                        && glitched.getBodyState()
                        == CareerMorphologyProgression.BodyState.GLITCHED_OVERMODIFIED_HUMAN,
                "death does not remove the hidden profession or reverse its body modifications");
        CareerMorphologyProgression.DeathPenaltyRecord replay =
                CareerMorphologyProgression.applyVerifiedDeath(glitched, "death-glitched-01",
                        Arrays.asList("weapon", "body", "arm", "leg"), "body", next++);
        check(replay == glitchedDeath,
                "same death event cannot duplicate an item drop or progression reset");
        final long invalidDeathRevision = next + 1L;
        expectIllegalArgument(() -> CareerMorphologyProgression.applyVerifiedDeath(
                glitched, "death-glitched-02", Arrays.asList("weapon", "arm"),
                "inventory", invalidDeathRevision),
                "backpack or storage item can never be supplied as a death drop slot");
        CareerMorphologyProgression.applyVerifiedDeath(glitched, "death-glitched-03",
                Collections.<String>emptyList(), null, next++);
        check(glitched.getNeuralScars() == 2,
                "a death with no eligible equipped items still applies progression and scar penalties without inventing a drop");

        // No ordinary prosthesis can be removed to regain hidden-class eligibility.
        check(!human.isHiddenProfessionEligible()
                        && !smuggler.isHiddenProfessionEligible()
                        && !glitched.isHiddenProfessionEligible(),
                "career prosthesis and Contract Zero eligibility are irreversible");

        System.out.println("ok");
    }
}
