extends RefCounted
class_name NeonEdenGameRules

const SAVE_SCHEMA_VERSION := 3
const EVIDENCE_IDS := ["relay_log", "cargo_manifest", "clinic_record"]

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


static func xp_required(level: int) -> int:
	return 80 + max(1, level) * 40


static func _award_xp(state: Dictionary, amount: int) -> void:
	state["xp"] = int(state.get("xp", 0)) + max(0, amount)
	var level := int(state.get("level", 1))
	var needed := xp_required(level)
	while int(state["xp"]) >= needed:
		state["xp"] = int(state["xp"]) - needed
		level += 1
		needed = xp_required(level)
	state["level"] = level


static func add_evidence(source: Dictionary, evidence_id: String) -> Dictionary:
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
	_award_xp(state, 25)
	if evidence.size() >= EVIDENCE_IDS.size():
		state["case_status"] = "decision"
	return {"ok": true, "state": state, "xp_gained": 25}


static func choose_ending(source: Dictionary, choice: String) -> Dictionary:
	if String(source.get("case_status", "")) != "decision":
		return {"ok": false, "reason": "evidence_incomplete"}
	if not ["publish_evidence", "protect_clinic"].has(choice):
		return {"ok": false, "reason": "invalid_choice"}
	var state := source.duplicate(true)
	state["case_status"] = "complete"
	state["ending"] = choice
	var relationships: Dictionary = state.get("relationships", {}).duplicate(true)
	var flags: Dictionary = state.get("flags", {}).duplicate(true)
	if choice == "publish_evidence":
		state["credits"] = int(state.get("credits", 0)) + 150
		state["reputation"] = int(state.get("reputation", 0)) + 3
		relationships["kai"] = int(relationships.get("kai", 0)) + 2
		flags["public_record_seen"] = true
	else:
		state["credits"] = int(state.get("credits", 0)) + 60
		state["reputation"] = int(state.get("reputation", 0)) + 2
		relationships["doctor_lin"] = int(relationships.get("doctor_lin", 0)) + 3
		flags["clinic_safehouse_unlocked"] = true
	state["relationships"] = relationships
	state["flags"] = flags
	_award_xp(state, 100)
	return {"ok": true, "state": state, "ending": choice}


static func fish(source: Dictionary, roll: int) -> Dictionary:
	if int(source.get("energy", 0)) < 6:
		return {"ok": false, "reason": "not_enough_energy"}
	var state := source.duplicate(true)
	state["energy"] = int(state["energy"]) - 6
	var catch_name := ""
	var catch_value := 0
	var normalized_roll := posmod(roll, 100)
	if normalized_roll < 68:
		state["common_fish"] = int(state.get("common_fish", 0)) + 1
		catch_name = "harbor_fish"
		catch_value = 35
	elif normalized_roll < 94:
		state["scrap"] = int(state.get("scrap", 0)) + 1
		catch_name = "salvage"
		catch_value = 0
	else:
		state["rare_fish"] = int(state.get("rare_fish", 0)) + 1
		catch_name = "moon_scale_fish"
		catch_value = 90
	_award_xp(state, 12)
	return {
		"ok": true,
		"state": state,
		"catch": catch_name,
		"estimated_value": catch_value
	}


static func repair_generator(source: Dictionary) -> Dictionary:
	if bool(source.get("flags", {}).get("generator_repaired", false)):
		return {"ok": false, "reason": "already_repaired"}
	if int(source.get("scrap", 0)) < 2:
		return {"ok": false, "reason": "need_two_scrap"}
	var state := source.duplicate(true)
	state["scrap"] = int(state["scrap"]) - 2
	state["credits"] = int(state.get("credits", 0)) + 80
	state["reputation"] = int(state.get("reputation", 0)) + 1
	var flags: Dictionary = state.get("flags", {}).duplicate(true)
	flags["generator_repaired"] = true
	state["flags"] = flags
	_award_xp(state, 40)
	return {"ok": true, "state": state, "credits_gained": 80}


static func buy_soup(source: Dictionary) -> Dictionary:
	const PRICE := 45
	if int(source.get("credits", 0)) < PRICE:
		return {"ok": false, "reason": "not_enough_credits"}
	var state := source.duplicate(true)
	state["credits"] = int(state["credits"]) - PRICE
	state["energy"] = min(100, int(state.get("energy", 0)) + 30)
	var flags: Dictionary = state.get("flags", {}).duplicate(true)
	flags["warm_soup_bought"] = true
	state["flags"] = flags
	_award_xp(state, 5)
	return {"ok": true, "state": state, "credits_spent": PRICE}


static func sell_fish(source: Dictionary, rare: bool) -> Dictionary:
	var key := "rare_fish" if rare else "common_fish"
	if int(source.get(key, 0)) <= 0:
		return {"ok": false, "reason": "no_fish"}
	var price := 90 if rare else 35
	var state := source.duplicate(true)
	state[key] = int(state[key]) - 1
	state["credits"] = int(state.get("credits", 0)) + price
	return {"ok": true, "state": state, "credits_gained": price}


static func migrate_save(source: Dictionary) -> Dictionary:
	var state := source.duplicate(true)
	var version := int(state.get("schema_version", 1))
	if version < 2:
		if not state.has("companion"):
			state["companion"] = {
				"companion_id": "eden-companion-001",
				"name": "未命名夥伴",
				"affinity": 0,
				"memory_refs": [],
				"skill_cards": [],
				"curiosity_queue": []
			}
		if not state.has("flags"):
			state["flags"] = {}
		state["schema_version"] = 2
	if int(state.get("schema_version", 1)) < 3:
		if not state.has("hp"):
			state["hp"] = 100
		state["schema_version"] = 3
	return state
