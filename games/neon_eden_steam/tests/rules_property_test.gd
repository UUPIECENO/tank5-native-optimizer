extends SceneTree

const GameRules = preload("res://scripts/game_rules.gd")


func _initialize() -> void:
	call_deferred("_run")


func _run() -> void:
	print("NEON_EDEN_RULE_PROPERTIES_START")
	_test_evidence_and_endings()
	_test_fishing_distribution_and_boundaries()
	_test_generator_transaction()
	_test_soup_and_sales()
	_test_save_migration()
	print("NEON_EDEN_RULE_PROPERTIES_PASS")
	quit(0)


func _test_evidence_and_endings() -> void:
	var permutations: Array = [
		["relay_log", "cargo_manifest", "clinic_record"],
		["relay_log", "clinic_record", "cargo_manifest"],
		["cargo_manifest", "relay_log", "clinic_record"],
		["cargo_manifest", "clinic_record", "relay_log"],
		["clinic_record", "relay_log", "cargo_manifest"],
		["clinic_record", "cargo_manifest", "relay_log"]
	]
	for order in permutations:
		var state: Dictionary = GameRules.create_new_state()
		for clue_id in order:
			var before: Dictionary = state.duplicate(true)
			var result: Dictionary = GameRules.add_evidence(state, clue_id)
			assert(state == before, "add_evidence must not mutate its input dictionary")
			assert(bool(result.get("ok", false)), "every valid clue must be accepted once")
			state = result["state"]
			assert(state["evidence"].size() == before["evidence"].size() + 1,
				"one accepted clue adds exactly one evidence ID")
			assert(int(state["xp"]) >= int(before["xp"]) + 25,
				"one accepted clue awards exactly 25 XP before level conversion")
		assert(state["case_status"] == "decision",
			"all three distinct clues unlock the decision in any order")
		assert(state["evidence"].size() == 3,
			"the completed case contains exactly three evidence IDs")
		var duplicate_before: Dictionary = state.duplicate(true)
		var duplicate_result: Dictionary = GameRules.add_evidence(state, order[0])
		assert(not bool(duplicate_result.get("ok", false)),
			"recording the same evidence twice must be rejected")
		assert(state == duplicate_before, "duplicate evidence must not mutate the case")
		var invalid_before: Dictionary = state.duplicate(true)
		var invalid_result: Dictionary = GameRules.add_evidence(state, "forged_evidence")
		assert(not bool(invalid_result.get("ok", false)),
			"unknown evidence IDs must be rejected")
		assert(state == invalid_before, "unknown evidence must not mutate the case")

	var incomplete: Dictionary = GameRules.create_new_state()
	var incomplete_before: Dictionary = incomplete.duplicate(true)
	var blocked_ending: Dictionary = GameRules.choose_ending(incomplete, "protect_clinic")
	assert(not bool(blocked_ending.get("ok", false)),
		"an ending cannot be selected before all evidence is collected")
	assert(incomplete == incomplete_before,
		"an unavailable ending must not mutate the source state")

	var decision_state: Dictionary = GameRules.create_new_state()
	for clue_id in GameRules.EVIDENCE_IDS:
		decision_state = GameRules.add_evidence(decision_state, clue_id)["state"]
	for choice in ["publish_evidence", "protect_clinic"]:
		var before: Dictionary = decision_state.duplicate(true)
		var result: Dictionary = GameRules.choose_ending(decision_state, choice)
		assert(decision_state == before, "choose_ending must not mutate its source")
		assert(bool(result.get("ok", false)), "each documented ending must be selectable")
		var ended: Dictionary = result["state"]
		assert(ended["case_status"] == "complete", "a selected ending closes the case")
		assert(ended["ending"] == choice, "the chosen ending is preserved")
		if choice == "publish_evidence":
			assert(int(ended["credits"]) == int(before["credits"]) + 150,
				"public evidence pays exactly 150 CRED")
			assert(int(ended["reputation"]) == int(before["reputation"]) + 3,
				"public evidence grants exactly three reputation")
			assert(int(ended["relationships"]["kai"]) == int(before["relationships"]["kai"]) + 2,
				"public evidence changes only the documented Kai relationship")
			assert(bool(ended["flags"]["public_record_seen"]),
				"public evidence records its persistent flag")
		else:
			assert(int(ended["credits"]) == int(before["credits"]) + 60,
				"protecting the clinic pays exactly 60 CRED")
			assert(int(ended["reputation"]) == int(before["reputation"]) + 2,
				"protecting the clinic grants exactly two reputation")
			assert(int(ended["relationships"]["doctor_lin"]) == int(before["relationships"]["doctor_lin"]) + 3,
				"protecting the clinic changes the documented doctor relationship")
			assert(bool(ended["flags"]["clinic_safehouse_unlocked"]),
				"protecting the clinic unlocks its safehouse flag")
	var invalid_choice: Dictionary = GameRules.choose_ending(decision_state, "invalid")
	assert(not bool(invalid_choice.get("ok", false)),
		"undocumented ending values must be rejected")
	print("PROPERTY_EVIDENCE_ENDINGS_PASS")


func _test_fishing_distribution_and_boundaries() -> void:
	var counts := {"harbor_fish": 0, "salvage": 0, "moon_scale_fish": 0}
	for roll in range(100):
		var source: Dictionary = GameRules.create_new_state()
		var before: Dictionary = source.duplicate(true)
		var result: Dictionary = GameRules.fish(source, roll)
		assert(source == before, "fishing must not mutate its source state")
		assert(bool(result.get("ok", false)), "fishing succeeds with at least six energy")
		var state: Dictionary = result["state"]
		assert(int(state["energy"]) == int(before["energy"]) - 6,
			"every successful fishing attempt costs exactly six energy")
		assert(int(state["xp"]) == int(before["xp"]) + 12,
			"every successful fishing attempt grants exactly twelve XP")
		var caught := String(result["catch"])
		counts[caught] = int(counts[caught]) + 1
		var total_items := (int(state["common_fish"]) - int(before["common_fish"])) \
			+ (int(state["scrap"]) - int(before["scrap"])) \
			+ (int(state["rare_fish"]) - int(before["rare_fish"]))
		assert(total_items == 1, "each successful fishing attempt yields exactly one result")
	assert(int(counts["harbor_fish"]) == 68,
		"the 0-67 roll interval contains exactly 68 common-fish outcomes")
	assert(int(counts["salvage"]) == 26,
		"the 68-93 roll interval contains exactly 26 salvage outcomes")
	assert(int(counts["moon_scale_fish"]) == 6,
		"the 94-99 roll interval contains exactly six rare-fish outcomes")

	var negative_roll := GameRules.fish(GameRules.create_new_state(), -1)
	assert(String(negative_roll["catch"]) == "moon_scale_fish",
		"negative rolls are normalized into the documented 0-99 interval")
	var exact_energy: Dictionary = GameRules.create_new_state()
	exact_energy["energy"] = 6
	var exact_result: Dictionary = GameRules.fish(exact_energy, 0)
	assert(bool(exact_result.get("ok", false)) and int(exact_result["state"]["energy"]) == 0,
		"six energy is sufficient and is consumed exactly")
	var insufficient: Dictionary = GameRules.create_new_state()
	insufficient["energy"] = 5
	var insufficient_before: Dictionary = insufficient.duplicate(true)
	var blocked := GameRules.fish(insufficient, 0)
	assert(not bool(blocked.get("ok", false)), "five energy is insufficient")
	assert(insufficient == insufficient_before,
		"failed fishing must not consume energy or alter inventory")
	print("PROPERTY_FISHING_PASS")


func _test_generator_transaction() -> void:
	for scrap_count in [0, 1]:
		var insufficient: Dictionary = GameRules.create_new_state()
		insufficient["scrap"] = scrap_count
		var before: Dictionary = insufficient.duplicate(true)
		var failed: Dictionary = GameRules.repair_generator(insufficient)
		assert(not bool(failed.get("ok", false)),
			"generator repair must reject fewer than two scrap")
		assert(insufficient == before, "failed repair must not mutate its source")
	var source: Dictionary = GameRules.create_new_state()
	source["scrap"] = 2
	var before: Dictionary = source.duplicate(true)
	var repaired: Dictionary = GameRules.repair_generator(source)
	assert(source == before, "repair_generator must not mutate its input")
	assert(bool(repaired.get("ok", false)), "two scrap must repair the generator")
	var state: Dictionary = repaired["state"]
	assert(int(state["scrap"]) == 0, "repair consumes exactly two scrap")
	assert(int(state["credits"]) == int(before["credits"]) + 80,
		"repair grants exactly 80 CRED")
	assert(int(state["reputation"]) == int(before["reputation"]) + 1,
		"repair grants exactly one reputation")
	assert(bool(state["flags"]["generator_repaired"]),
		"repair records the one-time completion flag")
	var repeated_before: Dictionary = state.duplicate(true)
	var repeated: Dictionary = GameRules.repair_generator(state)
	assert(not bool(repeated.get("ok", false)), "generator repair is a one-time action")
	assert(state == repeated_before, "repeated repair must not mutate state")
	print("PROPERTY_GENERATOR_PASS")


func _test_soup_and_sales() -> void:
	var poor: Dictionary = GameRules.create_new_state()
	poor["credits"] = 44
	var poor_before: Dictionary = poor.duplicate(true)
	var denied := GameRules.buy_soup(poor)
	assert(not bool(denied.get("ok", false)), "soup purchase must reject 44 CRED")
	assert(poor == poor_before, "a denied purchase must not mutate credits or energy")

	var exact: Dictionary = GameRules.create_new_state()
	exact["credits"] = 45
	exact["energy"] = 80
	var exact_before: Dictionary = exact.duplicate(true)
	var purchase := GameRules.buy_soup(exact)
	assert(exact == exact_before, "buy_soup must not mutate its source state")
	assert(bool(purchase.get("ok", false)), "45 CRED must be enough to buy soup")
	assert(int(purchase["state"]["credits"]) == 0, "soup charges exactly 45 CRED")
	assert(int(purchase["state"]["energy"]) == 100,
		"soup restores energy but never exceeds its cap")
	var full := GameRules.create_new_state()
	full["credits"] = 45
	full["energy"] = 100
	var full_purchase := GameRules.buy_soup(full)
	assert(int(full_purchase["state"]["energy"]) == 100,
		"energy restoration remains capped when the player is already full")

	for rare in [false, true]:
		var source: Dictionary = GameRules.create_new_state()
		var key := "rare_fish" if rare else "common_fish"
		var price := 90 if rare else 35
		source[key] = 2
		var before: Dictionary = source.duplicate(true)
		var sold := GameRules.sell_fish(source, rare)
		assert(source == before, "sell_fish must not mutate its source")
		assert(bool(sold.get("ok", false)), "one available fish can be sold")
		assert(int(sold["state"][key]) == 1,
			"selling removes exactly one fish from the selected inventory")
		assert(int(sold["state"]["credits"]) == int(before["credits"]) + price,
			"selling pays the documented fixed price")
	var empty: Dictionary = GameRules.create_new_state()
	var empty_before: Dictionary = empty.duplicate(true)
	var no_sale := GameRules.sell_fish(empty, false)
	assert(not bool(no_sale.get("ok", false)), "selling without fish must be rejected")
	assert(empty == empty_before, "rejected sale must not mutate the source")
	print("PROPERTY_SHOP_ECONOMY_PASS")


func _test_save_migration() -> void:
	var legacy := {"schema_version": 1, "level": 2, "credits": 99}
	var before: Dictionary = legacy.duplicate(true)
	var migrated: Dictionary = GameRules.migrate_save(legacy)
	assert(legacy == before, "save migration must not mutate the legacy source")
	assert(int(migrated["schema_version"]) == GameRules.SAVE_SCHEMA_VERSION,
		"version-one saves migrate to the current schema")
	assert(int(migrated["hp"]) == 100, "legacy saves receive the documented default HP")
	assert(migrated.has("companion") and migrated.has("flags"),
		"legacy saves receive missing companion and flags structures")
	assert(int(migrated["level"]) == 2 and int(migrated["credits"]) == 99,
		"save migration preserves existing player progress")
	var current := GameRules.create_new_state()
	assert(GameRules.migrate_save(current) == current,
		"migrating a current-schema save is idempotent")
	print("PROPERTY_SAVE_MIGRATION_PASS")
