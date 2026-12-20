extends SceneTree

const GameRules = preload("res://scripts/game_rules.gd")
const GameStateScript = preload("res://scripts/game_state.gd")
const RainportScene = preload("res://scenes/rainport_world.tscn")
const PixelCharacterAtlas = preload("res://scripts/pixel_character_atlas.gd")

func _initialize() -> void:
	call_deferred("_run_tests")


func _run_tests() -> void:
	var state_node = GameStateScript.new()
	var atlas_roles: Array = PixelCharacterAtlas.roles()
	assert(atlas_roles.size() == 4, "four distinct character definitions exist")
	var player_frame: Array = PixelCharacterAtlas.get_frame("player", 0.0)
	var player_walk: Array = PixelCharacterAtlas.get_frame("player", 1.0)
	var kai_frame: Array = PixelCharacterAtlas.get_frame("kai", 0.0)
	var auntie_frame: Array = PixelCharacterAtlas.get_frame("auntie", 0.0)
	var doctor_frame: Array = PixelCharacterAtlas.get_frame("doctor", 0.0)
	assert(player_frame.size() >= 16 and player_walk.size() == player_frame.size(), "player has two complete animation frames")
	assert(player_frame != player_walk, "player walk frames are distinct")
	assert(player_frame != kai_frame and kai_frame != auntie_frame and auntie_frame != doctor_frame, "NPC silhouettes are distinct")
	assert(PixelCharacterAtlas.get_frame("unknown").is_empty(), "unknown sprite role safely returns empty")

	state_node.new_game()
	assert(state_node.data["level"] == 1, "new save starts at level 1")
	assert(state_node.data["credits"] == 160, "starting credits")
	assert(state_node.data["case_status"] == "investigating", "case starts open")

	var invalid_clue: Dictionary = state_node.record_evidence("made_up_clue")
	assert(not invalid_clue.get("ok", false), "unknown evidence must be rejected")

	for clue_id in GameRules.EVIDENCE_IDS:
		var clue_result: Dictionary = state_node.record_evidence(clue_id)
		assert(clue_result.get("ok", false), "valid clue should be accepted: " + clue_id)
	assert(state_node.data["case_status"] == "decision", "all three clues unlock the decision")
	var duplicate_result: Dictionary = state_node.record_evidence("relay_log")
	assert(not duplicate_result.get("ok", false), "duplicate evidence must not be recorded")

	var ending_result: Dictionary = state_node.choose_ending("protect_clinic")
	assert(ending_result.get("ok", false), "valid ending should resolve the case")
	assert(state_node.data["ending"] == "protect_clinic", "protect-clinic branch saved")
	assert(state_node.data["flags"]["clinic_safehouse_unlocked"], "clinic safehouse flag set")

	var public_state: Dictionary = GameRules.create_new_state()
	for clue_id in GameRules.EVIDENCE_IDS:
		var next_result: Dictionary = GameRules.add_evidence(public_state, clue_id)
		public_state = next_result["state"]
	var public_ending: Dictionary = GameRules.choose_ending(public_state, "publish_evidence")
	assert(public_ending.get("ok", false), "public evidence ending should resolve")
	assert(public_ending["state"]["flags"]["public_record_seen"], "public record flag set")

	var activity_state: Dictionary = GameRules.create_new_state()
	activity_state["scrap"] = 2
	var repair: Dictionary = GameRules.repair_generator(activity_state)
	assert(repair.get("ok", false), "generator repair needs two scrap")
	assert(repair["state"]["scrap"] == 0, "repair consumes scrap")
	assert(repair["state"]["credits"] == 240, "repair grants 80 credits")
	assert(not GameRules.repair_generator(repair["state"]).get("ok", false), "repair is one-time")

	var fish: Dictionary = GameRules.fish(activity_state, 99)
	assert(fish.get("ok", false), "fishing succeeds with energy")
	assert(fish["catch"] == "moon_scale_fish", "seeded rare catch")
	var soup: Dictionary = GameRules.buy_soup(activity_state)
	assert(soup.get("ok", false), "soup purchase")
	assert(soup["state"]["energy"] == 100, "soup restores energy, capped at 100")

	var saved_state: Dictionary = GameRules.migrate_save({"schema_version": 1, "level": 2})
	assert(saved_state["schema_version"] == 2, "save schema migration")
	assert(saved_state.has("companion"), "migration adds future companion profile")

	var world_script := load("res://scripts/rainport_world.gd") as GDScript
	if world_script == null or not world_script.can_instantiate():
		printerr("RainportWorld script failed to load")
		quit(1)
		return
	var packed_scene := load("res://scenes/rainport_world.tscn") as PackedScene
	assert(packed_scene != null, "Rainport playable scene must load")
	var instance := packed_scene.instantiate()
	if instance == null or instance.get_script() == null:
		printerr("Rainport scene has no valid attached script")
		quit(1)
		return
	get_root().add_child(instance)
	await process_frame
	instance.queue_free()

	assert(state_node.save_game("user://neon_eden_smoke_test.cfg"), "save should succeed")
	var reloaded = GameStateScript.new()
	assert(reloaded.load_game("user://neon_eden_smoke_test.cfg"), "load should succeed")
	assert(reloaded.data["ending"] == "protect_clinic", "ending survives save/load")
	assert(reloaded.data["evidence"].size() == 3, "evidence survives save/load")

	print("NEON EDEN core smoke tests: PASS")
	quit(0)
