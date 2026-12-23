extends Node

signal state_changed(snapshot: Dictionary)

const GameRules = preload("res://scripts/game_rules.gd")
const SAVE_PATH := "user://neon_eden_slot_1.cfg"

var data: Dictionary = GameRules.create_new_state()


func _ready() -> void:
	if not load_game():
		new_game()


func new_game() -> void:
	data = GameRules.create_new_state()
	_emit_changed()


func record_evidence(evidence_id: String) -> Dictionary:
	var result: Dictionary = GameRules.add_evidence(data, evidence_id)
	if not bool(result.get("ok", false)):
		return result
	data = result["state"]
	_advance_time(12)
	_emit_changed()
	return result


func choose_ending(choice: String) -> Dictionary:
	var result: Dictionary = GameRules.choose_ending(data, choice)
	if not bool(result.get("ok", false)):
		return result
	data = result["state"]
	_advance_time(30)
	_emit_changed()
	return result


func go_fishing(seed_value: int) -> Dictionary:
	var result: Dictionary = GameRules.fish(data, seed_value)
	if not bool(result.get("ok", false)):
		return result
	data = result["state"]
	_advance_time(30)
	_emit_changed()
	return result


func repair_generator() -> Dictionary:
	var result: Dictionary = GameRules.repair_generator(data)
	if not bool(result.get("ok", false)):
		return result
	data = result["state"]
	_advance_time(20)
	_emit_changed()
	return result


func buy_soup() -> Dictionary:
	var result: Dictionary = GameRules.buy_soup(data)
	if not bool(result.get("ok", false)):
		return result
	data = result["state"]
	_advance_time(15)
	_emit_changed()
	return result


func sell_fish(rare: bool) -> Dictionary:
	var result: Dictionary = GameRules.sell_fish(data, rare)
	if not bool(result.get("ok", false)):
		return result
	data = result["state"]
	_emit_changed()
	return result


func record_conversation(npc_id: String, affinity_gain: int = 1) -> void:
	if not GameRules.validate_state(data):
		return
	var relationships: Dictionary = data.get("relationships", {}).duplicate(true)
	if not relationships.has(npc_id):
		return
	relationships[npc_id] = min(
		GameRules.MAX_SAFE_SAVE_COUNTER,
		int(relationships[npc_id]) + max(0, affinity_gain)
	)
	data["relationships"] = relationships
	_advance_time(8)
	_emit_changed()


func advance_time(minutes: int) -> void:
	if not GameRules.validate_state(data):
		return
	_advance_time(max(0, minutes))
	_emit_changed()


func _advance_time(minutes: int) -> void:
	var safe_minutes: int = max(0, minutes)
	var remainder: int = posmod(safe_minutes, 1440)
	var elapsed_days := int((safe_minutes - remainder) / 1440)
	var minute_total := int(data.get("minute_of_day", 0)) + remainder
	if minute_total >= 1440:
		minute_total -= 1440
		elapsed_days += 1

	# Energy is capped at 100, so at most two daily +55 regeneration
	# increments can affect the result. Time advancement is O(1), regardless
	# of how many days are skipped.
	var regeneration_days: int = min(elapsed_days, 2)
	data["day"] = min(GameRules.MAX_SAFE_SAVE_COUNTER, int(data.get("day", 1)) + elapsed_days)
	data["minute_of_day"] = minute_total
	data["energy"] = min(100, int(data.get("energy", 0)) + regeneration_days * 55)


func get_clock_text() -> String:
	var minute := int(data.get("minute_of_day", 0))
	var hour_text := str(floori(float(minute) / 60.0)).pad_zeros(2)
	var minute_text := str(minute % 60).pad_zeros(2)
	return "D%02d  %s:%s" % [int(data.get("day", 1)), hour_text, minute_text]


func get_objective_text() -> String:
	match String(data.get("case_status", "investigating")):
		"investigating":
			return "調查雨港監控紀錄中消失的七分鐘（線索 %d/3）" % data.get("evidence", []).size()
		"decision":
			return "證據已齊全：決定如何處理七分鐘紀錄"
		"complete":
			return "第一案已結束：%s" % ("公開證據" if data.get("ending", "") == "publish_evidence" else "保護診所")
	return "尚無目前目標"


func save_game(path: String = SAVE_PATH) -> bool:
	if not GameRules.validate_state(data):
		return false
	var config := ConfigFile.new()
	config.set_value("save", "state", data.duplicate(true))
	return config.save(path) == OK


func load_game(path: String = SAVE_PATH) -> bool:
	var config := ConfigFile.new()
	if config.load(path) != OK:
		return false
	var saved: Variant = config.get_value("save", "state", {})
	if typeof(saved) != TYPE_DICTIONARY:
		return false
	var migrated: Dictionary = GameRules.migrate_save(saved)
	if not GameRules.validate_state(migrated):
		return false
	data = migrated
	_emit_changed()
	return true


func get_snapshot() -> Dictionary:
	return data.duplicate(true)


func _emit_changed() -> void:
	state_changed.emit(get_snapshot())
