extends Node2D

# H40.1: Dual-Grid ground, stacked pixel silhouettes, normal-lit puddles and Y-sorted actors.

const SCREEN_WIDTH := 320.0
const SCREEN_HEIGHT := 180.0
const WORLD_WIDTH := 640.0
const PLAYER_SPEED := 62.0
const GameStateScript = preload("res://scripts/game_state.gd")
const PixelCharacterAtlas = preload("res://scripts/pixel_character_atlas.gd")
const DualGridTerrain = preload("res://scripts/dual_grid_terrain.gd")
const ProceduralNormalMap = preload("res://scripts/procedural_normal_map.gd")
const StackedPixelSprite = preload("res://scripts/stacked_pixel_sprite.gd")
const WorldDepthSort = preload("res://scripts/world_depth_sort.gd")

var _game_state: Node
var _ui_font: Font
var _dual_grid_texture: ImageTexture
var _water_canvas_texture: CanvasTexture
var _harbor_lights: Array[PointLight2D] = []
var _harbor_light_world_positions: Array[Vector2] = []

const PLAYER_ROWS := [
	"...HHHHHH....",
	"..HHHHHHHH...",
	".HHSSSSSSHH..",
	".HSSSESSSSH..",
	"..SSSSSS.....",
	"...NNNN......",
	"..CCCCCCC....",
	".CCCTTCCC....",
	".CCCTTCCC....",
	"..CCCTCCC....",
	"...PPPPP.....",
	"...PP.PP.....",
	"..PPP.PPP....",
	"..BB...BB....",
	".BBB...BBB..."
]
const NPC_ROWS := [
	"...HHHHH.....",
	"..HHHHHHH....",
	".HHSSSSSHH...",
	".HSSSESSSSH..",
	"..SSSSSS.....",
	"...NNNN......",
	"..CCCCCCC....",
	".CCCTTCCC....",
	".CCCTTCCC....",
	"..CCCTCCC....",
	"...PPPPP.....",
	"...PP.PP.....",
	"..PPP.PPP....",
	"..BB...BB....",
	".BBB...BBB..."
]

var player_position := Vector2(270.0, 145.0)
var _camera_x := 0.0
var _rain_phase := 0.0
var _walk_phase := 0.0
var _is_moving := false
var _message := "雨港的雨下得比平常更久。找出監控消失的七分鐘。"
var _message_timer := 5.0
var _random := RandomNumberGenerator.new()

var _targets: Array[Dictionary] = [
	{"kind": "evidence", "id": "relay_log", "name": "中繼站電力紀錄", "pos": Vector2(72, 137)},
	{"kind": "evidence", "id": "cargo_manifest", "name": "冷鏈貨運清單", "pos": Vector2(573, 137)},
	{"kind": "evidence", "id": "clinic_record", "name": "診所病歷摘要", "pos": Vector2(402, 137)},
	{"kind": "npc", "id": "kai", "name": "季衡", "pos": Vector2(132, 143)},
	{"kind": "npc", "id": "auntie_yu", "name": "余姨", "pos": Vector2(245, 143)},
	{"kind": "npc", "id": "doctor_lin", "name": "黎醫師", "pos": Vector2(438, 143)}
]


func _ready() -> void:
	_game_state = get_node_or_null("/root/GameState")
	if _game_state == null:
		_game_state = GameStateScript.new()
		_game_state.name = "GameStateRuntime"
		add_child(_game_state)
	_random.randomize()
	_ui_font = _create_ui_font()
	_camera_x = clampf(player_position.x - SCREEN_WIDTH * 0.5, 0.0, WORLD_WIDTH - SCREEN_WIDTH)
	_dual_grid_texture = ImageTexture.create_from_image(DualGridTerrain.build_atlas(8))
	_water_canvas_texture = ProceduralNormalMap.build_water_canvas_texture(48, 16)
	_create_harbor_lights()
	set_process(true)
	queue_redraw()


func _process(delta: float) -> void:
	_rain_phase += delta * 28.0
	_message_timer = maxf(0.0, _message_timer - delta)
	var direction := Vector2.ZERO
	if Input.is_key_pressed(KEY_A) or Input.is_key_pressed(KEY_LEFT):
		direction.x -= 1.0
	if Input.is_key_pressed(KEY_D) or Input.is_key_pressed(KEY_RIGHT):
		direction.x += 1.0
	if Input.is_key_pressed(KEY_W) or Input.is_key_pressed(KEY_UP):
		direction.y -= 1.0
	if Input.is_key_pressed(KEY_S) or Input.is_key_pressed(KEY_DOWN):
		direction.y += 1.0

	_is_moving = direction.length_squared() > 0.0
	if _is_moving:
		direction = direction.normalized()
		player_position += direction * PLAYER_SPEED * delta
		player_position.x = clampf(player_position.x, 10.0, WORLD_WIDTH - 10.0)
		player_position.y = clampf(player_position.y, 126.0, 157.0)
		_walk_phase += delta * 10.0
	_camera_x = clampf(player_position.x - SCREEN_WIDTH * 0.5, 0.0, WORLD_WIDTH - SCREEN_WIDTH)
	_update_harbor_lights()
	queue_redraw()


func _unhandled_key_input(event: InputEvent) -> void:
	if not event is InputEventKey:
		return
	var key_event := event as InputEventKey
	if not key_event.pressed or key_event.echo:
		return
	match key_event.keycode:
		KEY_E:
			_interact()
		KEY_F:
			_go_fishing()
		KEY_R:
			_repair_generator()
		KEY_T:
			_buy_soup()
		KEY_V:
			_sell_fish()
		KEY_1:
			_choose_ending("publish_evidence")
		KEY_2:
			_choose_ending("protect_clinic")
		KEY_F5:
			_save_game()
		KEY_F9:
			_load_game()
		KEY_F2:
			_game_state.new_game()
			_show_message("已開始新的雨港旅程。")


func _draw() -> void:
	_draw_environment()
	_draw_depth_sorted_entities()
	_draw_rain()
	_draw_hud()


func _draw_environment() -> void:
	draw_rect(Rect2(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT), Color("#081321"))
	# Distant harbor skyline.
	for i in range(9):
		var bx := float(i * 78)
		var height := float(34 + (i * 19) % 32)
		_world_rect(bx, 72.0 - height, 70.0, height, Color("#0d2231"))
		_world_rect(bx + 5.0, 69.0 - height, 59.0, 3.0, Color("#193747"))
		for wx in range(0, 4):
			for wy in range(0, 3):
				if (i * 7 + wx * 3 + wy * 5) % 4 != 0:
					_world_rect(bx + 10.0 + float(wx * 13), 46.0 - height + float(wy * 8),
						4.0, 5.0, Color("#284a56"))
	# Rooflines, antennas and overhead signal cables.
	for x in [46.0, 118.0, 203.0, 329.0, 452.0, 588.0]:
		_world_rect(x, 30.0, 2.0, 18.0, Color("#355463"))
		_world_rect(x - 5.0, 33.0, 12.0, 1.0, Color("#355463"))
	_world_line(0.0, 76.0, WORLD_WIDTH, 58.0, Color("#254455"), 1.0)
	_world_line(0.0, 79.0, WORLD_WIDTH, 61.0, Color("#132f40"), 1.0)

	# Street-level facades: workshop, night market, clinic, cargo dock.
	_world_rect(0.0, 59.0, 153.0, 58.0, Color("#142d3b"))
	_world_rect(5.0, 64.0, 143.0, 48.0, Color("#1b3944"))
	for y in [72.0, 88.0, 104.0]:
		_world_line(5.0, y, 148.0, y, Color("#244650"), 1.0)
	for x in [20.0, 54.0, 88.0, 122.0]:
		_world_line(x, 64.0, x, 113.0, Color("#203c47"), 1.0)
	_world_rect(12.0, 85.0, 40.0, 27.0, Color("#081a27"))
	_world_rect(15.0, 88.0, 34.0, 21.0, Color("#253e46"))
	for y in [91.0, 96.0, 101.0, 106.0]:
		_world_line(15.0, y, 49.0, y, Color("#50656a"), 1.0)
	_world_rect(59.0, 76.0, 76.0, 35.0, Color("#091b28"))
	_world_rect(63.0, 80.0, 68.0, 27.0, Color("#1b5860"))
	_world_line(96.0, 80.0, 96.0, 107.0, Color("#6a9390"), 1.0)
	_world_rect(68.0, 84.0, 5.0, 10.0, Color("#d38b5e"))
	_world_rect(82.0, 91.0, 5.0, 11.0, Color("#52c4b4"))
	_world_rect(113.0, 84.0, 7.0, 12.0, Color("#c86f62"))
	_world_rect(25.0, 63.0, 112.0, 13.0, Color("#103a46"))
	_world_rect(25.0, 62.0, 112.0, 2.0, Color("#5ccdc0"))
	_world_text(34.0, 72.0, "TIDE REPAIR", Color("#b4f3df"), 8)

	# Auntie Yu's night market.
	_world_rect(160.0, 54.0, 191.0, 63.0, Color("#2b303b"))
	_world_rect(169.0, 66.0, 174.0, 47.0, Color("#392e32"))
	_world_rect(180.0, 58.0, 151.0, 19.0, Color("#572c37"))
	_world_rect(180.0, 58.0, 151.0, 2.0, Color("#e0a36c"))
	_world_text(211.0, 72.0, "AUNTIE YU", Color("#ffd39b"), 9)
	for x in range(0, 9):
		var ax := 170.0 + float(x * 19)
		var stripe := Color("#b9664d") if x % 2 == 0 else Color("#51434b")
		_world_rect(ax, 79.0, 18.0, 9.0, stripe)
	_world_line(168.0, 88.0, 344.0, 88.0, Color("#d4a176"), 2.0)
	_world_rect(173.0, 91.0, 164.0, 22.0, Color("#181f29"))
	for x in [185.0, 215.0, 247.0, 279.0, 310.0]:
		_world_rect(x, 96.0, 5.0, 4.0, Color("#c58d58"))
		_world_rect(x + 2.0, 101.0, 3.0, 5.0, Color("#e5b779"))
	_world_rect(169.0, 109.0, 174.0, 6.0, Color("#8d5943"))
	_world_line(170.0, 109.0, 343.0, 109.0, Color("#e0ac75"), 1.0)
	# Hanging lanterns.
	for x in [190.0, 246.0, 319.0]:
		_world_line(x, 77.0, x, 84.0, Color("#8d7060"), 1.0)
		_world_rect(x - 3.0, 83.0, 7.0, 7.0, Color("#e3a063"))
		_world_rect(x - 1.0, 84.0, 3.0, 5.0, Color("#ffe0a0"))

	# Clinic and its cool window light.
	_world_rect(357.0, 60.0, 164.0, 57.0, Color("#152f3d"))
	_world_rect(366.0, 68.0, 146.0, 45.0, Color("#1c414d"))
	_world_rect(375.0, 77.0, 48.0, 35.0, Color("#091a27"))
	_world_rect(379.0, 81.0, 40.0, 27.0, Color("#245560"))
	_world_rect(430.0, 78.0, 75.0, 32.0, Color("#081b29"))
	_world_rect(434.0, 82.0, 67.0, 24.0, Color("#1f656c"))
	_world_line(467.0, 82.0, 467.0, 106.0, Color("#81a8a0"), 1.0)
	_world_rect(443.0, 88.0, 16.0, 10.0, Color("#152a34"))
	_world_rect(447.0, 91.0, 8.0, 1.0, Color("#a1f0d9"))
	_world_rect(450.0, 87.0, 2.0, 8.0, Color("#a1f0d9"))
	_world_rect(379.0, 61.0, 126.0, 14.0, Color("#103b49"))
	_world_rect(379.0, 60.0, 126.0, 2.0, Color("#5ccdc9"))
	_world_text(389.0, 70.0, "PIER 07 CLINIC", Color("#b3f4ec"), 8)
	# Medical cross, block-built in pixel style.
	_world_rect(492.0, 63.0, 4.0, 10.0, Color("#cf6f71"))
	_world_rect(489.0, 66.0, 10.0, 4.0, Color("#cf6f71"))
	# Dock cargo containers.
	_world_rect(528.0, 65.0, 112.0, 52.0, Color("#243b49"))
	_world_rect(535.0, 72.0, 98.0, 42.0, Color("#39525a"))
	for x in range(0, 7):
		_world_line(540.0 + float(x * 14), 74.0, 540.0 + float(x * 14), 112.0,
			Color("#53666a"), 1.0)
	_world_rect(545.0, 81.0, 78.0, 2.0, Color("#a0a184"))
	_world_rect(545.0, 100.0, 78.0, 2.0, Color("#a0a184"))
	_world_text(557.0, 94.0, "N-17", Color("#f0c17e"), 10)

	# Shared sidewalk, road and wet asphalt.
	_world_rect(0.0, 116.0, WORLD_WIDTH, 12.0, Color("#23343b"))
	_world_line(0.0, 117.0, WORLD_WIDTH, 117.0, Color("#63787a"), 1.0)
	_world_rect(0.0, 128.0, WORLD_WIDTH, 52.0, Color("#0b1723"))
	_draw_ground_dual_grid()
	for y in [137.0, 155.0, 174.0]:
		_world_line(0.0, y, WORLD_WIDTH, y - 2.0, Color("#1d303b"), 1.0)
	for x in range(0, int(WORLD_WIDTH), 44):
		_world_line(float(x), 128.0, float(x - 5), 180.0, Color("#152a36"), 1.0)
	# Rainwater reflections, deliberately broken into pixel strips.
	for x in [26.0, 112.0, 196.0, 285.0, 373.0, 482.0, 556.0]:
		var reflect := Color("#2b8890") if int(x) % 2 == 0 else Color("#8b5057")
		_world_rect(x, 145.0 + float(int(x) % 5), 32.0, 2.0, reflect)
		_world_rect(x + 8.0, 149.0 + float(int(x) % 4), 18.0, 1.0, Color("#1f4852"))
	# Street furniture and pipes.
	for x in [16.0, 159.0, 348.0, 526.0, 622.0]:
		_world_rect(x, 106.0, 3.0, 26.0, Color("#647b79"))
		_world_rect(x - 2.0, 105.0, 7.0, 3.0, Color("#a28b68"))
	for x in [22.0, 146.0, 352.0, 544.0, 600.0]:
		_world_rect(x, 120.0, 12.0, 10.0, Color("#4b4038"))
		_world_rect(x + 2.0, 122.0, 8.0, 6.0, Color("#84634b"))
		_world_line(x + 2.0, 123.0, x + 10.0, 127.0, Color("#ae885f"), 1.0)
	# Generator box at the repair shop.
	_world_rect(88.0, 101.0, 18.0, 25.0, Color("#294750"))
	_world_rect(91.0, 105.0, 12.0, 9.0, Color("#0a1c26"))
	_world_rect(94.0, 108.0, 5.0, 2.0, Color("#72d7b2"))
	_world_rect(92.0, 118.0, 10.0, 4.0, Color("#8d9d8b"))


func _draw_depth_sorted_entities() -> void:
	# Props and actors share one painter-order list; larger foot Y is drawn later.
	var items: Array = [
		{"kind": "evidence", "id": "relay_log", "pos": Vector2(72.0, 137.0), "sort_y": 137.0, "sort_x": 72.0},
		{"kind": "evidence", "id": "clinic_record", "pos": Vector2(402.0, 137.0), "sort_y": 137.0, "sort_x": 402.0},
		{"kind": "evidence", "id": "cargo_manifest", "pos": Vector2(573.0, 137.0), "sort_y": 137.0, "sort_x": 573.0},
		{"kind": "character", "role": "kai", "pos": Vector2(132.0, 143.0), "phase": _rain_phase * 0.12, "sort_y": 143.0, "sort_x": 132.0},
		{"kind": "character", "role": "auntie", "pos": Vector2(245.0, 143.0), "phase": _rain_phase * 0.09, "sort_y": 143.0, "sort_x": 245.0},
		{"kind": "character", "role": "doctor", "pos": Vector2(438.0, 143.0), "phase": _rain_phase * 0.08, "sort_y": 143.0, "sort_x": 438.0},
		{"kind": "character", "role": "player", "pos": player_position, "phase": _walk_phase if _is_moving else 0.0, "sort_y": player_position.y, "sort_x": player_position.x}
	]
	for item in WorldDepthSort.sort_by_pivot(items):
		var entity_position: Vector2 = item["pos"]
		if String(item["kind"]) == "evidence":
			_draw_evidence_marker(String(item["id"]), entity_position)
		else:
			_draw_sprite(entity_position, String(item["role"]), float(item["phase"]))


func _draw_evidence_marker(clue_id: String, position_world: Vector2) -> void:
	var x := position_world.x
	var y := position_world.y - 12.0
	match clue_id:
		"relay_log":
			_world_rect(x - 6.0, y, 12.0, 12.0, Color("#2b4c58"))
			_world_rect(x - 4.0, y + 2.0, 8.0, 8.0, Color("#11212d"))
			_world_rect(x - 2.0, y + 4.0, 4.0, 2.0, Color("#70d3c1"))
		"cargo_manifest":
			_world_rect(x - 7.0, y + 2.0, 15.0, 10.0, Color("#6c5542"))
			_world_rect(x - 5.0, y + 4.0, 11.0, 2.0, Color("#d6b77c"))
			_world_rect(x - 5.0, y + 8.0, 7.0, 1.0, Color("#d6b77c"))
		"clinic_record":
			_world_rect(x - 5.0, y - 1.0, 11.0, 13.0, Color("#445c69"))
			_world_rect(x - 3.0, y + 1.0, 7.0, 9.0, Color("#d0c7a2"))
			_world_line(x - 2.0, y + 4.0, x + 3.0, y + 4.0, Color("#738b83"), 1.0)
			_world_line(x - 2.0, y + 7.0, x + 2.0, y + 7.0, Color("#738b83"), 1.0)


func _draw_sprite(position_world: Vector2, role: String, animation_phase: float) -> void:
	var rows: Array = PixelCharacterAtlas.get_frame(role, animation_phase)
	if rows.is_empty():
		return
	var palette := {
		"H": Color("#26313c"), "S": Color("#d6a487"), "E": Color("#20242a"),
		"C": Color("#246d70"), "T": Color("#9ad8c5"), "P": Color("#344354"),
		"B": Color("#151e29"), "M": Color("#73d9ca"), "A": Color("#ddb987"),
		"N": Color("#202a31")
	}
	match role:
		"kai":
			palette = {
				"H": Color("#202b3a"), "S": Color("#bd866e"), "E": Color("#20242a"),
				"C": Color("#586c86"), "T": Color("#a1c2cc"), "P": Color("#293747"),
				"B": Color("#151c27"), "M": Color("#74c8c1"), "A": Color("#bca27d"),
				"N": Color("#29343c")
			}
		"auntie":
			palette = {
				"H": Color("#56362d"), "S": Color("#d8a77d"), "E": Color("#302626"),
				"C": Color("#a15e4c"), "T": Color("#f0c18a"), "P": Color("#594b48"),
				"B": Color("#22212a"), "M": Color("#d5a46a"), "A": Color("#f1d09d"),
				"N": Color("#593e36")
			}
		"doctor":
			palette = {
				"H": Color("#39434b"), "S": Color("#d7ae90"), "E": Color("#252b31"),
				"C": Color("#d2ddd6"), "T": Color("#67b7b1"), "P": Color("#334650"),
				"B": Color("#19252d"), "M": Color("#9ce5d5"), "A": Color("#e7d8bc"),
				"N": Color("#33454a")
			}
	var base_x := int(round(position_world.x)) - 8
	var base_y := int(round(position_world.y)) - 21
	StackedPixelSprite.draw_stacked(self, rows, palette,
		Vector2(float(base_x) - _camera_x, float(base_y)), 0, 2, 1.0)
	# Character-specific silhouette accents.
	if role == "player":
		_world_rect(float(base_x + 13), float(base_y + 10), 2.0, 4.0, Color("#71e1ce"))
		_world_rect(float(base_x + 14), float(base_y + 11), 1.0, 1.0, Color("#f4e6b2"))
	elif role == "doctor":
		_world_rect(float(base_x + 11), float(base_y + 9), 2.0, 2.0, Color("#d86e75"))

func _draw_ground_dual_grid() -> void:
	if _dual_grid_texture == null:
		return
	DualGridTerrain.draw_ground(self, _dual_grid_texture, _camera_x, int(WORLD_WIDTH), 8)
	if _water_canvas_texture != null:
		for puddle in [Vector2(34.0, 140.0), Vector2(176.0, 151.0),
				Vector2(308.0, 142.0), Vector2(390.0, 153.0), Vector2(520.0, 140.0)]:
			draw_texture(_water_canvas_texture,
				Vector2(puddle.x - _camera_x, puddle.y), Color(1.0, 1.0, 1.0, 0.82))


func _create_harbor_lights() -> void:
	var light_texture := _make_radial_light_texture(64)
	var positions := [Vector2(96.0, 83.0), Vector2(246.0, 87.0), Vector2(447.0, 86.0)]
	var colors := [Color("#f0a96e"), Color("#eaa16b"), Color("#6bcbd0")]
	for index in range(positions.size()):
		var light := PointLight2D.new()
		light.texture = light_texture
		light.texture_scale = 1.65
		light.color = colors[index]
		light.energy = 0.46
		light.position = positions[index] - Vector2(_camera_x, 0.0)
		add_child(light)
		_harbor_lights.append(light)
		_harbor_light_world_positions.append(positions[index])


func _update_harbor_lights() -> void:
	for index in range(_harbor_lights.size()):
		var light := _harbor_lights[index]
		light.position = _harbor_light_world_positions[index] - Vector2(_camera_x, 0.0)
		light.energy = 0.44 + 0.025 * sin(_rain_phase * 0.08 + float(index) * 1.7)


func _make_radial_light_texture(size: int) -> Texture2D:
	var image := Image.create(size, size, false, Image.FORMAT_RGBA8)
	var center := float(size - 1) * 0.5
	var radius := maxf(1.0, center)
	for y in range(size):
		for x in range(size):
			var distance := Vector2(float(x) - center, float(y) - center).length() / radius
			var alpha := pow(maxf(0.0, 1.0 - distance), 2.4)
			image.set_pixel(x, y, Color(1.0, 1.0, 1.0, alpha))
	return ImageTexture.create_from_image(image)


func _draw_rain() -> void:
	for i in range(70):
		var rx := float(posmod(i * 29 + int(_rain_phase * 1.8), int(WORLD_WIDTH)))
		var ry := float(posmod(i * 17 + int(_rain_phase * 4.1), 178))
		var screen_x := rx - _camera_x
		if screen_x >= -2.0 and screen_x <= SCREEN_WIDTH + 2.0:
			var alpha := 0.24 + float(i % 4) * 0.08
			draw_line(Vector2(screen_x, ry), Vector2(screen_x - 1.0, ry + 4.0),
				Color(0.46, 0.72, 0.78, alpha), 1.0)


func _draw_hud() -> void:
	draw_rect(Rect2(5, 4, 204, 22), Color(0.025, 0.06, 0.10, 0.94))
	draw_rect(Rect2(5, 4, 204, 22), Color("#477e83"), false, 1.0)
	_screen_text(Vector2(10, 13), "RAINPORT  /  PIER 07", Color("#bde9df"), 7)
	_screen_text(Vector2(10, 22), "%s   CREDITS %d   ENERGY %d" % [
		_game_state.get_clock_text(), int(_game_state.data.get("credits", 0)),
		int(_game_state.data.get("energy", 0))], Color("#8fc6bd"), 6)
	var clue_count := (_game_state.data.get("evidence", []) as Array).size()
	draw_rect(Rect2(250, 4, 65, 22), Color(0.025, 0.06, 0.10, 0.94))
	draw_rect(Rect2(250, 4, 65, 22), Color("#477e83"), false, 1.0)
	_screen_text(Vector2(255, 13), "CLUES %d/3" % clue_count, Color("#f0c78f"), 7)
	_screen_text(Vector2(255, 22), "LV %d" % int(_game_state.data.get("level", 1)), Color("#9ed5ca"), 6)

	draw_rect(Rect2(5, 29, 310, 13), Color(0.02, 0.05, 0.09, 0.88))
	_screen_text(Vector2(10, 38), _game_state.get_objective_text(), Color("#d5e6d9"), 6)

	if _message_timer > 0.0:
		draw_rect(Rect2(13, 145, 294, 17), Color(0.02, 0.05, 0.09, 0.92))
		draw_rect(Rect2(13, 145, 294, 17), Color("#4f9795"), false, 1.0)
		_screen_text(Vector2(19, 156), _message, Color("#f0dfc0"), 6)

	var controls := "WASD/ARROWS MOVE  E TALK/SEARCH  F FISH  R REPAIR  T SOUP  V SELL  F5 SAVE  F9 LOAD"
	_screen_text(Vector2(6, 177), controls, Color("#9ab7b7"), 5)
	if String(_game_state.data.get("case_status", "")) == "decision":
		_screen_text(Vector2(190, 55), "1 PUBLISH   2 PROTECT", Color("#ffe0aa"), 7)


func _create_ui_font() -> Font:
	var font := SystemFont.new()
	font.font_names = PackedStringArray([
		"Microsoft JhengHei", "Noto Sans CJK TC", "PingFang TC",
		"Microsoft YaHei", "Noto Sans CJK SC", "Arial Unicode MS", "Arial"
	])
	font.allow_system_fallback = true
	return font


func _screen_text(position_screen: Vector2, value: String, color: Color, size: int) -> void:
	var font_to_use: Font = _ui_font if _ui_font != null else ThemeDB.fallback_font
	draw_string(font_to_use, position_screen, value,
		HORIZONTAL_ALIGNMENT_LEFT, -1.0, size, color)


func _world_text(world_x: float, world_y: float, value: String, color: Color, size: int) -> void:
	_screen_text(Vector2(world_x - _camera_x, world_y), value, color, size)


func _world_rect(world_x: float, y: float, width: float, height: float, color: Color) -> void:
	var screen_x := world_x - _camera_x
	if screen_x > SCREEN_WIDTH or screen_x + width < 0.0:
		return
	draw_rect(Rect2(Vector2(screen_x, y), Vector2(width, height)), color, true)


func _world_line(x1: float, y1: float, x2: float, y2: float, color: Color, line_width: float = 1.0) -> void:
	draw_line(Vector2(x1 - _camera_x, y1), Vector2(x2 - _camera_x, y2), color, line_width)


func _nearest_target() -> Dictionary:
	var best: Dictionary = {}
	var best_distance := 9999.0
	for target in _targets:
		var target_pos: Vector2 = target["pos"]
		var distance := player_position.distance_to(target_pos)
		if distance < best_distance:
			best_distance = distance
			best = target
	if best_distance <= 23.0:
		return best
	return {}


func _interact() -> void:
	var target := _nearest_target()
	if target.is_empty():
		_show_message("附近沒有可以互動的對象。靠近人物或發光物件再按 E。")
		return
	if String(target["kind"]) == "evidence":
		var clue_id := String(target["id"])
		var result: Dictionary = _game_state.record_evidence(clue_id)
		if bool(result.get("ok", false)):
			var reveals := {
				"relay_log": "中繼站紀錄：七分鐘中斷使用了港務局的舊維修憑證。",
				"cargo_manifest": "貨運清單：N-17 冷鏈貨物被送往後巷診所，簽收人遭到塗改。",
				"clinic_record": "診所紀錄：病患 E-07 在停電時被轉移，診所備用電源早已準備好。"
			}
			_show_message(String(reveals.get(clue_id, "線索已記錄。")))
			_save_game(false)
		else:
			_show_message("這份線索目前無法重複調查。")
		return

	var npc_id := String(target["id"])
	_game_state.record_conversation(npc_id, 1)
	var lines := {
		"kai": "季衡低聲說：有人用舊維修憑證切斷了中繼站。我只是不想讓無辜的人背鍋。",
		"auntie_yu": "余姨把熱湯往你這邊推了推：這條街的人都記得那晚的雨，只有監控不記得。",
		"doctor_lin": "黎醫師：病歷不是交易品。你若想找真相，先想清楚會不會讓病患再次受傷。"
	}
	_show_message(String(lines.get(npc_id, "對方點頭致意。")))
	_save_game(false)


func _go_fishing() -> void:
	if player_position.x < 545.0:
		_show_message("到最右側的碼頭邊才能釣魚。")
		return
	var result: Dictionary = _game_state.go_fishing(_random.randi_range(0, 99))
	if not bool(result.get("ok", false)):
		_show_message("體力不足，先去余姨的攤位喝碗熱湯。")
		return
	var catches := {
		"harbor_fish": "釣到一尾港灣魚，可以賣給夜市。",
		"salvage": "打撈到一份廢料，可用來修復街區發電機。",
		"moon_scale_fish": "稀有月鱗魚上鉤了，夜市會出高價。"
	}
	_show_message(String(catches.get(String(result["catch"]), "這次收穫已記錄。")))
	_save_game(false)


func _repair_generator() -> void:
	if player_position.x > 155.0:
		_show_message("發電機在左側修理舖外。")
		return
	var result: Dictionary = _game_state.repair_generator()
	if bool(result.get("ok", false)):
		_show_message("發電機修好了！街區路燈重新亮起，獲得 80 遊戲幣。")
		_save_game(false)
	elif String(result.get("reason", "")) == "need_two_scrap":
		_show_message("需要兩份廢料。到最右側碼頭打撈，再回來修理。")
	else:
		_show_message("發電機已經修好，不需要重複施工。")


func _buy_soup() -> void:
	if player_position.x < 165.0 or player_position.x > 340.0:
		_show_message("余姨的熱湯攤位在街區中央。")
		return
	var result: Dictionary = _game_state.buy_soup()
	if bool(result.get("ok", false)):
		_show_message("喝完熱湯，恢復 30 點體力。")
		_save_game(false)
	else:
		_show_message("遊戲幣不足，熱湯需要 45 遊戲幣。")


func _sell_fish() -> void:
	if player_position.x < 165.0 or player_position.x > 340.0:
		_show_message("回夜市找余姨出售漁獲。")
		return
	var rare := int(_game_state.data.get("common_fish", 0)) <= 0
	var result: Dictionary = _game_state.sell_fish(rare)
	if bool(result.get("ok", false)):
		_show_message("漁獲售出，獲得 %d 遊戲幣。" % int(result.get("credits_gained", 0)))
		_save_game(false)
	else:
		_show_message("目前沒有可出售的魚。")


func _choose_ending(choice: String) -> void:
	var result: Dictionary = _game_state.choose_ending(choice)
	if not bool(result.get("ok", false)):
		if String(result.get("reason", "")) == "evidence_incomplete":
			_show_message("先在修理舖、中繼站、診所與碼頭蒐集三項證據。")
		else:
			_show_message("目前不能選擇這個結局。")
		return
	if choice == "publish_evidence":
		_show_message("結局：把證據交給城市。季衡願意作證，但病患身分也進入公眾視線。")
	else:
		_show_message("結局：先保護診所的人。公開真相慢一些，但病患不再被利用。")
	_save_game(false)


func _save_game(show_message: bool = true) -> void:
	if _game_state.save_game():
		if show_message:
			_show_message("旅程已安全存檔。")
	else:
		_show_message("存檔失敗，請重試。")


func _load_game() -> void:
	if _game_state.load_game():
		_show_message("已讀取上次的雨港旅程。")
	else:
		_show_message("找不到存檔，先開始一段新旅程。")


func _show_message(value: String) -> void:
	_message = value
	_message_timer = 5.5
	queue_redraw()
