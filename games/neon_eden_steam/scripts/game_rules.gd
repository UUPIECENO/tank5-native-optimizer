extends RefCounted
class_name NeonEdenGameRules

const SAVE_SCHEMA_VERSION := 3
const EVIDENCE_IDS := ["relay_log", "cargo_manifest", "clinic_record"]
const MAX_SAFE_SAVE_COUNTER := 9_000_000_000_000_000
const MAX_SAFE_LEVEL := 1_000_000_000

static func create_new_state() -> Dictionary:
	return {
		"schema_version": SAVE_SCHEMA_VERSION,
		"day": 1,
		"minute_of_day": 1290,
		"level": 1,
		"hp": 100,
		"xp": 0,
		"credits": 160,
		"scrap": 0,
		"common_fish": 0,
		"rare_fish": 0,
		"energy": 100,
		"reputation": 0,
		"evidence": [],
		"case_status": "investigating",
		"ending": "",
		"relationships": {
			"kai": 0,
			"doctor_lin": 0,
			"auntie_yu": 0
		},
		"flags": {
			"generator_repaired": false,
			"warm_soup_bought": false,
			"public_record_seen": false,
			"clinic_safehouse_unlocked": false
		},
		"companion": {
			"companion_id": "eden-companion-001",
			"name": "未命名夥伴",
			"affinity": 0,
			"memory_refs": [],
			"skill_cards": [],
			"curiosity_queue": []
		}
	}


static func _is_integer_between(value: Variant, minimum: int, maximum: int) -> bool:
	return typeof(value) == TYPE_INT and int(value) >= minimum and int(value) <= maximum


static func _copy_default(value: Variant) -> Variant:
	if typeof(value) == TYPE_DICTIONARY or typeof(value) == TYPE_ARRAY:
		return value.duplicate(true)
	return value


static func validate_state(source: Dictionary) -> bool:
	if not source.has("schema_version") or not _is_integer_between(
		source["schema_version"], SAVE_SCHEMA_VERSION, SAVE_SCHEMA_VERSION
	):
		return false

	var integer_ranges := {
		"day": [1, MAX_SAFE_SAVE_COUNTER],
		"minute_of_day": [0, 1439],
		"level": [1, MAX_SAFE_LEVEL],
		"hp": [0, 100],
		"credits": [0, MAX_SAFE_SAVE_COUNTER],
		"scrap": [0, MAX_SAFE_SAVE_COUNTER],
		"common_fish": [0, MAX_SAFE_SAVE_COUNTER],
		"rare_fish": [0, MAX_SAFE_SAVE_COUNTER],
		"energy": [0, 100],
		"reputation": [0, MAX_SAFE_SAVE_COUNTER]
	}
	for field in integer_ranges:
		if not source.has(field):
			return false
		var bounds: Array = integer_ranges[field]
		if not _is_integer_between(source[field], int(bounds[0]), int(bounds[1])):
			return false

	if not source.has("xp") or not _is_integer_between(
		source["xp"], 0, xp_required(int(source["level"])) - 1
	):
		return false

	if typeof(source.get("evidence")) != TYPE_ARRAY:
		return false
	var evidence: Array = source["evidence"]
	if evidence.size() > EVIDENCE_IDS.size():
		return false
	var seen_evidence: Dictionary = {}
	for evidence_id in evidence:
		if typeof(evidence_id) != TYPE_STRING or not EVIDENCE_IDS.has(evidence_id):
			return false
		if seen_evidence.has(evidence_id):
			return false
		seen_evidence[evidence_id] = true

	var case_status := String(source.get("case_status", ""))
	var ending: Variant = source.get("ending", null)
	if typeof(ending) != TYPE_STRING:
		return false
	match case_status:
		"investigating":
			if evidence.size() >= EVIDENCE_IDS.size() or ending != "":
				return false
		"decision":
			if evidence.size() != EVIDENCE_IDS.size() or ending != "":
				return false
		"complete":
			if evidence.size() != EVIDENCE_IDS.size():
				return false
			if not ["publish_evidence", "protect_clinic"].has(ending):
				return false
		_:
			return false

	for container_name in ["relationships", "flags", "companion"]:
		if typeof(source.get(container_name)) != TYPE_DICTIONARY:
			return false

	var relationships: Dictionary = source["relationships"]
	for npc_id in relationships:
		if typeof(npc_id) != TYPE_STRING or not _is_integer_between(
			relationships[npc_id], 0, MAX_SAFE_SAVE_COUNTER
		):
			return false

	var flags: Dictionary = source["flags"]
	for flag_name in flags:
		if typeof(flag_name) != TYPE_STRING or typeof(flags[flag_name]) != TYPE_BOOL:
			return false

	var companion: Dictionary = source["companion"]
	if typeof(companion.get("companion_id")) != TYPE_STRING:
		return false
	if typeof(companion.get("name")) != TYPE_STRING:
		return false
	if not _is_integer_between(companion.get("affinity", null), 0, MAX_SAFE_SAVE_COUNTER):
		return false
	for list_name in ["memory_refs", "skill_cards", "curiosity_queue"]:
		if typeof(companion.get(list_name)) != TYPE_ARRAY:
			return false
	return true


static func xp_required(level: int) -> int:
	return 80 + max(1, level) * 40


static func _add_counter(state: Dictionary, field: String, amount: int) -> int:
	var current: int = int(state.get(field, 0))
	var increment: int = max(0, amount)
	var updated: int = min(MAX_SAFE_SAVE_COUNTER, current + increment)
	state[field] = updated
	return updated - current


static func _award_xp(state: Dictionary, amount: int) -> int:
	var level: int = int(state.get("level", 1))
	var starting_xp: int = int(state.get("xp", 0))
	var xp_gained: int = max(0, amount)
	if level >= MAX_SAFE_LEVEL:
		xp_gained = min(xp_gained, max(0, xp_required(level) - 1 - starting_xp))
	var total_xp: int = starting_xp + xp_gained
	while level < MAX_SAFE_LEVEL:
		var needed: int = xp_required(level)
		if total_xp < needed:
			break
		total_xp -= needed
		level += 1
	# The maximum supported level is a hard cap. Keep remaining XP valid.
	state["level"] = level
	state["xp"] = min(total_xp, xp_required(level) - 1)
	return xp_gained


static func add_evidence(source: Dictionary, evidence_id: String) -> Dictionary:
	if not validate_state(source):
		return {"ok": false, "reason": "invalid_state"}
	if not EVIDENCE_IDS.has(evidence_id):
		return {"ok": false, "reason": "unknown_evidence"}
	if String(source.get("case_status", "investigating")) != "investigating":
		return {"ok": false, "reason": "case_not_open"}
	var state := source.duplicate(true)
	var evidence: Array = state.get("evidence", []).duplicate()
	if evidence.has(evidence_id):
		return {"ok": false, "reason": "already_recorded"}
	evidence.append(evidence_id)
	state["evidence"] = evidence
	var xp_gained: int = _award_xp(state, 25)
	if evidence.size() >= EVIDENCE_IDS.size():
		state["case_status"] = "decision"
	return {"ok": true, "state": state, "xp_gained": xp_gained}


static func choose_ending(source: Dictionary, choice: String) -> Dictionary:
	if not validate_state(source):
		return {"ok": false, "reason": "invalid_state"}
	if String(source.get("case_status", "")) != "decision":
		return {"ok": false, "reason": "evidence_incomplete"}
	if not ["publish_evidence", "protect_clinic"].has(choice):
		return {"ok": false, "reason": "invalid_choice"}
	var state := source.duplicate(true)
	state["case_status"] = "complete"
	state["ending"] = choice
	var relationships: Dictionary = state.get("relationships", {}).duplicate(true)
	var flags: Dictionary = state.get("flags", {}).duplicate(true)
	var credits_gained: int
	var reputation_gained: int
	var relationship_gained: int
	if choice == "publish_evidence":
		credits_gained = _add_counter(state, "credits", 150)
		reputation_gained = _add_counter(state, "reputation", 3)
		relationship_gained = _add_counter(relationships, "kai", 2)
		flags["public_record_seen"] = true
	else:
		credits_gained = _add_counter(state, "credits", 60)
		reputation_gained = _add_counter(state, "reputation", 2)
		relationship_gained = _add_counter(relationships, "doctor_lin", 3)
		flags["clinic_safehouse_unlocked"] = true
	state["relationships"] = relationships
	state["flags"] = flags
	var xp_gained: int = _award_xp(state, 100)
	return {
		"ok": true,
		"state": state,
		"ending": choice,
		"credits_gained": credits_gained,
		"reputation_gained": reputation_gained,
		"relationship_gained": relationship_gained,
		"xp_gained": xp_gained
	}


static func fish(source: Dictionary, roll: int) -> Dictionary:
	if not validate_state(source):
		return {"ok": false, "reason": "invalid_state"}
	if int(source.get("energy", 0)) < 6:
		return {"ok": false, "reason": "not_enough_energy"}

	var normalized_roll: int = posmod(roll, 100)
	var inventory_field := ""
	var catch_name := ""
	var catch_value := 0
	if normalized_roll < 68:
		inventory_field = "common_fish"
		catch_name = "harbor_fish"
		catch_value = 35
	elif normalized_roll < 94:
		inventory_field = "scrap"
		catch_name = "salvage"
		catch_value = 0
	else:
		inventory_field = "rare_fish"
		catch_name = "moon_scale_fish"
		catch_value = 90
	if int(source.get(inventory_field, 0)) >= MAX_SAFE_SAVE_COUNTER:
		return {"ok": false, "reason": "inventory_full"}

	var state := source.duplicate(true)
	state["energy"] = int(state["energy"]) - 6
	var inventory_added: int = _add_counter(state, inventory_field, 1)
	var xp_gained: int = _award_xp(state, 12)
	return {
		"ok": true,
		"state": state,
		"catch": catch_name,
		"estimated_value": catch_value,
		"inventory_added": inventory_added,
		"xp_gained": xp_gained
	}


static func repair_generator(source: Dictionary) -> Dictionary:
	if not validate_state(source):
		return {"ok": false, "reason": "invalid_state"}
	if bool(source.get("flags", {}).get("generator_repaired", false)):
		return {"ok": false, "reason": "already_repaired"}
	if int(source.get("scrap", 0)) < 2:
		return {"ok": false, "reason": "need_two_scrap"}
	var state := source.duplicate(true)
	state["scrap"] = int(state["scrap"]) - 2
	var credits_gained: int = _add_counter(state, "credits", 80)
	var reputation_gained: int = _add_counter(state, "reputation", 1)
	var flags: Dictionary = state.get("flags", {}).duplicate(true)
	flags["generator_repaired"] = true
	state["flags"] = flags
	var xp_gained: int = _award_xp(state, 40)
	return {
		"ok": true,
		"state": state,
		"credits_gained": credits_gained,
		"reputation_gained": reputation_gained,
		"xp_gained": xp_gained
	}


static func buy_soup(source: Dictionary) -> Dictionary:
	const PRICE := 45
	if not validate_state(source):
		return {"ok": false, "reason": "invalid_state"}
	if int(source.get("credits", 0)) < PRICE:
		return {"ok": false, "reason": "not_enough_credits"}
	var state := source.duplicate(true)
	state["credits"] = int(state["credits"]) - PRICE
	state["energy"] = min(100, int(state.get("energy", 0)) + 30)
	var flags: Dictionary = state.get("flags", {}).duplicate(true)
	flags["warm_soup_bought"] = true
	state["flags"] = flags
	var xp_gained: int = _award_xp(state, 5)
	return {"ok": true, "state": state, "credits_spent": PRICE, "xp_gained": xp_gained}


static func sell_fish(source: Dictionary, rare: bool) -> Dictionary:
	if not validate_state(source):
		return {"ok": false, "reason": "invalid_state"}
	var key := "rare_fish" if rare else "common_fish"
	if int(source.get(key, 0)) <= 0:
		return {"ok": false, "reason": "no_fish"}
	var price := 90 if rare else 35
	if int(source.get("credits", 0)) > MAX_SAFE_SAVE_COUNTER - price:
		return {"ok": false, "reason": "wallet_limit"}
	var state := source.duplicate(true)
	state[key] = int(state[key]) - 1
	var credits_gained: int = _add_counter(state, "credits", price)
	return {"ok": true, "state": state, "credits_gained": credits_gained}


static func migrate_save(source: Dictionary) -> Dictionary:
	var state := source.duplicate(true)
	var raw_version: Variant = state.get("schema_version", 1)
	if typeof(raw_version) != TYPE_INT:
		return state
	var version := int(raw_version)
	if version < 1 or version > SAVE_SCHEMA_VERSION:
		return state
	if version < SAVE_SCHEMA_VERSION:
		var defaults := create_new_state()
		for field in defaults:
			if not state.has(field):
				state[field] = _copy_default(defaults[field])
		for container_name in ["relationships", "flags", "companion"]:
			if typeof(state.get(container_name)) == TYPE_DICTIONARY:
				var merged: Dictionary = state[container_name].duplicate(true)
				var default_values: Dictionary = defaults[container_name]
				for field in default_values:
					if not merged.has(field):
						merged[field] = _copy_default(default_values[field])
				state[container_name] = merged
		state["schema_version"] = SAVE_SCHEMA_VERSION
	return state
