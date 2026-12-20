extends Node3D
## NEON EDEN: AFTERLIGHT — MapleStory 2-inspired 3D combat prototype.
## Everything in this scene is generated with GDScript and primitive meshes.
## It is an isolated prototype; the existing Rainport 2D game remains untouched.

const ARENA_LIMIT_X := 10.0
const ARENA_LIMIT_Z := 7.0
const PLAYER_SPEED := 5.2
const ATTACK_RANGE := 3.4
const SKILL_RANGE := 5.2

var _player: Node3D
var _camera: Camera3D
var _hp_bar: ProgressBar
var _mp_bar: ProgressBar
var _status_label: Label
var _enemies: Array[Dictionary] = []
var _effects: Array[Dictionary] = []
var _damage_labels: Array[Dictionary] = []
var _facing := Vector3.FORWARD
var _hp := 100.0
var _mp := 100.0
var _attack_cooldown := 0.0
var _skill_cooldown := 0.0
var _invulnerability_timer := 0.0
var _elapsed := 0.0
var _kills := 0

var _mat_floor: StandardMaterial3D
var _mat_floor_alt: StandardMaterial3D
var _mat_cyan: StandardMaterial3D
var _mat_blue: StandardMaterial3D
var _mat_magenta: StandardMaterial3D
var _mat_orange: StandardMaterial3D
var _mat_dark: StandardMaterial3D
var _mat_white: StandardMaterial3D
var _mat_enemy: StandardMaterial3D
var _mat_enemy_glow: StandardMaterial3D


func _ready() -> void:
	_create_materials()
	_build_environment()
	_build_stage()
	_build_camera()
	_player = _build_player(Vector3(0.0, 0.0, 2.2))
	_spawn_enemy(Vector3(2.7, 0.0, -0.5), "RAIDER")
	_spawn_enemy(Vector3(-3.2, 0.0, -2.7), "SENTRY")
	_build_hud()
	_update_hud()


func _process(delta: float) -> void:
	_elapsed += delta
	_attack_cooldown = maxf(0.0, _attack_cooldown - delta)
	_skill_cooldown = maxf(0.0, _skill_cooldown - delta)
	_invulnerability_timer = maxf(0.0, _invulnerability_timer - delta)
	_update_player(delta)
	_update_enemies(delta)
	_update_effects(delta)
	_update_damage_labels(delta)
	_update_camera(delta)
	_update_hud()


func _unhandled_key_input(event: InputEvent) -> void:
	if not event is InputEventKey:
		return
	var key := event as InputEventKey
	if not key.pressed or key.echo:
		return
	match key.keycode:
		KEY_SPACE:
			_use_basic_attack()
		KEY_Q:
			_use_dodge()
		KEY_1:
			_use_neon_burst()
		KEY_R:
			_reset_encounter()


func _create_materials() -> void:
	_mat_floor = _material(Color("#152338"), 0.28, 0.0)
	_mat_floor_alt = _material(Color("#1b3048"), 0.22, 0.0)
	_mat_cyan = _material(Color("#55f4e7"), 0.25, 2.2)
	_mat_blue = _material(Color("#2587c9"), 0.35, 1.4)
	_mat_magenta = _material(Color("#ff4fa3"), 0.15, 2.0)
	_mat_orange = _material(Color("#ffad55"), 0.12, 1.7)
	_mat_dark = _material(Color("#101725"), 0.55, 0.0)
	_mat_white = _material(Color("#dffbff"), 0.08, 0.65)
	_mat_enemy = _material(Color("#7f526d"), 0.4, 0.0)
	_mat_enemy_glow = _material(Color("#ff6b93"), 0.18, 2.3)


func _material(color: Color, metallic: float, glow: float) -> StandardMaterial3D:
	var result := StandardMaterial3D.new()
	result.albedo_color = color
	result.metallic = metallic
	result.roughness = 0.38
	if glow > 0.0:
		result.emission_enabled = true
		result.emission = color
		result.emission_energy_multiplier = glow
	return result


func _build_environment() -> void:
	var world := WorldEnvironment.new()
	var environment := Environment.new()
	environment.background_mode = Environment.BG_COLOR
	environment.background_color = Color("#080e1c")
	environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	environment.ambient_light_color = Color("#6685a6")
	environment.ambient_light_energy = 0.72
	environment.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	world.environment = environment
	add_child(world)

	var key_light := DirectionalLight3D.new()
	key_light.rotation_degrees = Vector3(-54.0, -28.0, 0.0)
	key_light.light_color = Color("#b5d9ff")
	key_light.light_energy = 1.25
	key_light.shadow_enabled = true
	add_child(key_light)

	_add_point_light(Vector3(0.0, 4.5, 0.0), Color("#37d8ff"), 2.2, 12.0)
	_add_point_light(Vector3(-7.0, 3.0, -5.5), Color("#ed4caa"), 2.0, 9.0)
	_add_point_light(Vector3(7.0, 3.0, -5.5), Color("#ff9c4d"), 2.0, 9.0)


func _add_point_light(at: Vector3, tint: Color, power: float, radius: float) -> void:
	var lamp := OmniLight3D.new()
	lamp.position = at
	lamp.light_color = tint
	lamp.light_energy = power
	lamp.omni_range = radius
	add_child(lamp)


func _build_stage() -> void:
	_add_box(self, Vector3(24.0, 0.5, 18.0), Vector3(0.0, -0.28, 0.0), _mat_dark, "ArenaBase")

	for row in range(9):
		for column in range(12):
			var x := -10.5 + float(column) * 1.9
			var z := -7.4 + float(row) * 1.85
			var tile_material := _mat_floor_alt if (row + column) % 3 == 0 else _mat_floor
			_add_box(self, Vector3(1.82, 0.09, 1.77), Vector3(x, 0.015, z), tile_material,
				"FloorTile_%02d_%02d" % [row, column])

	for x_edge in [-11.0, 11.0]:
		_add_box(self, Vector3(0.12, 0.16, 15.8), Vector3(x_edge, 0.14, 0.0), _mat_cyan, "ArenaEdge")
	for z_edge in [-8.2, 8.2]:
		_add_box(self, Vector3(22.0, 0.16, 0.12), Vector3(0.0, 0.14, z_edge), _mat_cyan, "ArenaEdge")

	for index in range(11):
		var x_line := -9.5 + float(index) * 1.9
		_add_box(self, Vector3(0.025, 0.012, 14.0), Vector3(x_line, 0.073, 0.0), _mat_blue, "GridLine")
	for index in range(8):
		var z_line := -6.5 + float(index) * 1.85
		_add_box(self, Vector3(21.0, 0.012, 0.025), Vector3(0.0, 0.074, z_line), _mat_blue, "GridLine")

	# Backstreet skyline: chunky silhouettes, lit windows and rooftop antennas.
	for building_index in range(5):
		var x_building := -9.0 + float(building_index) * 4.5
		var height := 3.2 + float((building_index * 7) % 4) * 0.65
		_add_box(self, Vector3(3.4, height, 1.8),
			Vector3(x_building, height * 0.5 - 0.1, -9.4), _mat_dark, "BackstreetTower")
		for floor_index in range(3):
			for window_index in range(2):
				var window_x := x_building - 0.75 + float(window_index) * 1.45
				var window_y := 0.55 + float(floor_index) * 0.85
				var window_mat := _mat_magenta if (building_index + floor_index + window_index) % 3 == 0 else _mat_cyan
				_add_box(self, Vector3(0.42, 0.24, 0.045),
					Vector3(window_x, window_y, -8.45), window_mat, "TowerWindow")
		_add_box(self, Vector3(0.08, 0.9, 0.08),
			Vector3(x_building + 0.9, height + 0.35, -9.4), _mat_orange, "RoofAntenna")

	# Side props give the arena a readable 3D scale.
	for side in [-1.0, 1.0]:
		for index in range(3):
			var z_prop := -4.0 + float(index) * 3.6
			var x_prop := side * 9.0
			_add_box(self, Vector3(1.0, 1.25, 1.0), Vector3(x_prop, 0.62, z_prop),
				_mat_dark, "StreetCrate")
			_add_box(self, Vector3(0.82, 0.09, 0.82), Vector3(x_prop, 1.28, z_prop),
				_mat_blue, "CrateLight")


func _build_camera() -> void:
	_camera = Camera3D.new()
	_camera.name = "IsometricCombatCamera"
	_camera.projection = Camera3D.PROJECTION_PERSPECTIVE
	_camera.fov = 38.0
	_camera.position = Vector3(10.5, 13.5, 15.5)
	add_child(_camera)
	_camera.look_at(Vector3(0.0, 0.7, 0.0), Vector3.UP)
	_camera.make_current()


func _build_player(at: Vector3) -> Node3D:
	var actor := Node3D.new()
	actor.name = "Player"
	actor.position = at
	add_child(actor)

	var model := Node3D.new()
	model.name = "PlayerModel"
	actor.add_child(model)
	_build_humanoid_model(model, _mat_blue, _mat_cyan, _mat_dark, true)

	var name_tag := _make_name_tag("RUNNER // LV. 01", Color("#9cfbf3"))
	name_tag.position = Vector3(0.0, 2.35, 0.0)
	actor.add_child(name_tag)
	return actor


func _build_humanoid_model(parent: Node3D, primary: Material, glow: Material,
		dark: Material, with_blade: bool) -> void:
	_add_capsule(parent, 0.31, 0.83, Vector3(0.0, 1.03, 0.0), primary, "ArmoredCoat")
	_add_sphere(parent, 0.265, Vector3(0.0, 1.72, -0.015), _mat_white, "Face")
	_add_box(parent, Vector3(0.56, 0.20, 0.46), Vector3(0.0, 1.92, 0.04), dark, "HairHelmet")
	_add_box(parent, Vector3(0.42, 0.10, 0.08), Vector3(0.0, 1.69, -0.25), glow, "Visor")
	_add_box(parent, Vector3(0.50, 0.19, 0.18), Vector3(0.0, 1.24, -0.22), glow, "ChestCore")
	_add_box(parent, Vector3(0.25, 0.24, 0.35), Vector3(-0.37, 1.28, 0.0), dark, "LeftShoulder")
	_add_box(parent, Vector3(0.25, 0.24, 0.35), Vector3(0.37, 1.28, 0.0), dark, "RightShoulder")
	_add_box(parent, Vector3(0.17, 0.62, 0.18), Vector3(-0.43, 0.83, 0.0), primary, "LeftArm")
	_add_box(parent, Vector3(0.17, 0.62, 0.18), Vector3(0.43, 0.83, 0.0), primary, "RightArm")
	_add_box(parent, Vector3(0.21, 0.62, 0.24), Vector3(-0.18, 0.38, 0.0), dark, "LeftLeg")
	_add_box(parent, Vector3(0.21, 0.62, 0.24), Vector3(0.18, 0.38, 0.0), dark, "RightLeg")
	_add_box(parent, Vector3(0.28, 0.16, 0.42), Vector3(-0.18, 0.10, -0.04), glow, "LeftBoot")
	_add_box(parent, Vector3(0.28, 0.16, 0.42), Vector3(0.18, 0.10, -0.04), glow, "RightBoot")
	_add_box(parent, Vector3(0.14, 0.52, 0.12), Vector3(0.0, 1.13, 0.30), dark, "Backpack")
	_add_box(parent, Vector3(0.10, 0.30, 0.10), Vector3(0.0, 1.50, 0.32), glow, "BackpackLight")
	if with_blade:
		_add_box(parent, Vector3(0.11, 0.95, 0.13), Vector3(0.68, 0.92, -0.04), _mat_white, "EnergyBlade")
		_add_box(parent, Vector3(0.17, 0.22, 0.18), Vector3(0.68, 0.44, -0.04), _mat_orange, "BladeGrip")


func _spawn_enemy(at: Vector3, enemy_name: String) -> void:
	var body := Node3D.new()
	body.name = enemy_name
	body.position = at
	add_child(body)

	_add_box(body, Vector3(0.88, 0.67, 1.12), Vector3(0.0, 0.88, 0.0), _mat_enemy, "RobotChassis")
	_add_box(body, Vector3(0.62, 0.48, 0.58), Vector3(0.0, 1.38, -0.18), _mat_dark, "RobotHead")
	_add_box(body, Vector3(0.48, 0.12, 0.10), Vector3(0.0, 1.40, -0.49), _mat_enemy_glow, "RobotEye")
	_add_box(body, Vector3(0.34, 0.24, 0.30), Vector3(0.0, 0.92, -0.61), _mat_enemy_glow, "PowerCore")
	for side in [-1.0, 1.0]:
		_add_box(body, Vector3(0.20, 0.70, 0.20), Vector3(side * 0.53, 0.78, 0.0), _mat_enemy, "RobotArm")
		_add_box(body, Vector3(0.26, 0.22, 0.36), Vector3(side * 0.20, 0.30, 0.04), _mat_dark, "RobotFoot")
		_add_box(body, Vector3(0.08, 0.36, 0.08), Vector3(side * 0.29, 1.79, -0.12), _mat_enemy_glow, "RobotAntenna")

	var tag := _make_name_tag(enemy_name + " // 70 HP", Color("#ff9ab9"))
	tag.position = Vector3(0.0, 2.25, 0.0)
	body.add_child(tag)

	_enemies.append({
		"body": body,
		"hp": 70.0,
		"max_hp": 70.0,
		"attack_timer": 0.8,
		"name": enemy_name,
		"dead": false
	})


func _make_name_tag(label_text: String, tint: Color) -> Label3D:
	var tag := Label3D.new()
	tag.text = label_text
	tag.font_size = 38
	tag.pixel_size = 0.006
	tag.modulate = tint
	tag.outline_size = 8
	tag.outline_modulate = Color("#07101c")
	tag.billboard = BaseMaterial3D.BILLBOARD_ENABLED
	return tag


func _update_player(delta: float) -> void:
	var movement := Vector3.ZERO
	if Input.is_key_pressed(KEY_A) or Input.is_key_pressed(KEY_LEFT):
		movement.x -= 1.0
	if Input.is_key_pressed(KEY_D) or Input.is_key_pressed(KEY_RIGHT):
		movement.x += 1.0
	if Input.is_key_pressed(KEY_W) or Input.is_key_pressed(KEY_UP):
		movement.z -= 1.0
	if Input.is_key_pressed(KEY_S) or Input.is_key_pressed(KEY_DOWN):
		movement.z += 1.0
	if movement.length_squared() > 0.001:
		movement = movement.normalized()
		_facing = movement
		_player.position += movement * PLAYER_SPEED * delta
		_player.position.x = clampf(_player.position.x, -ARENA_LIMIT_X, ARENA_LIMIT_X)
		_player.position.z = clampf(_player.position.z, -ARENA_LIMIT_Z, ARENA_LIMIT_Z)
		_player.rotation.y = atan2(_facing.x, -_facing.z)


func _update_enemies(delta: float) -> void:
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		var body: Node3D = enemy["body"]
		var to_player := _player.position - body.position
		to_player.y = 0.0
		var distance := to_player.length()
		enemy["attack_timer"] = maxf(0.0, float(enemy["attack_timer"]) - delta)
		if distance > 1.55:
			body.position += to_player.normalized() * 1.25 * delta
			body.rotation.y = atan2(to_player.x, -to_player.z)
		elif float(enemy["attack_timer"]) <= 0.0:
			enemy["attack_timer"] = 1.35
			if _invulnerability_timer <= 0.0:
				_hp = maxf(0.0, _hp - 7.0)
				_spawn_ring(_player.position, 0.82, Color("#ff638c"), 0.26)
				if _hp <= 0.0:
					_show_status("SYSTEM DOWN  //  PRESS R TO REBOOT")
		_enemies[index] = enemy


func _use_basic_attack() -> void:
	if _attack_cooldown > 0.0:
		return
	_attack_cooldown = 0.34
	var attack_center := _player.position + _facing * 1.15
	_spawn_ring(attack_center, 1.55, Color("#7bfaf0"), 0.24)
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		var body: Node3D = enemy["body"]
		var offset := body.position - _player.position
		var distance := offset.length()
		var facing_dot := _facing.dot(offset.normalized()) if distance > 0.01 else 1.0
		if distance <= ATTACK_RANGE and facing_dot > -0.25:
			_damage_enemy(index, 16.0)


func _use_dodge() -> void:
	if _invulnerability_timer > 0.05:
		return
	_player.position += _facing * 2.45
	_player.position.x = clampf(_player.position.x, -ARENA_LIMIT_X, ARENA_LIMIT_X)
	_player.position.z = clampf(_player.position.z, -ARENA_LIMIT_Z, ARENA_LIMIT_Z)
	_invulnerability_timer = 0.62
	_spawn_ring(_player.position, 1.15, Color("#71c9ff"), 0.30)


func _use_neon_burst() -> void:
	if _skill_cooldown > 0.0 or _mp < 20.0:
		return
	_skill_cooldown = 5.0
	_mp -= 20.0
	_spawn_ring(_player.position, 4.2, Color("#ff60ca"), 0.48)
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		var body: Node3D = enemy["body"]
		if body.position.distance_to(_player.position) <= SKILL_RANGE:
			_damage_enemy(index, 32.0)
	_show_status("NEON BURST  //  32 DMG IN AREA")


func _damage_enemy(index: int, amount: float) -> void:
	var enemy: Dictionary = _enemies[index]
	if bool(enemy["dead"]):
		return
	enemy["hp"] = maxf(0.0, float(enemy["hp"]) - amount)
	var body: Node3D = enemy["body"]
	_spawn_damage_text(body.position + Vector3(0.0, 2.35, 0.0), "-" + str(int(amount)))
	var name_tag := body.get_node_or_null("Label3D") as Label3D
	if name_tag != null:
		name_tag.text = str(enemy["name"]) + " // " + str(int(enemy["hp"])) + " HP"
	if float(enemy["hp"]) <= 0.0:
		enemy["dead"] = true
		body.queue_free()
		_kills += 1
		_show_status("TARGET ELIMINATED  //  %d / 2" % _kills)
	_enemies[index] = enemy


func _reset_encounter() -> void:
	for enemy in _enemies:
		var body: Node3D = enemy["body"]
		if is_instance_valid(body):
			body.queue_free()
	_enemies.clear()
	_hp = 100.0
	_mp = 100.0
	_kills = 0
	_player.position = Vector3(0.0, 0.0, 2.2)
	_facing = Vector3.FORWARD
	_spawn_enemy(Vector3(2.7, 0.0, -0.5), "RAIDER")
	_spawn_enemy(Vector3(-3.2, 0.0, -2.7), "SENTRY")
	_show_status("ENCOUNTER RESET")


func _spawn_ring(at: Vector3, radius: float, tint: Color, duration: float) -> void:
	var ring := MeshInstance3D.new()
	var torus := TorusMesh.new()
	torus.inner_radius = maxf(0.05, radius - 0.085)
	torus.outer_radius = radius
	ring.mesh = torus
	ring.material_override = _material(tint, 0.1, 2.6)
	ring.position = Vector3(at.x, 0.10, at.z)
	ring.scale = Vector3.ONE * 0.35
	add_child(ring)
	_effects.append({"node": ring, "age": 0.0, "duration": duration})


func _spawn_damage_text(at: Vector3, value: String) -> void:
	var label := Label3D.new()
	label.text = value
	label.font_size = 64
	label.pixel_size = 0.009
	label.modulate = Color("#fff1a8")
	label.outline_size = 10
	label.outline_modulate = Color("#29152b")
	label.billboard = BaseMaterial3D.BILLBOARD_ENABLED
	label.position = at
	add_child(label)
	_damage_labels.append({"node": label, "age": 0.0})


func _update_effects(delta: float) -> void:
	for index in range(_effects.size() - 1, -1, -1):
		var effect: Dictionary = _effects[index]
		var node: Node3D = effect["node"]
		effect["age"] = float(effect["age"]) + delta
		var progress := clampf(float(effect["age"]) / float(effect["duration"]), 0.0, 1.0)
		node.scale = Vector3.ONE * lerpf(0.35, 1.65, progress)
		if progress >= 1.0:
			node.queue_free()
			_effects.remove_at(index)
		else:
			_effects[index] = effect


func _update_damage_labels(delta: float) -> void:
	for index in range(_damage_labels.size() - 1, -1, -1):
		var entry: Dictionary = _damage_labels[index]
		var label: Label3D = entry["node"]
		entry["age"] = float(entry["age"]) + delta
		label.position.y += delta * 1.15
		if float(entry["age"]) >= 0.75:
			label.queue_free()
			_damage_labels.remove_at(index)
		else:
			_damage_labels[index] = entry


func _update_camera(delta: float) -> void:
	if _player == null:
		return
	var focus := _player.position + Vector3(0.0, 0.65, 0.0)
	var desired := focus + Vector3(10.5, 13.5, 15.5)
	_camera.position = _camera.position.lerp(desired, 1.0 - exp(-delta * 3.2))
	_camera.look_at(focus, Vector3.UP)


func _build_hud() -> void:
	var layer := CanvasLayer.new()
	layer.name = "CombatHUD"
	add_child(layer)

	var panel := Panel.new()
	panel.position = Vector2(18.0, 16.0)
	panel.size = Vector2(340.0, 112.0)
	var panel_style := StyleBoxFlat.new()
	panel_style.bg_color = Color(0.025, 0.055, 0.095, 0.92)
	panel_style.border_color = Color("#2f9fb8")
	panel_style.set_border_width_all(2)
	panel_style.set_corner_radius_all(8)
	panel.add_theme_stylebox_override("panel", panel_style)
	layer.add_child(panel)

	var title := _ui_label("NEON EDEN  /  COMBAT TEST", 17, Color("#aafdf4"))
	title.position = Vector2(14.0, 7.0)
	panel.add_child(title)

	_hp_bar = ProgressBar.new()
	_hp_bar.position = Vector2(14.0, 38.0)
	_hp_bar.size = Vector2(205.0, 17.0)
	_hp_bar.max_value = 100.0
	_hp_bar.show_percentage = false
	_hp_bar.add_theme_stylebox_override("fill", _bar_style(Color("#ff557a")))
	panel.add_child(_hp_bar)
	var hp_caption := _ui_label("HP", 14, Color("#ffd6e0"))
	hp_caption.position = Vector2(229.0, 37.0)
	panel.add_child(hp_caption)

	_mp_bar = ProgressBar.new()
	_mp_bar.position = Vector2(14.0, 64.0)
	_mp_bar.size = Vector2(205.0, 17.0)
	_mp_bar.max_value = 100.0
	_mp_bar.show_percentage = false
	_mp_bar.add_theme_stylebox_override("fill", _bar_style(Color("#46c9f2")))
	panel.add_child(_mp_bar)
	var mp_caption := _ui_label("MP", 14, Color("#c5f2ff"))
	mp_caption.position = Vector2(229.0, 63.0)
	panel.add_child(mp_caption)

	_status_label = _ui_label("TWO HOSTILES DETECTED", 13, Color("#f2fbff"))
	_status_label.position = Vector2(14.0, 88.0)
	_status_label.size = Vector2(310.0, 18.0)
	panel.add_child(_status_label)

	var controls := _ui_label("WASD MOVE     SPACE ATTACK     Q DODGE     1 NEON BURST     R RESET",
		15, Color("#d7faff"))
	controls.position = Vector2(18.0, 324.0)
	controls.size = Vector2(610.0, 24.0)
	layer.add_child(controls)

	var mode_label := _ui_label("3D ISOMETRIC  //  LIVE COMBAT", 14, Color("#ffb2d7"))
	mode_label.position = Vector2(412.0, 20.0)
	mode_label.size = Vector2(210.0, 22.0)
	layer.add_child(mode_label)


func _ui_label(value: String, size: int, tint: Color) -> Label:
	var label := Label.new()
	label.text = value
	label.add_theme_font_size_override("font_size", size)
	label.add_theme_color_override("font_color", tint)
	label.add_theme_color_override("font_shadow_color", Color("#050a12"))
	label.add_theme_constant_override("shadow_offset_x", 1)
	label.add_theme_constant_override("shadow_offset_y", 2)
	return label


func _bar_style(fill_color: Color) -> StyleBoxFlat:
	var style := StyleBoxFlat.new()
	style.bg_color = Color("#18263b")
	style.set_corner_radius_all(4)
	style.content_margin_left = 2.0
	style.content_margin_right = 2.0
	style.content_margin_top = 2.0
	style.content_margin_bottom = 2.0
	var fill := StyleBoxFlat.new()
	fill.bg_color = fill_color
	fill.set_corner_radius_all(3)
	return fill


func _update_hud() -> void:
	if _hp_bar == null:
		return
	_hp_bar.value = _hp
	_mp_bar.value = _mp
	if _skill_cooldown > 0.0:
		_status_label.text = "NEON BURST  //  %.1f s COOLDOWN  //  KILLS %d/2" % [_skill_cooldown, _kills]
	elif _invulnerability_timer > 0.0:
		_status_label.text = "DODGE FRAME  //  %.1f s  //  KILLS %d/2" % [_invulnerability_timer, _kills]
	elif _hp <= 0.0:
		_status_label.text = "SYSTEM DOWN  //  PRESS R TO REBOOT"
	elif _kills >= 2:
		_status_label.text = "ARENA CLEAR  //  PRESS R FOR REMATCH"
	else:
		_status_label.text = "HOSTILES %d  //  KILLS %d/2" % [2 - _kills, _kills]


func _show_status(message: String) -> void:
	if _status_label != null:
		_status_label.text = message


func _add_box(parent: Node3D, dimensions: Vector3, at: Vector3,
		material: Material, node_name: String) -> MeshInstance3D:
	var mesh := BoxMesh.new()
	mesh.size = dimensions
	var instance := MeshInstance3D.new()
	instance.name = node_name
	instance.mesh = mesh
	instance.material_override = material
	instance.position = at
	parent.add_child(instance)
	return instance


func _add_sphere(parent: Node3D, radius: float, at: Vector3,
		material: Material, node_name: String) -> MeshInstance3D:
	var mesh := SphereMesh.new()
	mesh.radius = radius
	mesh.height = radius * 2.0
	mesh.radial_segments = 12
	mesh.rings = 8
	var instance := MeshInstance3D.new()
	instance.name = node_name
	instance.mesh = mesh
	instance.material_override = material
	instance.position = at
	parent.add_child(instance)
	return instance


func _add_capsule(parent: Node3D, radius: float, height: float, at: Vector3,
		material: Material, node_name: String) -> MeshInstance3D:
	var mesh := CapsuleMesh.new()
	mesh.radius = radius
	mesh.height = height
	mesh.radial_segments = 12
	mesh.rings = 6
	var instance := MeshInstance3D.new()
	instance.name = node_name
	instance.mesh = mesh
	instance.material_override = material
	instance.position = at
	parent.add_child(instance)
	return instance
