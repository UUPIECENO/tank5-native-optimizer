extends SceneTree

const GameRules = preload("res://scripts/game_rules.gd")
const GameStateScript = preload("res://scripts/game_state.gd")
const RainportScene = preload("res://scenes/rainport_world.tscn")
const PixelCharacterAtlas = preload("res://scripts/pixel_character_atlas.gd")
const DualGridTerrain = preload("res://scripts/dual_grid_terrain.gd")
const ProceduralNormalMap = preload("res://scripts/procedural_normal_map.gd")
const StackedPixelSprite = preload("res://scripts/stacked_pixel_sprite.gd")
const WorldDepthSort = preload("res://scripts/world_depth_sort.gd")

func _initialize() -> void:
	call_deferred("_run_tests")


func _run_tests() -> void:
	print("SMOKE_TEST_START")
	var timeout_timer := create_timer(90.0)
	timeout_timer.timeout.connect(func():
		printerr("SMOKE_TEST_TIMEOUT")
		quit(2)
	)
	var state_node = GameStateScript.new()
	var atlas_roles: Array = PixelCharacterAtlas.roles()
	assert(atlas_roles.size() == 4, "four distinct character definitions exist")
	var player_frame: Array = PixelCharacterAtlas.get_frame("player", 0.0)
	var player_walk: Array = PixelCharacterAtlas.get_frame("player", 1.0)
	var kai_frame: Array = PixelCharacterAtlas.get_frame("kai", 0.0)
	var auntie_frame: Array = PixelCharacterAtlas.get_frame("auntie", 0.0)
	var doctor_frame: Array = PixelCharacterAtlas.get_frame("doctor", 0.0)
	assert(player_frame.size() == 96 and player_walk.size() == 96,
		"player sprite uses a 24x48 adult-proportion matrix")
	assert(String(player_frame[0]).length() == 48, "character pixel atlas uses 24-pixel width")
	assert(player_frame != player_walk, "player walk frames are distinct")
	assert(PixelCharacterAtlas.get_frame("player", 2.0) != player_walk,
		"multi-frame movement cycle contains another pose")
	assert(player_frame != kai_frame and kai_frame != auntie_frame and auntie_frame != doctor_frame,
		"NPC silhouettes are distinct")
	assert(PixelCharacterAtlas.get_frame("unknown").is_empty(), "unknown sprite role safely returns empty")
	var sprite_palette := {
		"O": Color("#0B0E17"), "H": Color("#151B2B"), "h": Color("#232D42"),
		"S": Color("#FFB800"), "s": Color("#151B2B"), "e": Color("#0B0E17"),
		"N": Color("#232D42"), "C": Color("#0D3B4C"), "c": Color("#0B0E17"),
		"T": Color("#00F0FF"), "t": Color("#00F0FF"), "P": Color("#151B2B"),
		"p": Color("#0B0E17"), "B": Color("#0B0E17"), "b": Color("#232D42"),
		"M": Color("#00F0FF"), "m": Color("#0D3B4C"), "A": Color("#FFB800"),
		"a": Color("#2A153D"), "V": Color("#2A153D"), "v": Color("#151B2B")
	}
	var locked_palette: Array[Color] = [
		Color("#0B0E17"), Color("#151B2B"), Color("#232D42"), Color("#0D3B4C"),
		Color("#2A153D"), Color("#00F0FF"), Color("#FF0055"), Color("#FFB800")
	]
	for pixel_color in sprite_palette.values():
		assert(locked_palette.has(pixel_color), "generated character pixels must obey palette lock")
	var character_texture := PixelCharacterAtlas.build_texture("player", 0.0, sprite_palette)
	assert(character_texture != null and character_texture.get_width() == 48
		and character_texture.get_height() == 96, "24x48 high-density character texture builds")

	var dual_grid_atlas := DualGridTerrain.build_atlas(8)
	assert(dual_grid_atlas.get_width() == 32 and dual_grid_atlas.get_height() == 64,
		"dual-grid atlas contains 16 variants for two terrain surfaces")
	assert(DualGridTerrain.all_masks().size() == 16, "dual-grid has all 16 edge masks")
	assert(DualGridTerrain.pattern_for_neighbors(0, 1, 0, 0, 0) == DualGridTerrain.NORTH,
		"north transition maps to north bit")
	assert(DualGridTerrain.pattern_for_neighbors(0, 1, 1, 1, 1) == 15,
		"all four terrain edges can transition together")
	assert(DualGridTerrain.terrain_type_at(12, 2) == 1, "deterministic puddle region is wet")
	assert(DualGridTerrain.terrain_type_at(0, 0) == 0, "street outside puddles is dry")

	var flat_heights := PackedFloat32Array()
	flat_heights.resize(9)
	var flat_normals := ProceduralNormalMap.build_normal_map(flat_heights, 3, 3)
	var flat_center: Color = flat_normals.get_pixel(1, 1)
	assert(absf(flat_center.r - 0.5) < 0.02 and absf(flat_center.g - 0.5) < 0.02
		and flat_center.b > 0.98, "flat height field produces an upright normal")
	var slope_heights := PackedFloat32Array([0.0, 1.0, 2.0, 0.0, 1.0, 2.0, 0.0, 1.0, 2.0])
	var slope_normals := ProceduralNormalMap.build_normal_map(slope_heights, 3, 3)
	assert(slope_normals.get_pixel(1, 1).r < 0.5, "normal map encodes a positive X slope")
	var water_texture := ProceduralNormalMap.build_water_canvas_texture(24, 8)
	assert(water_texture.diffuse_texture != null and water_texture.normal_texture != null,
		"wet surface CanvasTexture has albedo and generated normal map")

	var rotated_rows := StackedPixelSprite.rotate_rows(["AB", "CD"], 1)
	assert(rotated_rows == ["CA", "DB"], "stacked sprite supports quarter-turn rotation")
	assert(StackedPixelSprite.slice_offsets(3).size() == 3, "stacked sprite generates depth slices")
	var depth_items: Array = [
		{"id": "front", "sort_y": 12.0, "sort_x": 1.0},
		{"id": "back", "sort_y": 4.0, "sort_x": 1.0}
	]
	var sorted_items := WorldDepthSort.sort_by_pivot(depth_items)
	assert(String(sorted_items[0]["id"]) == "back", "Y-sort draws back objects before front objects")

	state_node.new_game()
	assert(state_node.data["level"] == 1, "new save starts at level 1")
	assert(int(state_node.data["hp"]) == 100, "new save starts with full player HP")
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
	assert(saved_state["schema_version"] == 3, "save schema migration")
	assert(int(saved_state["hp"]) == 100, "legacy save migration adds player HP")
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
	var rainport_hud_layer := instance.find_child("RainportHUDLayer", true, false) as CanvasLayer
	assert(rainport_hud_layer != null, "Rainport uses a dedicated high-resolution HUD CanvasLayer")
	assert(rainport_hud_layer.layer == 20, "Rainport HUD stays above world rendering")
	print("SMOKE_RAINPORT_HIGH_RES_HUD_PASS")
	print("SMOKE_RAINPORT_READY")
	instance.queue_free()
	print("SMOKE_RAINPORT_RELEASED")

	# Lightweight smoke test: verify the isolated combat scene resource and 2D root.
	# Runtime _ready(), drawing and PNG capture are verified by the separate Xvfb capture step.
	var combat_packed := load("res://prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn") as PackedScene
	assert(combat_packed != null, "2D isometric combat lab scene must load")
	var combat_instance := combat_packed.instantiate() as Node2D
	assert(combat_instance != null, "combat lab must use a Node2D root")
	get_root().add_child(combat_instance)
	await process_frame
	var combat_status: Dictionary = combat_instance.call("get_demo_status")
	assert(String(combat_status["renderer"]) == "2D", "combat lab must use pure 2D rendering")
	assert(String(combat_status["projection"]) == "isometric_pseudo_3d",
		"combat lab must use isometric pseudo-3D projection")
	assert(int(combat_status["stack_layers"]) >= 3, "combat lab uses sprite stacking")
	assert(int(combat_status["active_enemies"]) == 2, "combat lab initializes both enemy archetypes")
	assert(Array(combat_status["combat_features"]).has("telegraph")
		and Array(combat_status["combat_features"]).has("precision_dodge")
		and Array(combat_status["combat_features"]).has("berserk"),
		"combat lab contains telegraphs, precision dodge and cyberpsychosis")
	combat_instance.queue_free()
	await process_frame

	# Standalone procedural Rainport main-street scene: 2D art and effects are built in _ready().
	var street_packed := load("res://prototypes/rainport_street_lab/rainport_street_lab.tscn") as PackedScene
	assert(street_packed != null, "Rainport main street art lab scene must load")
	var street_instance := street_packed.instantiate() as Node2D
	assert(street_instance != null, "Rainport street lab must be a Node2D scene")
	get_root().add_child(street_instance)
	for frame_index in range(6):
		await process_frame
	var street_status: Dictionary = street_instance.call("get_demo_status")
	assert(String(street_status["renderer"]) == "2D", "Rainport street lab is pure 2D")
	assert(String(street_status["projection"]) == "isometric_2_to_1", "Rainport street uses 2:1 isometric projection")
	assert(Vector2i(street_status["tile_size"]) == Vector2i(64, 32), "street paving uses 64x32 isometric tiles")
	assert(int(street_status["weather_layers"]) == 3, "three parallax rain particle layers are present")
	assert(int(street_status["npc_count"]) == 2 and bool(street_status["player_present"]), "player and two NPCs are present")
	assert(bool(street_status["hot_soup_stall"]) and bool(street_status["data_terminal"]), "street includes soup stall and data terminal")
	assert(String(street_status["puddle_noise"]) == "FastNoiseLite" and bool(street_status["reflection_shader"]), "noise puddle mask and reflection shader are created")
	assert(bool(street_status["world_environment_glow"]), "WorldEnvironment glow is configured")
	assert(bool(street_status["canvas_modulate"]), "Rainport has deep-blue CanvasModulate lighting")
	assert(int(street_status["point_light_count"]) >= 6, "warm and neon PointLight2D sources illuminate the street")
	assert(bool(street_status["three_face_buildings"]), "foreground buildings expose three distinct light planes")
	assert(bool(street_status["dynamic_character_scarf"]), "player and courier have animated scarf accessories")
	assert(bool(street_status["contact_shadows"]), "all actors have contact shadows")
	assert(bool(street_status["rain_splash_rings"]), "rain impact rings animate on the road surface")
	street_instance.queue_free()
	await process_frame
	print("SMOKE_RAINPORT_STREET_LAB_PASS")

	assert(state_node.save_game("user://neon_eden_smoke_test.cfg"), "save should succeed")
	var reloaded = GameStateScript.new()
	assert(reloaded.load_game("user://neon_eden_smoke_test.cfg"), "load should succeed")
	assert(reloaded.data["ending"] == "protect_clinic", "ending survives save/load")
	assert(reloaded.data["evidence"].size() == 3, "evidence survives save/load")

	print("SMOKE_TEST_PASS")
	print("NEON EDEN core smoke tests: PASS")
	quit(0)
