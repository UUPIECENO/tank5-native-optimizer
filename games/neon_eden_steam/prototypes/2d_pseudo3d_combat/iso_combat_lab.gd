extends Node2D
## NEON EDEN: AFTERLIGHT — 2D pseudo-3D isometric combat lab.
## Pure 2D CanvasItem rendering. No Node3D, 3D meshes, generated images or sprite sheets.
## Visual depth is made from isometric projection, stacked sprites, foot-pivot sorting,
## cut-face scenery, procedural normal-lit materials and drawn telegraphs.

const VIEW := Vector2(640.0, 360.0)

class HighResolutionCombatHUD extends Control:
	var hp_ratio := 1.0
	var energy_ratio := 1.0
	var enemy_labels: Array[Dictionary] = []
	var font: Font

	func _ready() -> void:
		mouse_filter = Control.MOUSE_FILTER_IGNORE
		set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
		font = SystemFont.new()
		font.font_names = PackedStringArray(["Microsoft JhengHei", "Noto Sans CJK TC", "PingFang TC", "Microsoft YaHei", "Arial"])
		font.allow_system_fallback = true

	func set_combat_data(hp_value: float, energy_value: float, labels: Array[Dictionary]) -> void:
		hp_ratio = clampf(hp_value, 0.0, 1.0)
		energy_ratio = clampf(energy_value, 0.0, 1.0)
		enemy_labels = labels.duplicate(true)
		queue_redraw()

	func _draw() -> void:
		# Two hairline meters only: no panels, feed, headings or key strip.
		draw_rect(Rect2(14.0, 14.0, 116.0, 3.0), Color("#0B0E17"))
		draw_rect(Rect2(14.0, 14.0, 116.0 * hp_ratio, 3.0), Color("#FF0055"))
		draw_rect(Rect2(14.0, 21.0, 116.0, 2.0), Color("#0B0E17"))
		draw_rect(Rect2(14.0, 21.0, 116.0 * energy_ratio, 2.0), Color("#00F0FF"))
		for enemy in enemy_labels:
			var center: Vector2 = enemy["screen_pos"]
			var title := String(enemy["title"])
			var width := font.get_string_size(title, HORIZONTAL_ALIGNMENT_LEFT, -1.0, 12).x
			draw_string(font, Vector2(center.x - width * 0.5, center.y - 82.0), title,
				HORIZONTAL_ALIGNMENT_LEFT, -1.0, 12, Color("#00F0FF"))
			var hp_bar := Rect2(center.x - 25.0, center.y - 75.0, 50.0, 3.0)
			draw_rect(hp_bar, Color("#0B0E17"))
			draw_rect(Rect2(hp_bar.position, Vector2(50.0 * float(enemy["hp_ratio"]), 3.0)), Color("#FF0055"))
			var break_bar := Rect2(center.x - 25.0, center.y - 70.0, 50.0, 2.0)
			draw_rect(break_bar, Color("#151B2B"))
			draw_rect(Rect2(break_bar.position, Vector2(50.0 * float(enemy["stagger_ratio"]), 2.0)), Color("#FFB800"))

const ISO_X := 32.0 # 64 px wide isometric diamond tile
const ISO_Y := 16.0 # 32 px tall isometric diamond tile
const PLAYER_SPEED := 3.35
const COMBO_WINDOW := 0.78
const ATTACK_RANGE := 2.25
const SKILL_RANGE := 3.7

# Palette lock: every generated sprite pixel uses one of the eight approved colors.
const PLAYER_PALETTE := {
	"O": Color("#0B0E17"), "H": Color("#151B2B"), "h": Color("#232D42"),
	"S": Color("#FFB800"), "s": Color("#151B2B"), "e": Color("#0B0E17"),
	"N": Color("#232D42"), "C": Color("#0D3B4C"), "c": Color("#0B0E17"),
	"T": Color("#00F0FF"), "t": Color("#00F0FF"), "P": Color("#151B2B"),
	"p": Color("#0B0E17"), "B": Color("#0B0E17"), "b": Color("#232D42"),
	"M": Color("#00F0FF"), "m": Color("#0D3B4C"), "A": Color("#FFB800"),
	"a": Color("#2A153D"), "V": Color("#2A153D"), "v": Color("#151B2B")
}
const ENEMY_PALETTE := {
	".": Color(0, 0, 0, 0),
	"o": Color("#0B0E17"), "r": Color("#2A153D"), "R": Color("#FF0055"),
	"k": Color("#151B2B"), "K": Color("#232D42"), "g": Color("#FF0055"),
	"G": Color("#FF0055"), "m": Color("#FFB800"), "M": Color("#FFB800"),
	"c": Color("#0D3B4C"), "C": Color("#00F0FF"), "w": Color("#00F0FF")
}
const RAIDER_ROWS := [
	".....rrrr.....",
	"...rrRRRRrr...",
	"..rRKKKKKKRr..",
	".rRKKGGGGKKRr.",
	".RRKKGGGGKKRR.",
	"..RRRKKKKRRR..",
	".RRRmmmmmmRRR.",
	".RRmMmmmmMmRR.",
	".RRmmmmmmmmRR.",
	"..RmmR..RmmR..",
	".RRR......RRR.",
	".RR........RR.",
	"rr...........rr"
]
const SENTINEL_ROWS := [
	"....rrrrrr....",
	"..rrRRRRRRrr..",
	".rRKKKKKKKKRr.",
	".RRKGGGGGGKRR.",
	".RRKKKKKKKKRR.",
	"..RRRRKKRRRR..",
	".RRRCCCCCCRRR.",
	".RRCCwwwwCCRRR.",
	".RRCCCCCCCCRR.",
	"..RRC....CRR..",
	".RRR......RRR.",
	"RRR........RRR",
	".............."
]

var _player_pos := Vector2(0.0, 2.4)
var _facing := Vector2(1.0, -0.2)
var _player_textures: Array[Texture2D] = []
var _player_left_textures: Array[Texture2D] = []
var _enemy_textures: Dictionary = {}
var _enemies: Array[Dictionary] = []
var _effects: Array[Dictionary] = []
var _floaters: Array[Dictionary] = []
var _rain: Array[Dictionary] = []
var _hud_overlay: Control

var _hp := 100.0
var _energy := 100.0
var _instability := 16.0
var _combo := 0
var _combo_timer := 0.0
var _attack_cd := 0.0
var _dodge_cd := 0.0
var _invulnerable := 0.0
var _cleave_cd := 0.0
var _pulse_cd := 0.0
var _overclock_time := 0.0
var _berserk_time := 0.0
var _berserk_tick := 0.0
var _kills := 0
var _time := 0.0
var _shake := 0.0
var _message := "敵對單位接近中"
var _message_time := 2.8


func _ready() -> void:
	texture_filter = CanvasItem.TEXTURE_FILTER_NEAREST
	_build_sprite_textures()
	_seed_rain()
	var hud_layer := CanvasLayer.new()
	hud_layer.name = "HighResolutionHUDLayer"
	hud_layer.layer = 20
	add_child(hud_layer)
	var hud := HighResolutionCombatHUD.new()
	hud.name = "HighResolutionCombatHUD"
	hud.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	hud_layer.add_child(hud)
	_hud_overlay = hud
	_spawn_enemy(Vector2(2.0, 2.1), "raider", 72.0, "街區獵犬")
	_enemies[0]["state"] = "windup"
	_enemies[0]["timer"] = 0.92
	_enemies[0]["cooldown"] = 1.5
	_enemies[0]["attack_dir"] = Vector2(-1.0, 0.0)
	_spawn_enemy(Vector2(4.5, -1.8), "sentinel", 116.0, "鎮暴機兵")
	set_process(true)
	queue_redraw()
	_update_high_resolution_hud()


func _update_high_resolution_hud() -> void:
	if _hud_overlay == null:
		return
	var labels: Array[Dictionary] = []
	for enemy in _enemies:
		if bool(enemy["dead"]):
			continue
		labels.append({
			"screen_pos": _iso(Vector2(enemy["pos"])),
			"title": String(enemy["title"]),
			"hp_ratio": float(enemy["hp"]) / maxf(1.0, float(enemy["max_hp"])),
			"stagger_ratio": float(enemy["stagger"]) / 100.0
		})
	_hud_overlay.call("set_combat_data", _hp / 100.0, _energy / 100.0, labels)


func _build_sprite_textures() -> void:
	for frame_index in range(4):
		var texture := PixelCharacterAtlas.build_texture("player", float(frame_index), PLAYER_PALETTE)
		if texture == null:
			continue
		_player_textures.append(texture)
		var left_image := texture.get_image()
		left_image.flip_x()
		_player_left_textures.append(ImageTexture.create_from_image(left_image))
	_enemy_textures["raider"] = _build_humanoid_enemy_texture(false)
	_enemy_textures["sentinel"] = _build_humanoid_enemy_texture(true)


func _pixel_rect(image: Image, x: int, y: int, width: int, height: int, tint: Color) -> void:
	image.fill_rect(Rect2i(x * 2, y * 2, width * 2, height * 2), tint)


func _build_humanoid_enemy_texture(heavy: bool) -> Texture2D:
	var image := Image.create(48, 96, false, Image.FORMAT_RGBA8)
	image.fill(Color(0.0, 0.0, 0.0, 0.0))
	var armor := Color("#232D42") if heavy else Color("#2A153D")
	var shadow := Color("#0B0E17")
	var trim := Color("#FF0055") if heavy else Color("#00F0FF")
	_pixel_rect(image, 7, 0, 10, 10, shadow)
	_pixel_rect(image, 9, 1, 6, 7, armor)
	_pixel_rect(image, 10, 5, 6, 2, trim)
	_pixel_rect(image, 10, 9, 4, 3, Color("#151B2B"))
	_pixel_rect(image, 5, 11, 14, 16, shadow)
	_pixel_rect(image, 7, 12, 10, 13, armor)
	_pixel_rect(image, 9, 14, 6, 7, Color("#151B2B"))
	_pixel_rect(image, 10, 16, 4, 2, trim)
	_pixel_rect(image, 2, 12, 5, 13, shadow)
	_pixel_rect(image, 3, 14, 3, 9, armor)
	_pixel_rect(image, 1, 23, 4, 8, Color("#151B2B"))
	_pixel_rect(image, 17, 12, 5, 13, shadow)
	_pixel_rect(image, 18, 14, 3, 9, armor)
	_pixel_rect(image, 19, 23, 4, 8, Color("#151B2B"))
	_pixel_rect(image, 2, 28, 3, 3, trim)
	_pixel_rect(image, 19, 28, 3, 3, trim)
	_pixel_rect(image, 6, 24, 5, 14, shadow)
	_pixel_rect(image, 7, 25, 3, 12, armor)
	_pixel_rect(image, 13, 24, 5, 14, shadow)
	_pixel_rect(image, 14, 25, 3, 12, Color("#151B2B"))
	_pixel_rect(image, 8, 27, 8, 2, Color("#FFB800") if heavy else trim)
	_pixel_rect(image, 7, 35, 5, 9, shadow)
	_pixel_rect(image, 8, 36, 3, 7, Color("#151B2B"))
	_pixel_rect(image, 13, 35, 5, 9, shadow)
	_pixel_rect(image, 14, 36, 3, 7, armor)
	_pixel_rect(image, 6, 43, 7, 5, shadow)
	_pixel_rect(image, 7, 44, 5, 3, armor)
	_pixel_rect(image, 13, 43, 7, 5, shadow)
	_pixel_rect(image, 14, 44, 5, 3, armor)
	if heavy:
		_pixel_rect(image, 2, 11, 6, 5, Color("#232D42"))
		_pixel_rect(image, 16, 11, 6, 5, Color("#232D42"))
		_pixel_rect(image, 8, 38, 3, 3, Color("#FF0055"))
		_pixel_rect(image, 14, 38, 3, 3, Color("#FF0055"))
	else:
		_pixel_rect(image, 5, 2, 3, 5, Color("#2A153D"))
		_pixel_rect(image, 18, 18, 4, 5, Color("#00F0FF"))
		_pixel_rect(image, 19, 20, 2, 1, Color("#FFB800"))
	return ImageTexture.create_from_image(image)

func _build_sprite_textures() -> void:
	for frame_index in range(4):
		var texture := PixelCharacterAtlas.build_texture(
			"player", float(frame_index), PLAYER_PALETTE
		)
		if texture == null:
			continue
		_player_textures.append(texture)
		var left_image := texture.get_image()
		left_image.flip_x()
		_player_left_textures.append(ImageTexture.create_from_image(left_image))
	_enemy_textures["raider"] = _build_matrix_texture(RAIDER_ROWS, ENEMY_PALETTE, 2)
	_enemy_textures["sentinel"] = _build_matrix_texture(SENTINEL_ROWS, ENEMY_PALETTE, 2)


func _build_matrix_texture(rows: Array, palette: Dictionary, scale_factor: int) -> Texture2D:
	var width := 0
	for row in rows:
		width = maxi(width, String(row).length())
	var image := Image.create(width * scale_factor, rows.size() * scale_factor,
		false, Image.FORMAT_RGBA8)
	image.fill(Color(0, 0, 0, 0))
	for y in range(rows.size()):
		var line := String(rows[y])
		for x in range(line.length()):
			var symbol := line.substr(x, 1)
			if palette.has(symbol) and symbol != ".":
				image.fill_rect(
					Rect2i(x * scale_factor, y * scale_factor, scale_factor, scale_factor),
					palette[symbol]
				)
	return ImageTexture.create_from_image(image)


func _seed_rain() -> void:
	var rng := RandomNumberGenerator.new()
	rng.seed = 49127
	for index in range(90):
		_rain.append({
			"pos": Vector2(rng.randf_range(0.0, VIEW.x), rng.randf_range(0.0, VIEW.y)),
			"speed": rng.randf_range(95.0, 185.0),
			"length": rng.randf_range(3.0, 8.0),
			"alpha": rng.randf_range(0.08, 0.25)
		})


func _spawn_enemy(at: Vector2, kind: String, health: float, title: String) -> void:
	_enemies.append({
		"pos": at,
		"kind": kind,
		"hp": health,
		"max_hp": health,
		"stagger": 0.0,
		"title": title,
		"state": "approach",
		"timer": 0.0,
		"cooldown": 0.9,
		"attack_dir": Vector2.ZERO,
		"flash": 0.0,
		"dead": false
	})


func get_demo_status() -> Dictionary:
	var active := 0
	for enemy in _enemies:
		if not bool(enemy["dead"]):
			active += 1
	return {
		"renderer": "2D",
		"projection": "isometric_pseudo_3d",
		"player_hp": _hp,
		"active_enemies": active,
		"stack_layers": 3,
		"depth_sort": "foot_pivot",
		"tile_size": Vector2i(64, 32),
		"combat_features": ["combo", "dodge", "precision_dodge", "telegraph", "stagger", "overclock", "berserk"]
	}


func _process(delta: float) -> void:
	_time += delta
	_message_time = maxf(0.0, _message_time - delta)
	_attack_cd = maxf(0.0, _attack_cd - delta)
	_combo_timer = maxf(0.0, _combo_timer - delta)
	_dodge_cd = maxf(0.0, _dodge_cd - delta)
	_invulnerable = maxf(0.0, _invulnerable - delta)
	_cleave_cd = maxf(0.0, _cleave_cd - delta)
	_pulse_cd = maxf(0.0, _pulse_cd - delta)
	_shake = maxf(0.0, _shake - delta * 18.0)
	_update_player(delta)
	_update_enemies(delta)
	_update_effects(delta)
	_update_floaters(delta)
	_update_rain(delta)
	_energy = minf(100.0, _energy + delta * 3.2)

	if _overclock_time > 0.0:
		_overclock_time = maxf(0.0, _overclock_time - delta)
		_instability = minf(100.0, _instability + delta * 5.2)
	else:
		_instability = maxf(0.0, _instability - delta * 1.6)

	if _instability >= 100.0 and _berserk_time <= 0.0 and _hp > 0.0:
		_start_berserk()
	if _berserk_time > 0.0:
		_berserk_time = maxf(0.0, _berserk_time - delta)
		_berserk_tick -= delta
		if _berserk_tick <= 0.0:
			_berserk_tick = 0.58
			_berserk_strike()
		if _berserk_time <= 0.0:
			_instability = 58.0
			_hp = maxf(1.0, _hp - 12.0)
			_show_message("神機錯亂結束：系統反噬 -12 HP")
	_update_high_resolution_hud()
	queue_redraw()


func _unhandled_key_input(event: InputEvent) -> void:
	if not event is InputEventKey:
		return
	var key := event as InputEventKey
	if not key.pressed or key.echo:
		return
	match key.keycode:
		KEY_SPACE, KEY_J:
			_basic_attack()
		KEY_Q, KEY_K:
			_dodge()
		KEY_1:
			_neon_cleave()
		KEY_2:
			_pulse_shot()
		KEY_F:
			_activate_overclock()
		KEY_R:
			_reset_encounter()


func _update_player(delta: float) -> void:
	var movement := Vector2.ZERO
	if Input.is_key_pressed(KEY_A) or Input.is_key_pressed(KEY_LEFT):
		movement.x -= 1.0
	if Input.is_key_pressed(KEY_D) or Input.is_key_pressed(KEY_RIGHT):
		movement.x += 1.0
	if Input.is_key_pressed(KEY_W) or Input.is_key_pressed(KEY_UP):
		movement.y -= 1.0
	if Input.is_key_pressed(KEY_S) or Input.is_key_pressed(KEY_DOWN):
		movement.y += 1.0
	if _berserk_time > 0.0:
		movement *= -1.0
	if movement.length_squared() > 0.001 and _hp > 0.0:
		movement = movement.normalized()
		_facing = movement
		var speed := PLAYER_SPEED * (1.22 if _overclock_time > 0.0 else 1.0)
		_player_pos += movement * speed * delta
		_player_pos.x = clampf(_player_pos.x, -5.2, 5.2)
		_player_pos.y = clampf(_player_pos.y, -5.2, 5.2)


func _update_enemies(delta: float) -> void:
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		enemy["flash"] = maxf(0.0, float(enemy["flash"]) - delta)
		enemy["cooldown"] = maxf(0.0, float(enemy["cooldown"]) - delta)
		var position: Vector2 = enemy["pos"]
		var to_player := _player_pos - position
		var distance := to_player.length()
		if distance > 0.01:
			enemy["attack_dir"] = to_player.normalized()
		match String(enemy["state"]):
			"approach":
				if distance > 1.55:
					var speed := 1.42 if String(enemy["kind"]) == "raider" else 0.88
					position += to_player.normalized() * speed * delta
					enemy["pos"] = position
				elif float(enemy["cooldown"]) <= 0.0:
					enemy["state"] = "windup"
					enemy["timer"] = 0.72 if String(enemy["kind"]) == "raider" else 1.0
					_show_message(String(enemy["title"]) + " 正在預備攻擊")
			"windup":
				enemy["timer"] = float(enemy["timer"]) - delta
				if float(enemy["timer"]) <= 0.0:
					var reach := 2.25 if String(enemy["kind"]) == "raider" else 3.8
					var width := 0.78 if String(enemy["kind"]) == "raider" else 1.35
					var direction: Vector2 = enemy["attack_dir"]
					var relative := _player_pos - position
					var forward := relative.dot(direction)
					var lateral := absf(relative.x * direction.y - relative.y * direction.x)
					if forward > 0.0 and forward < reach and lateral < width:
						_receive_damage(12.0 if String(enemy["kind"]) == "raider" else 17.0)
					enemy["state"] = "recover"
					enemy["timer"] = 0.72
					enemy["cooldown"] = 1.42 if String(enemy["kind"]) == "raider" else 2.15
			"recover":
				enemy["timer"] = float(enemy["timer"]) - delta
				if float(enemy["timer"]) <= 0.0:
					enemy["state"] = "approach"
		_enemies[index] = enemy


func _is_inside_enemy_telegraph(enemy: Dictionary, player_position: Vector2) -> bool:
	var enemy_position: Vector2 = enemy["pos"]
	var direction: Vector2 = enemy["attack_dir"]
	var relative := player_position - enemy_position
	var forward := relative.dot(direction)
	var lateral := absf(relative.x * direction.y - relative.y * direction.x)
	var reach := 2.25 if String(enemy["kind"]) == "raider" else 3.8
	var width := 0.78 if String(enemy["kind"]) == "raider" else 1.35
	return forward > 0.0 and forward < reach and lateral < width


func _receive_damage(amount: float) -> void:
	if _invulnerable > 0.0 or _hp <= 0.0:
		return
	var actual := amount * (1.42 if _berserk_time > 0.0 else 1.0)
	_hp = maxf(0.0, _hp - actual)
	_instability = minf(100.0, _instability + 8.0)
	_shake = 5.0
	_spawn_floater(_player_pos + Vector2(0.0, -1.2), "-" + str(int(actual)), Color("#ff8ca6"))
	if _hp <= 0.0:
		_show_message("角色倒下  //  按 R 重新挑戰")


func _basic_attack() -> void:
	if _attack_cd > 0.0 or _hp <= 0.0 or _berserk_time > 0.0:
		return
	_combo = 1 if _combo_timer <= 0.0 else posmod(_combo, 3) + 1
	_combo_timer = COMBO_WINDOW
	_attack_cd = 0.29 if _overclock_time > 0.0 else 0.36
	var damage: float = [0.0, 14.0, 18.0, 26.0][_combo]
	if _overclock_time > 0.0:
		damage *= 1.25
	if _instability >= 75.0:
		damage *= 1.15
	_energy = minf(100.0, _energy + 5.0)
	_instability = minf(100.0, _instability + 1.7)
	_spawn_effect("slash_" + str(_combo), _player_pos + _facing * 0.85, 0.28, Color("#75f8e5"))
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		var offset: Vector2 = Vector2(enemy["pos"]) - _player_pos
		var distance := offset.length()
		var dot := _facing.dot(offset.normalized()) if distance > 0.01 else 1.0
		if distance <= ATTACK_RANGE and dot > -0.12:
			_damage_enemy(index, damage, 10.0 if _combo == 3 else 4.0)
	_show_message("近戰連段 %d  //  %d 傷害" % [_combo, int(damage)])


func _dodge() -> void:
	if _dodge_cd > 0.0 or _hp <= 0.0:
		return
	var previous_position := _player_pos
	_player_pos += _facing.normalized() * 1.7
	_player_pos.x = clampf(_player_pos.x, -5.2, 5.2)
	_player_pos.y = clampf(_player_pos.y, -5.2, 5.2)
	_invulnerable = 0.46
	_dodge_cd = 0.86
	_spawn_effect("dodge", _player_pos, 0.34, Color("#69cfff"))
	var avoided := false
	for enemy in _enemies:
		if String(enemy["state"]) != "windup":
			continue
		if _is_inside_enemy_telegraph(enemy, previous_position) \
				and not _is_inside_enemy_telegraph(enemy, _player_pos):
			avoided = true
			break
	if avoided:
		_energy = minf(100.0, _energy + 9.0)
		_show_message("精準閃避  //  能量回復")
	else:
		_show_message("快速閃避  //  短暫無敵")


func _neon_cleave() -> void:
	if _cleave_cd > 0.0 or _energy < 28.0 or _hp <= 0.0 or _berserk_time > 0.0:
		return
	_energy -= 28.0
	_cleave_cd = 4.4
	_instability = minf(100.0, _instability + 13.0)
	_spawn_effect("neon_cleave", _player_pos, 0.56, Color("#ff66c2"))
	var damage := 34.0 * (1.22 if _overclock_time > 0.0 else 1.0)
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if not bool(enemy["dead"]) and Vector2(enemy["pos"]).distance_to(_player_pos) <= SKILL_RANGE:
			_damage_enemy(index, damage, 18.0)
	_show_message("霓虹斷層  //  範圍斬擊")


func _pulse_shot() -> void:
	if _pulse_cd > 0.0 or _energy < 16.0 or _hp <= 0.0 or _berserk_time > 0.0:
		return
	_energy -= 16.0
	_pulse_cd = 0.74
	_instability = minf(100.0, _instability + 6.0)
	var target_index := -1
	var best_distance := 99.0
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		var offset: Vector2 = Vector2(enemy["pos"]) - _player_pos
		var distance := offset.length()
		if distance < 5.4 and distance < best_distance and _facing.dot(offset.normalized()) > 0.18:
			target_index = index
			best_distance = distance
	if target_index >= 0:
		_damage_enemy(target_index, 22.0, 7.0)
		_spawn_effect("pulse", Vector2(_enemies[target_index]["pos"]), 0.32, Color("#7bdbff"))
	else:
		_spawn_effect("pulse", _player_pos + _facing * 2.8, 0.32, Color("#7bdbff"))
	_show_message("電磁脈衝  //  遠距離追擊")


func _activate_overclock() -> void:
	if _overclock_time > 0.0 or _berserk_time > 0.0 or _hp <= 0.0 or _instability > 92.0:
		_show_message("神經負荷過高  //  無法超頻")
		return
	_overclock_time = 5.4
	_instability = minf(100.0, _instability + 22.0)
	_spawn_effect("overclock", _player_pos, 0.6, Color("#ff9d58"))
	_show_message("神經超頻  //  攻擊與移動提升")


func _start_berserk() -> void:
	_instability = 100.0
	_overclock_time = 0.0
	_berserk_time = 4.2
	_berserk_tick = 0.35
	_show_message("神機錯亂！控制反轉  //  戰力暴增")
	_spawn_effect("berserk", _player_pos, 0.72, Color("#ff416c"))


func _berserk_strike() -> void:
	if _hp <= 0.0:
		return
	var target_index := -1
	var best_distance := 3.0
	for index in range(_enemies.size()):
		var enemy: Dictionary = _enemies[index]
		if bool(enemy["dead"]):
			continue
		var distance := Vector2(enemy["pos"]).distance_to(_player_pos)
		if distance < best_distance:
			best_distance = distance
			target_index = index
	if target_index >= 0:
		_damage_enemy(target_index, 13.0, 7.0)
		_spawn_effect("berserk", Vector2(_enemies[target_index]["pos"]), 0.23, Color("#ff416c"))


func _damage_enemy(index: int, amount: float, stagger: float) -> void:
	var enemy: Dictionary = _enemies[index]
	if bool(enemy["dead"]):
		return
	enemy["hp"] = maxf(0.0, float(enemy["hp"]) - amount)
	enemy["stagger"] = minf(100.0, float(enemy["stagger"]) + stagger)
	enemy["flash"] = 0.16
	var knockback := (Vector2(enemy["pos"]) - _player_pos).normalized()
	if knockback.length_squared() < 0.001:
		knockback = _facing
	enemy["pos"] = Vector2(enemy["pos"]) + knockback * 0.12
	_spawn_floater(_iso(Vector2(enemy["pos"])) + Vector2(0.0, -36.0),
		str(int(amount)), Color("#fff0a8"))
	if float(enemy["stagger"]) >= 100.0:
		enemy["stagger"] = 0.0
		enemy["state"] = "recover"
		enemy["timer"] = 1.15
		_spawn_floater(_iso(Vector2(enemy["pos"])) + Vector2(0.0, -57.0),
			"BREAK!", Color("#7bf4dc"))
	if float(enemy["hp"]) <= 0.0:
		enemy["dead"] = true
		_kills += 1
		_energy = minf(100.0, _energy + 18.0)
		_spawn_floater(_iso(Vector2(enemy["pos"])) + Vector2(0.0, -46.0),
			"擊破", Color("#83ffe9"))
		_show_message("敵人擊破  //  %d / 2" % _kills)
	_enemies[index] = enemy


func _reset_encounter() -> void:
	_enemies.clear()
	_effects.clear()
	_floaters.clear()
	_player_pos = Vector2(0.0, 2.4)
	_facing = Vector2(1.0, -0.2)
	_hp = 100.0
	_energy = 100.0
	_instability = 16.0
	_overclock_time = 0.0
	_berserk_time = 0.0
	_combo = 0
	_combo_timer = 0.0
	_attack_cd = 0.0
	_dodge_cd = 0.0
	_invulnerable = 0.0
	_cleave_cd = 0.0
	_pulse_cd = 0.0
	_berserk_tick = 0.0
	_shake = 0.0
	_kills = 0
	_spawn_enemy(Vector2(2.0, 2.1), "raider", 72.0, "街區獵犬")
	_enemies[0]["state"] = "windup"
	_enemies[0]["timer"] = 0.92
	_enemies[0]["cooldown"] = 1.5
	_enemies[0]["attack_dir"] = Vector2(-1.0, 0.0)
	_spawn_enemy(Vector2(4.5, -1.8), "sentinel", 116.0, "鎮暴機兵")
	_show_message("戰鬥測試重置")


func _spawn_effect(kind: String, at: Vector2, duration: float, tint: Color) -> void:
	_effects.append({"kind": kind, "pos": at, "age": 0.0, "duration": duration, "tint": tint})


func _show_message(value: String) -> void:
	_message = value
	_message_time = 1.8


func _spawn_floater(at: Vector2, value: String, tint: Color) -> void:
	_floaters.append({"pos": at, "value": value, "tint": tint, "age": 0.0})


func _update_effects(delta: float) -> void:
	for index in range(_effects.size() - 1, -1, -1):
		var effect: Dictionary = _effects[index]
		effect["age"] = float(effect["age"]) + delta
		if float(effect["age"]) >= float(effect["duration"]):
			_effects.remove_at(index)
		else:
			_effects[index] = effect


func _update_floaters(delta: float) -> void:
	for index in range(_floaters.size() - 1, -1, -1):
		var entry: Dictionary = _floaters[index]
		entry["age"] = float(entry["age"]) + delta
		entry["pos"] = Vector2(entry["pos"]) + Vector2(0.0, -delta * 30.0)
		if float(entry["age"]) >= 0.85:
			_floaters.remove_at(index)
		else:
			_floaters[index] = entry

func _update_rain(delta: float) -> void:
	for index in range(_rain.size()):
		var drop: Dictionary = _rain[index]
		var position: Vector2 = drop["pos"]
		position.y += float(drop["speed"]) * delta
		position.x += float(drop["speed"]) * delta * 0.12
		if position.y > VIEW.y + 8.0:
			position.y = -float(drop["length"])
			position.x = fposmod(position.x + 137.0, VIEW.x)
		drop["pos"] = position
		_rain[index] = drop


func _iso(position: Vector2) -> Vector2:
	return Vector2(
		VIEW.x * 0.5 + (position.x - position.y) * ISO_X,
		178.0 + (position.x + position.y) * ISO_Y
	)


func _draw() -> void:
	if _shake > 0.0:
		draw_set_transform(Vector2(
			sin(_time * 57.0) * _shake,
			cos(_time * 49.0) * _shake * 0.45
		))
	_draw_backdrop()
	_draw_stage()
	_draw_telegraphs()
	_draw_depth_sorted()
	_draw_effects()
	_draw_floaters()
	_draw_rain()
	draw_set_transform(Vector2.ZERO)
	_draw_hud()


func _draw_backdrop() -> void:
	draw_rect(Rect2(Vector2.ZERO, VIEW), Color("#0B0E17"))
	for band in range(5):
		var band_y := 26.0 + float(band) * 19.0
		draw_line(Vector2(0.0, band_y), Vector2(640.0, band_y),
			Color("#0D3B4C", 0.13), 1.0)
	_draw_iso_building(Vector2(-4.8, -4.1), 2.3, 2.2, 3.8,
		Color("#232D42"), Color("#151B2B"), Color("#0B0E17"))
	_draw_iso_building(Vector2(4.8, -4.1), 2.4, 2.2, 3.7,
		Color("#2A153D"), Color("#151B2B"), Color("#0B0E17"))
	_draw_iso_building(Vector2(0.0, -5.8), 1.6, 1.4, 3.1,
		Color("#0D3B4C"), Color("#151B2B"), Color("#0B0E17"))


func _draw_stage() -> void:
	for x in range(-5, 6):
		for z in range(-5, 6):
			var center := _iso(Vector2(x, z))
			var tile_color := Color("#151B2B") if (x + z) % 2 == 0 else Color("#232D42")
			if (x * 7 + z * 11) % 11 == 0:
				tile_color = Color("#0D3B4C")
			var diamond := PackedVector2Array([
				center + Vector2(ISO_X, 0.0),
				center + Vector2(0.0, ISO_Y),
				center - Vector2(ISO_X, 0.0),
				center - Vector2(0.0, ISO_Y)
			])
			draw_colored_polygon(diamond, tile_color)
			draw_polyline(PackedVector2Array([
				diamond[0], diamond[1], diamond[2], diamond[3], diamond[0]
			]), Color("#0D3B4C"), 0.7)
			if (x * 3 + z * 5) % 17 == 0:
				draw_line(center + Vector2(-7.0, 1.0), center + Vector2(7.0, -1.0),
					Color(0.24, 0.81, 0.82, 0.24), 1.0)
	_draw_platform_edges()
	_draw_wet_surfaces()


func _draw_platform_edges() -> void:
	var corners := PackedVector2Array([
		_iso(Vector2(-5.0, -5.0)), _iso(Vector2(5.0, -5.0)),
		_iso(Vector2(5.0, 5.0)), _iso(Vector2(-5.0, 5.0))
	])
	draw_polyline(PackedVector2Array([
		corners[0], corners[1], corners[2], corners[3], corners[0]
	]), Color("#00F0FF"), 2.0)
	for point in corners:
		draw_circle(point, 2.7, Color("#00F0FF"))


func _draw_wet_surfaces() -> void:
	for puddle in [Vector2(-2.8, 2.8), Vector2(3.0, 2.8), Vector2(4.2, -3.0)]:
		var center := _iso(puddle)
		var ripple := 0.5 + 0.5 * sin(_time * 2.1 + puddle.x)
		draw_colored_polygon(_iso_ellipse(center, 0.66, 0.28),
			Color("#0D3B4C", 0.12 + ripple * 0.08))
		draw_polyline(_iso_ellipse(center, 0.42 + ripple * 0.12, 0.16),
			Color("#00F0FF", 0.36), 1.0)


func _draw_iso_building(at: Vector2, width: float, depth: float, height: float,
		top_color: Color, left_color: Color, right_color: Color) -> void:
	var base := [
		_iso(at + Vector2(-width * 0.5, -depth * 0.5)),
		_iso(at + Vector2(width * 0.5, -depth * 0.5)),
		_iso(at + Vector2(width * 0.5, depth * 0.5)),
		_iso(at + Vector2(-width * 0.5, depth * 0.5))
	]
	var lift := Vector2(0.0, height * 15.0)
	var top: Array[Vector2] = []
	for point in base:
		top.append(point - lift)
	draw_colored_polygon(PackedVector2Array([base[0], base[1], top[1], top[0]]), left_color)
	draw_colored_polygon(PackedVector2Array([base[1], base[2], top[2], top[1]]), right_color)
	draw_colored_polygon(PackedVector2Array([top[0], top[1], top[2], top[3]]), top_color)
	draw_polyline(PackedVector2Array([top[0], top[1], top[2], top[3], top[0]]),
		Color("#00F0FF"), 1.0)
	for window_index in range(3):
		var window_center: Vector2 = top[1].lerp(top[2], 0.22 + float(window_index) * 0.27)
		draw_rect(Rect2(window_center + Vector2(-2.0, 9.0), Vector2(4.0, 8.0)),
			Color("#0D3B4C"))
		draw_rect(Rect2(window_center + Vector2(-1.0, 10.0), Vector2(2.0, 6.0)),
			Color("#00F0FF"))
	if width > 1.2:
		_draw_building_modules(base, top, width, depth, height)


func _draw_building_modules(base: Array, top: Array[Vector2], width: float,
		depth: float, height: float) -> void:
	# Visible front facade: recessed windows, sill lips and individual lit panes.
	var facade_mid: Vector2 = top[1].lerp(top[2], 0.5)
	for index in range(3):
		var t := 0.22 + float(index) * 0.27
		var pane: Vector2 = top[1].lerp(top[2], t) + Vector2(0.0, height * 5.0)
		draw_rect(Rect2(pane + Vector2(-4.0, -1.0), Vector2(8.0, 13.0)), Color("#0B0E17"))
		draw_rect(Rect2(pane + Vector2(-3.0, 1.0), Vector2(6.0, 9.0)),
			Color("#0D3B4C") if index != 1 else Color("#2A153D"))
		draw_line(pane + Vector2(-3.0, 10.0), pane + Vector2(3.0, 10.0),
			Color("#232D42"), 1.0)
	# Vertical conduit and cable trunk on the left visible edge.
	var pipe_top := top[0].lerp(top[3], 0.25)
	var pipe_bottom := base[0].lerp(base[3], 0.25)
	draw_line(pipe_top + Vector2(5.0, 2.0), pipe_bottom + Vector2(5.0, -2.0),
		Color("#232D42"), 3.0)
	draw_line(pipe_top + Vector2(5.0, 2.0), pipe_bottom + Vector2(5.0, -2.0),
		Color("#0D3B4C"), 1.0)
	# Rooftop ventilation box, cooling fins and warning stripe.
	var roof_anchor: Vector2 = top[0].lerp(top[1], 0.58).lerp(top[3].lerp(top[2], 0.58), 0.35)
	var vent := PackedVector2Array([
		roof_anchor + Vector2(-8.0, -2.0), roof_anchor + Vector2(0.0, -6.0),
		roof_anchor + Vector2(8.0, -2.0), roof_anchor + Vector2(0.0, 2.0)
	])
	draw_colored_polygon(vent, Color("#151B2B"))
	draw_polyline(PackedVector2Array([vent[0], vent[1], vent[2], vent[3], vent[0]]),
		Color("#232D42"), 1.0)
	for fin in range(3):
		draw_line(roof_anchor + Vector2(-4.0 + float(fin) * 4.0, -2.0),
			roof_anchor + Vector2(-4.0 + float(fin) * 4.0, 1.0), Color("#0D3B4C"), 1.0)
	# Neon sign and a distinct amber safety lamp.
	var sign_pos := facade_mid + Vector2(0.0, height * 7.0)
	draw_rect(Rect2(sign_pos + Vector2(-15.0, -4.0), Vector2(30.0, 8.0)), Color("#0B0E17"))
	draw_rect(Rect2(sign_pos + Vector2(-13.0, -3.0), Vector2(26.0, 6.0)), Color("#2A153D"))
	draw_line(sign_pos + Vector2(-11.0, 0.0), sign_pos + Vector2(11.0, 0.0),
		Color("#FF0055"), 1.0)
	draw_circle(sign_pos + Vector2(18.0, 4.0), 2.0, Color("#FFB800"))


func _draw_telegraphs() -> void:
	for enemy in _enemies:
		if bool(enemy["dead"]) or String(enemy["state"]) != "windup":
			continue
		var position: Vector2 = enemy["pos"]
		var direction: Vector2 = enemy["attack_dir"]
		var reach := 2.25 if String(enemy["kind"]) == "raider" else 3.8
		var width := 0.78 if String(enemy["kind"]) == "raider" else 1.35
		var end := position + direction * reach
		var side := direction.orthogonal() * width
		var points := PackedVector2Array([
			_iso(position + side * 0.38),
			_iso(position + direction * 0.28 + side),
			_iso(end + side * 0.7),
			_iso(end - side * 0.7),
			_iso(position + direction * 0.28 - side)
		])
		var pulse := 0.22 + 0.18 * (0.5 + 0.5 * sin(_time * 15.0))
		draw_colored_polygon(points, Color(1.0, 0.25, 0.42, pulse))
		draw_polyline(points, Color("#ff789b"), 1.6)
		var origin := _iso(position)
		draw_arc(origin, 8.0, 0.0, TAU, 24, Color("#ffc0cb"), 1.2)
		_draw_bar(Rect2(origin + Vector2(-15.0, -53.0), Vector2(30.0, 3.0)),
			1.0 - float(enemy["timer"]) / (0.72 if String(enemy["kind"]) == "raider" else 1.0),
			Color("#ff6389"), false)


func _draw_depth_sorted() -> void:
	var items: Array[Dictionary] = [
		{"kind": "crate", "pos": Vector2(-4.5, -0.3), "depth": -4.8},
		{"kind": "terminal", "pos": Vector2(4.35, 0.5), "depth": 4.85}
	]
	for index in range(_enemies.size()):
		if not bool(_enemies[index]["dead"]):
			items.append({
				"kind": "enemy", "index": index, "pos": _enemies[index]["pos"],
				"depth": float(_enemies[index]["pos"].x) + float(_enemies[index]["pos"].y)
			})
	items.append({"kind": "player", "pos": _player_pos, "depth": _player_pos.x + _player_pos.y})
	items.sort_custom(_sort_depth)
	for item in items:
		match String(item["kind"]):
			"crate":
				_draw_iso_block(Vector2(item["pos"]), 0.9, 0.9, 0.9,
					Color("#536c78"), Color("#28394b"), Color("#192a3c"))
			"terminal":
				_draw_terminal(Vector2(item["pos"]))
			"enemy":
				_draw_enemy(int(item["index"]))
			"player":
				_draw_player()


func _sort_depth(a: Dictionary, b: Dictionary) -> bool:
	return float(a["depth"]) < float(b["depth"])


func _draw_iso_block(at: Vector2, width: float, depth: float, height: float,
		top_color: Color, left_color: Color, right_color: Color) -> void:
	_draw_iso_building(at, width, depth, height, top_color, left_color, right_color)


func _draw_terminal(at: Vector2) -> void:
	var base := _iso(at)
	draw_colored_polygon(_iso_ellipse(base + Vector2(0.0, 4.0), 0.62, 0.25),
		Color(0.0, 0.0, 0.0, 0.4))
	var top := base + Vector2(0.0, -28.0)
	draw_colored_polygon(PackedVector2Array([
		top + Vector2(-9.0, 0.0), top + Vector2(0.0, -5.0),
		top + Vector2(9.0, 0.0), top + Vector2(0.0, 5.0)
	]), Color("#54717f"))
	draw_colored_polygon(PackedVector2Array([
		top + Vector2(-9.0, 0.0), top + Vector2(0.0, 5.0),
		top + Vector2(0.0, 27.0), top + Vector2(-9.0, 22.0)
	]), Color("#233747"))
	draw_colored_polygon(PackedVector2Array([
		top + Vector2(9.0, 0.0), top + Vector2(0.0, 5.0),
		top + Vector2(0.0, 27.0), top + Vector2(9.0, 22.0)
	]), Color("#14283b"))
	draw_rect(Rect2(top + Vector2(-4.0, 4.0), Vector2(8.0, 12.0)), Color("#60e8d2"))
	draw_line(top + Vector2(-3.0, 7.0), top + Vector2(3.0, 7.0), Color("#e3fff1"), 1.0)


func _draw_player() -> void:
	if _player_textures.is_empty():
		return
	var frame_index := posmod(floori(_time * 10.0), _player_textures.size())
	var texture: Texture2D = _player_left_textures[frame_index] \
		if _facing.x < -0.25 else _player_textures[frame_index]
	var center := _iso(_player_pos)
	var size := Vector2(42.0, 62.0)
	var base := center - Vector2(size.x * 0.5, size.y - 4.0)
	draw_colored_polygon(_iso_ellipse(center + Vector2(0.0, 1.0), 0.58, 0.23),
		Color(0.005, 0.015, 0.025, 0.65))
	StackedPixelSprite.draw_stacked_texture(
		self, texture, base - Vector2(1.5, 1.5), 3,
		Vector2(1.0, 1.0), Color("#172532"), 0.80
	)
	draw_texture_rect(texture, Rect2(base, size), false)
	if _invulnerable > 0.0:
		draw_arc(center - Vector2(0.0, 28.0), 31.0, 0.0, TAU, 40,
			Color(0.4, 0.82, 1.0, 0.8), 1.5)
	if _overclock_time > 0.0:
		draw_arc(center - Vector2(0.0, 28.0), 34.0, _time * 2.0, _time * 2.0 + 4.8,
			36, Color("#ffad72"), 2.0)
	if _berserk_time > 0.0:
		draw_arc(center - Vector2(0.0, 28.0), 37.0, -_time * 4.0, -_time * 4.0 + 5.2,
			36, Color("#ff4774"), 3.0)


func _draw_enemy(index: int) -> void:
	var enemy: Dictionary = _enemies[index]
	var kind := String(enemy["kind"])
	var texture := _enemy_textures[kind] as Texture2D
	var center := _iso(Vector2(enemy["pos"]))
	var size := Vector2(46.0, 48.0) if kind == "raider" else Vector2(50.0, 52.0)
	var base := center - Vector2(size.x * 0.5, size.y - 2.0)
	draw_colored_polygon(_iso_ellipse(center + Vector2(0.0, 2.0), 0.66, 0.26),
		Color(0.005, 0.012, 0.02, 0.72))
	var tint := Color("#fff0f4") if float(enemy["flash"]) > 0.0 else Color("#17212e")
	StackedPixelSprite.draw_stacked_texture(
		self, texture, base - Vector2(2.0, 1.0), 3, Vector2(1.0, 1.0), tint, 0.84
	)
	draw_texture_rect(texture, Rect2(base, size), false)
	var title_y := center.y - size.y - 27.0
	_draw_text(Vector2(center.x - 45.0, title_y), String(enemy["title"]), 10, Color("#ffd6e1"))
	_draw_bar(Rect2(center.x - 25.0, title_y + 13.0, 50.0, 4.0),
		float(enemy["hp"]) / float(enemy["max_hp"]), Color("#ff678d"), false)
	_draw_bar(Rect2(center.x - 25.0, title_y + 19.0, 50.0, 2.5),
		float(enemy["stagger"]) / 100.0, Color("#65e4d5"), false)


func _draw_effects() -> void:
	for effect in _effects:
		var kind := String(effect["kind"])
		var world_pos: Vector2 = effect["pos"]
		var center := _iso(world_pos)
		var progress := clampf(float(effect["age"]) / float(effect["duration"]), 0.0, 1.0)
		var tint: Color = effect["tint"]
		match kind:
			"slash_1", "slash_2", "slash_3":
				var radius := 26.0 + progress * 18.0
				var start := -1.65 + _facing.angle()
				var sweep := 2.5 if kind != "slash_3" else 3.2
				draw_arc(center + Vector2(0.0, -22.0), radius, start, start + sweep,
					40, Color(tint, 1.0 - progress), 4.0 if kind == "slash_3" else 2.7)
				draw_arc(center + Vector2(0.0, -22.0), radius - 5.0, start, start + sweep * 0.8,
					32, Color("#e7fff7"), 1.0)
			"neon_cleave":
				var radius := 12.0 + progress * 118.0
				draw_polyline(_iso_ellipse(center, radius / ISO_X, radius / ISO_Y),
					Color(tint, 1.0 - progress), 3.5)
				draw_polyline(_iso_ellipse(center, radius * 0.78 / ISO_X, radius * 0.78 / ISO_Y),
					Color("#d7fff9", 0.7 - progress * 0.6), 1.4)
			"dodge":
				draw_polyline(_iso_ellipse(center, 0.95, 0.42),
					Color(tint, 1.0 - progress), 3.0)
				draw_line(center - Vector2(0.0, 25.0),
					center - Vector2(_facing.x * 42.0, 24.0 + _facing.y * 24.0),
					Color(tint, 1.0 - progress), 3.0)
			"pulse":
				draw_arc(center - Vector2(0.0, 20.0), 7.0 + progress * 27.0,
					0.0, TAU, 32, Color(tint, 1.0 - progress), 3.0)
				draw_arc(center - Vector2(0.0, 20.0), 3.0 + progress * 12.0,
					0.0, TAU, 24, Color("#e8ffff", 1.0 - progress), 1.0)
			"overclock", "berserk":
				var radius := 16.0 + progress * 42.0
				draw_arc(center - Vector2(0.0, 25.0), radius, _time * 3.0,
					_time * 3.0 + 5.2, 36, Color(tint, 1.0 - progress), 2.5)


func _draw_floaters() -> void:
	for entry in _floaters:
		var position: Vector2 = entry["pos"]
		var tint: Color = entry["tint"]
		var age := float(entry["age"])
		_draw_text(position, String(entry["value"]), 16, Color(tint, 1.0 - age))


func _draw_rain() -> void:
	for drop in _rain:
		var pos: Vector2 = drop["pos"]
		var length := float(drop["length"])
		var alpha := float(drop["alpha"])
		draw_line(pos, pos + Vector2(2.5, length),
			Color(0.46, 0.76, 0.88, alpha), 1.0)


func _draw_hud() -> void:
	# Compact left status card; it never extends over the central battlefield.
	draw_rect(Rect2(12.0, 12.0, 214.0, 108.0), Color(0.025, 0.055, 0.09, 0.94))
	draw_rect(Rect2(12.0, 12.0, 214.0, 108.0), Color("#327d91"), false, 1.2)
	_draw_text(Vector2(22.0, 30.0), "NEON EDEN  //  戰鬥測試", 12, Color("#b9fff0"))
	_draw_text(Vector2(22.0, 49.0), "HP", 9, Color("#ffd5df"))
	_draw_bar(Rect2(48.0, 41.0, 112.0, 8.0), _hp / 100.0, Color("#ff587e"))
	_draw_text(Vector2(167.0, 49.0), str(int(_hp)) + "/100", 9, Color("#fff0f3"))
	_draw_text(Vector2(22.0, 68.0), "能量", 9, Color("#ccefff"))
	_draw_bar(Rect2(48.0, 60.0, 112.0, 8.0), _energy / 100.0, Color("#4abfed"))
	_draw_text(Vector2(167.0, 68.0), str(int(_energy)), 9, Color("#d7f8ff"))
	_draw_text(Vector2(22.0, 87.0), "失控", 9, Color("#ffc4a7"))
	var instability_color := Color("#ff577b") if _instability >= 75.0 else Color("#ffad68")
	_draw_bar(Rect2(48.0, 79.0, 112.0, 8.0), _instability / 100.0, instability_color)
	_draw_text(Vector2(167.0, 87.0), str(int(_instability)) + "%", 9, Color("#ffe2d5"))
	var mode := "神機錯亂" if _berserk_time > 0.0 else ("超頻中" if _overclock_time > 0.0 else "常態")
	_draw_text(Vector2(22.0, 108.0), "狀態：" + mode + "   擊破 " + str(_kills) + "/2",
		9, Color("#effff8"))

	# Situation card sits in the upper-right clear zone rather than over actors.
	draw_rect(Rect2(398.0, 12.0, 230.0, 66.0), Color(0.02, 0.045, 0.075, 0.9))
	draw_rect(Rect2(398.0, 12.0, 230.0, 66.0), Color("#294e64"), false, 1.0)
	_draw_text(Vector2(410.0, 29.0), "戰況 / COMBAT FEED", 9, Color("#93e9e0"))
	_draw_text(Vector2(410.0, 48.0),
		_message if _message_time > 0.0 else "觀察敵人紅色預告並找出空檔",
		9, Color("#e9fff9"))
	_draw_text(Vector2(410.0, 66.0),
		"連擊 " + str(_combo) + "   閃避 " + ("就緒" if _dodge_cd <= 0.0 else "%.1f秒" % _dodge_cd),
		9, Color("#a7d9e5"))

	# Controls run along the lower edge only.
	draw_rect(Rect2(12.0, 326.0, 616.0, 25.0), Color(0.015, 0.035, 0.065, 0.9))
	_draw_text(Vector2(23.0, 343.0),
		"WASD移動  SPACE連擊  Q閃避  1斷層  2脈衝  F超頻  R重置",
		10, Color("#e5f9f7"))


func _draw_bar(rect: Rect2, ratio: float, tint: Color, outline: bool = true) -> void:
	draw_rect(rect, Color("#142538"))
	draw_rect(Rect2(rect.position, Vector2(rect.size.x * clampf(ratio, 0.0, 1.0), rect.size.y)), tint)
	if outline:
		draw_rect(rect, Color("#8bbbc4"), false, 1.0)


func _draw_text(position: Vector2, value: String, size: int, tint: Color) -> void:
	if _font == null:
		return
	draw_string(_font, position, value, HORIZONTAL_ALIGNMENT_LEFT, -1.0, size, tint)


func _iso_ellipse(center: Vector2, radius_x: float, radius_y: float) -> PackedVector2Array:
	var points := PackedVector2Array()
	for index in range(33):
		var angle := TAU * float(index) / 32.0
		points.append(center + Vector2(cos(angle) * radius_x * ISO_X,
			sin(angle) * radius_y * ISO_Y))
	return points
