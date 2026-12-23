extends SceneTree

const GameRules = preload("res://scripts/game_rules.gd")
const GameStateScript = preload("res://scripts/game_state.gd")


func _initialize() -> void:
	call_deferred("_run")


func _run() -> void:
	print("NEON_EDEN_RULE_PROPERTIES_START")
	_test_evidence_and_endings()
	_test_fishing_distribution_and_boundaries()
	_test_generator_transaction()
	_test_soup_and_sales()
	_test_save_migration()
	_test_save_validation()
	_test_time_advance()
	_test_economy_safety_limits()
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


func _assert_invalid_save_variant(source: Dictionary, field: String, value: Variant,
		message: String) -> void:
	var invalid: Dictionary = source.duplicate(true)
	invalid[field] = value
	assert(not GameRules.validate_state(invalid), message)


func _test_save_validation() -> void:
	var valid: Dictionary = GameRules.create_new_state()
	assert(GameRules.validate_state(valid), "a new game state must satisfy the save contract")

	_assert_invalid_save_variant(valid, "day", 0, "day zero is invalid")
	_assert_invalid_save_variant(valid, "minute_of_day", 1440,
		"minute_of_day must be within one 24-hour day")
	_assert_invalid_save_variant(valid, "level", 0, "player level must be positive")
	_assert_invalid_save_variant(valid, "hp", 101, "HP cannot exceed its documented maximum")
	_assert_invalid_save_variant(valid, "xp", GameRules.xp_required(1),
		"unspent XP must remain below the current level threshold")
	_assert_invalid_save_variant(valid, "credits", -1, "CRED cannot be negative")
	_assert_invalid_save_variant(valid, "energy", -1, "energy cannot be negative")
	_assert_invalid_save_variant(valid, "energy", 101, "energy cannot exceed 100")
	_assert_invalid_save_variant(valid, "schema_version", GameRules.SAVE_SCHEMA_VERSION + 1,
		"future unsupported save schemas must be rejected")

	var duplicate_evidence: Dictionary = valid.duplicate(true)
	duplicate_evidence["evidence"] = ["relay_log", "relay_log"]
	assert(not GameRules.validate_state(duplicate_evidence),
		"duplicate evidence IDs invalidate a saved case")
	var forged_evidence: Dictionary = valid.duplicate(true)
	forged_evidence["evidence"] = ["forged_evidence"]
	assert(not GameRules.validate_state(forged_evidence),
		"unknown evidence IDs invalidate a saved case")
	var incomplete_decision: Dictionary = valid.duplicate(true)
	incomplete_decision["case_status"] = "decision"
	assert(not GameRules.validate_state(incomplete_decision),
		"decision state requires all three unique evidence IDs")
	var invalid_relationship: Dictionary = valid.duplicate(true)
	invalid_relationship["relationships"]["kai"] = -1
	assert(not GameRules.validate_state(invalid_relationship),
		"NPC relationship values cannot be negative")
	var invalid_flags: Dictionary = valid.duplicate(true)
	invalid_flags["flags"]["generator_repaired"] = 1
	assert(not GameRules.validate_state(invalid_flags),
		"save flags must remain booleans")
	var invalid_companion: Dictionary = valid.duplicate(true)
	invalid_companion["companion"]["memory_refs"] = "not_an_array"
	assert(not GameRules.validate_state(invalid_companion),
		"companion memory references must remain an array")

	var future_schema: Dictionary = valid.duplicate(true)
	future_schema["schema_version"] = GameRules.SAVE_SCHEMA_VERSION + 1
	var future_migrated: Dictionary = GameRules.migrate_save(future_schema)
	assert(not GameRules.validate_state(future_migrated),
		"migration must not silently downgrade a future schema")

	# A real ConfigFile load must reject corrupt data without replacing the
	# current in-memory state or emitting a successful load.
	var config := ConfigFile.new()
	var corrupted: Dictionary = valid.duplicate(true)
	corrupted["minute_of_day"] = 1440
	config.set_value("save", "state", corrupted)
	var invalid_path := "user://neon_eden_invalid_state_property_test.cfg"
	assert(config.save(invalid_path) == OK, "invalid-save fixture must be written")
	var game_state = GameStateScript.new()
	var before_load: Dictionary = game_state.get_snapshot()
	assert(not game_state.load_game(invalid_path),
		"GameState must reject a malformed save after migration")
	assert(game_state.get_snapshot() == before_load,
		"rejected save must leave live game state unchanged")
	DirAccess.remove_absolute(ProjectSettings.globalize_path(invalid_path))

	# Version-one saves keep their progress while gaining only schema defaults.
	var legacy: Dictionary = valid.duplicate(true)
	legacy["schema_version"] = 1
	legacy.erase("hp")
	legacy.erase("companion")
	legacy.erase("flags")
	legacy["relationships"] = {"kai": 7}
	var migrated_legacy: Dictionary = GameRules.migrate_save(legacy)
	assert(GameRules.validate_state(migrated_legacy),
		"a valid legacy save must migrate to a valid current schema")
	assert(int(migrated_legacy["relationships"]["kai"]) == 7,
		"legacy NPC relationship progress must be preserved")
	assert(migrated_legacy["relationships"].has("doctor_lin")
		and migrated_legacy["relationships"].has("auntie_yu"),
		"missing legacy NPC relationship fields must receive safe defaults")
	assert(migrated_legacy["companion"].has("memory_refs")
		and migrated_legacy["flags"].has("generator_repaired"),
		"legacy nested structures must gain missing schema defaults")
	print("PROPERTY_SAVE_VALIDATION_PASS")


func _test_time_advance() -> void:
	for minutes in [0, 1, 48, 1439, 1440, 1441, 2879, 2880, 9999, 100000]:
		var game_state = GameStateScript.new()
		game_state.data = GameRules.create_new_state()
		game_state.data["day"] = 9
		game_state.data["minute_of_day"] = 1391
		game_state.data["energy"] = minutes % 101

		var expected_day := 9
		var expected_minute: int = 1391 + int(minutes)
		var expected_energy: int = int(game_state.data["energy"])
		while expected_minute >= 1440:
			expected_minute -= 1440
			expected_day += 1
			expected_energy = min(100, expected_energy + 55)

		game_state.advance_time(minutes)
		assert(int(game_state.data["day"]) == expected_day,
			"constant-time rollover must match repeated daily rollover")
		assert(int(game_state.data["minute_of_day"]) == expected_minute,
			"minute remainder must match repeated daily rollover")
		assert(int(game_state.data["energy"]) == expected_energy,
			"daily energy regeneration must match the original rule")
		game_state.free()

	var negative_time = GameStateScript.new()
	negative_time.data = GameRules.create_new_state()
	var negative_before: Dictionary = negative_time.get_snapshot()
	negative_time.advance_time(-500)
	assert(negative_time.get_snapshot() == negative_before,
		"negative time cannot move the clock backwards or alter energy")
	negative_time.free()

	# 1e12 minutes is almost 695 million days. The result must still be
	# calculated in constant time rather than iterating once per day.
	var huge_minutes: int = 1_000_000_000_000
	var huge_state = GameStateScript.new()
	huge_state.data = GameRules.create_new_state()
	huge_state.data["day"] = 7
	huge_state.data["minute_of_day"] = 1290
	huge_state.data["energy"] = 0
	var extra_minutes: int = posmod(huge_minutes, 1440)
	var extra_days := int((huge_minutes - extra_minutes) / 1440)
	var expected_minute: int = 1290 + extra_minutes
	if expected_minute >= 1440:
		expected_minute -= 1440
		extra_days += 1
	huge_state.advance_time(huge_minutes)
	assert(int(huge_state.data["day"]) == 7 + extra_days,
		"huge time jumps must preserve the exact elapsed day count")
	assert(int(huge_state.data["minute_of_day"]) == expected_minute,
		"huge time jumps must preserve the exact minute remainder")
	assert(int(huge_state.data["energy"]) == 100,
		"multiple elapsed days must cap energy at 100")
	huge_state.free()
	print("PROPERTY_TIME_ADVANCE_PASS")


func _test_economy_safety_limits() -> void:
	var ending_source: Dictionary = GameRules.create_new_state()
	for clue_id in GameRules.EVIDENCE_IDS:
		ending_source = GameRules.add_evidence(ending_source, clue_id)["state"]
	ending_source["credits"] = GameRules.MAX_SAFE_SAVE_COUNTER
	ending_source["reputation"] = GameRules.MAX_SAFE_SAVE_COUNTER
	ending_source["relationships"]["kai"] = GameRules.MAX_SAFE_SAVE_COUNTER
	ending_source["xp"] = GameRules.xp_required(1) - 1
	var ending_result: Dictionary = GameRules.choose_ending(ending_source, "publish_evidence")
	assert(bool(ending_result.get("ok", false)), "valid max-counter ending must still complete")
	var ended: Dictionary = ending_result["state"]
	assert(int(ended["credits"]) == GameRules.MAX_SAFE_SAVE_COUNTER,
		"ending credits must saturate at the save-safe counter cap")
	assert(int(ended["reputation"]) == GameRules.MAX_SAFE_SAVE_COUNTER,
		"ending reputation must saturate at the save-safe counter cap")
	assert(int(ended["relationships"]["kai"]) == GameRules.MAX_SAFE_SAVE_COUNTER,
		"relationship reward must saturate at the save-safe counter cap")
	assert(GameRules.validate_state(ended),
		"every successful ending must produce a save-valid state at numeric boundaries")
	assert(int(ending_result["credits_gained"]) == 0
			and int(ending_result["reputation_gained"]) == 0
			and int(ending_result["relationship_gained"]) == 0,
		"ending result metadata must report actual capped gains, not nominal rewards")
	assert(int(ending_result["xp_gained"]) == 100,
		"below maximum level, all ending XP is applied across level-up conversion")

	for test_case in [
		{"roll": 0, "field": "common_fish"},
		{"roll": 68, "field": "scrap"},
		{"roll": 94, "field": "rare_fish"}
	]:
		var fishing_source: Dictionary = GameRules.create_new_state()
		fishing_source["energy"] = 6
		fishing_source[String(test_case["field"])] = GameRules.MAX_SAFE_SAVE_COUNTER
		fishing_source["xp"] = GameRules.xp_required(1) - 1
		var fishing_before: Dictionary = fishing_source.duplicate(true)
		var fishing_result: Dictionary = GameRules.fish(fishing_source, int(test_case["roll"]))
		assert(not bool(fishing_result.get("ok", false))
				and String(fishing_result.get("reason", "")) == "inventory_full",
			"fishing must reject a full target inventory before spending energy")
		assert(fishing_source == fishing_before,
			"fishing at inventory capacity must leave the source unchanged")
		assert(int(fishing_source["energy"]) == 6,
			"rejected full-inventory fishing must not consume energy")
		assert(GameRules.validate_state(fishing_source),
			"full-inventory rejection must preserve a save-valid source")

	var repair_source: Dictionary = GameRules.create_new_state()
	repair_source["scrap"] = 2
	repair_source["credits"] = GameRules.MAX_SAFE_SAVE_COUNTER
	repair_source["reputation"] = GameRules.MAX_SAFE_SAVE_COUNTER
	repair_source["level"] = GameRules.MAX_SAFE_LEVEL
	repair_source["xp"] = GameRules.xp_required(GameRules.MAX_SAFE_LEVEL) - 1
	var repaired: Dictionary = GameRules.repair_generator(repair_source)
	assert(bool(repaired.get("ok", false)), "generator repair at level cap remains valid")
	assert(int(repaired["state"]["level"]) == GameRules.MAX_SAFE_LEVEL,
		"XP must never increase level beyond the supported maximum")
	assert(int(repaired["state"]["xp"]) < GameRules.xp_required(GameRules.MAX_SAFE_LEVEL),
		"XP at level cap must remain under the save-schema threshold")
	assert(GameRules.validate_state(repaired["state"]),
		"max-level generator reward must remain loadable")
	assert(int(repaired["credits_gained"]) == 0
			and int(repaired["reputation_gained"]) == 0
			and int(repaired["xp_gained"]) == 0,
		"generator result reports zero actual gains when all counters/XP are capped")

	var sale_source: Dictionary = GameRules.create_new_state()
	sale_source["credits"] = GameRules.MAX_SAFE_SAVE_COUNTER
	sale_source["common_fish"] = 1
	var sale_before: Dictionary = sale_source.duplicate(true)
	var sale := GameRules.sell_fish(sale_source, false)
	assert(not bool(sale.get("ok", false))
			and String(sale.get("reason", "")) == "wallet_limit",
		"fish sale must reject a full wallet before consuming the fish")
	assert(sale_source == sale_before,
		"wallet-limit rejection must preserve both credits and inventory")
	assert(GameRules.validate_state(sale_source),
		"wallet-limit rejection must preserve a save-valid source")

	var soup_source: Dictionary = GameRules.create_new_state()
	soup_source["energy"] = 0
	soup_source["level"] = GameRules.MAX_SAFE_LEVEL
	soup_source["xp"] = GameRules.xp_required(GameRules.MAX_SAFE_LEVEL) - 1
	var soup := GameRules.buy_soup(soup_source)
	assert(bool(soup.get("ok", false)), "soup purchase at max level remains valid")
	assert(GameRules.validate_state(soup["state"]),
		"XP rewards at the maximum level must not invalidate the save")
	assert(int(soup["xp_gained"]) == 0,
		"maximum-level soup purchase reports zero XP when no XP capacity remains")

	var invalid_source: Dictionary = GameRules.create_new_state()
	invalid_source["credits"] = -1
	var invalid_before: Dictionary = invalid_source.duplicate(true)
	for result in [
		GameRules.add_evidence(invalid_source, "relay_log"),
		GameRules.choose_ending(invalid_source, "publish_evidence"),
		GameRules.fish(invalid_source, 0),
		GameRules.repair_generator(invalid_source),
		GameRules.buy_soup(invalid_source),
		GameRules.sell_fish(invalid_source, false)
	]:
		assert(not bool(result.get("ok", false)),
			"every state mutation entry point must reject invalid source state")
		assert(invalid_source == invalid_before,
			"invalid source state must never be partially changed")

	var day_state = GameStateScript.new()
	day_state.data = GameRules.create_new_state()
	day_state.data["day"] = GameRules.MAX_SAFE_SAVE_COUNTER
	day_state.data["minute_of_day"] = 1439
	day_state.advance_time(1440)
	assert(int(day_state.data["day"]) == GameRules.MAX_SAFE_SAVE_COUNTER,
		"game day must saturate at the validated save counter cap")
	assert(GameRules.validate_state(day_state.get_snapshot()),
		"time advancement at the largest supported day must remain save-valid")
	day_state.free()

	var conversation_state = GameStateScript.new()
	conversation_state.data = GameRules.create_new_state()
	conversation_state.data["relationships"]["kai"] = GameRules.MAX_SAFE_SAVE_COUNTER
	conversation_state.record_conversation("kai", 100)
	assert(int(conversation_state.data["relationships"]["kai"])
			== GameRules.MAX_SAFE_SAVE_COUNTER,
		"NPC conversation affinity must saturate at the save counter cap")
	assert(GameRules.validate_state(conversation_state.get_snapshot()),
		"conversation at the maximum affinity must remain save-valid")
	conversation_state.free()

	var corrupted_state = GameStateScript.new()
	corrupted_state.data = GameRules.create_new_state()
	corrupted_state.data["credits"] = -1
	var corrupted_before: Dictionary = corrupted_state.get_snapshot()
	corrupted_state.record_conversation("kai", 5)
	corrupted_state.advance_time(500)
	assert(not corrupted_state.save_game("user://neon_eden_invalid_save_guard.cfg"),
		"GameState must refuse to save an invalid in-memory state")
	assert(corrupted_state.get_snapshot() == corrupted_before,
		"public GameState mutations must be no-ops on an invalid state")
	assert(not FileAccess.file_exists("user://neon_eden_invalid_save_guard.cfg"),
		"invalid state rejection must happen before writing a file")
	corrupted_state.free()
	print("PROPERTY_ECONOMY_SAFETY_LIMITS_PASS")
