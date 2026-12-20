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

class RainportHighResolutionHUD extends Control:
	var hp_ratio := 1.0
	var message := ""
	var ui_font: Font

	func _ready() -> void:
		mouse_filter = Control.MOUSE_FILTER_IGNORE
		set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)

	func configure(font_resource: Font) -> void:
		ui_font = font_resource
		queue_redraw()

	func set_hud_data(hp_value: float, message_value: String) -> void:
		hp_ratio = clampf(hp_value, 0.0, 1.0)
		message = message_value
		queue_redraw()

	func _draw() -> void:
		# The exploration HUD is only one native-resolution hairline HP meter.
		draw_rect(Rect2(20.0, 20.0, 180.0, 4.0), Color("#0B0E17"))
		draw_rect(Rect2(20.0, 20.0, 180.0 * hp_ratio, 4.0), Color("#FF0055") * 1.15)
		# Short interaction/dialogue feedback is high-resolution text, never a panel.
		if not message.is_empty() and ui_font != null:
			draw_string(ui_font, Vector2(22.0, 686.0), message.substr(0, 56),
				HORIZONTAL_ALIGNMENT_LEFT, 1180.0, 18, Color("#00F0FF"))


var _game_state: Node
var _ui_font: Font
var _dual_grid_texture: ImageTexture
var _water_canvas_texture: CanvasTexture
var _harbor_lights: Array[PointLight2D] = []
var _harbor_light_world_positions: Array[Vector2] = []
var _character_textures: Dictionary = {}
var _hud_overlay: Control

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
var _message := ""
var _message_timer := 0.0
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
	scale = Vector2(2.0, 2.0)
	texture_filter = CanvasItem.TEXTURE_FILTER_NEAREST
	_game_state = get_node_or_null("/root/GameState")
	if _game_state == null:
		_game_state = GameStateScript.new()
		_game_state.name = "GameStateRuntime"
		add_child(_game_state)
	_random.randomize()
	_ui_font = _create_ui_font()
	_setup_high_resolution_hud()
	_camera_x = clampf(player_position.x - SCREEN_WIDTH * 0.5, 0.0, WORLD_WIDTH - SCREEN_WIDTH)
	_dual_grid_texture = ImageTexture.create_from_image(DualGridTerrain.build_atlas(8))
	_water_canvas_texture = ProceduralNormalMap.build_water_canvas_texture(48, 16)
	_build_character_textures()
	_create_harbor_lights()
	_update_high_resolution_hud()
	set_process(true)
	queue_redraw()



func _setup_high_resolution_hud() -> void:
	var hud_layer := CanvasLayer.new()
	hud_layer.name = "RainportHUDLayer"
	hud_layer.layer = 20
	add_child(hud_layer)
	var hud := RainportHighResolutionHUD.new()
	hud.name = "RainportHighResolutionHUD"
	hud_layer.add_child(hud)
	hud.configure(_ui_font)
	_hud_overlay = hud


func _update_high_resolution_hud() -> void:
	if _hud_overlay == null or _game_state == null:
		return
	var hp_value := float(_game_state.data.get("hp", 100)) / 100.0
	var visible_message := _message if _message_timer > 0.0 else ""
	_hud_overlay.call("set_hud_data", hp_value, visible_message)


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
	_update_high_resolution_hud()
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
	# A layered rain-soaked port street: skyline, harbor, facades, shopfronts, road.
	draw_rect(Rect2(0.0, 0.0, SCREEN_WIDTH, SCREEN_HEIGHT), Color("#08111d"))
	_draw_skyline()
	_draw_repair_shop()
	_draw_night_market()
	_draw_clinic()
	_draw_cargo_dock()
	_draw_overhead_cables()
	_draw_street_plane()


func _draw_skyline() -> void:
	# Distant high-rise silhouettes and the harbor crane establish depth.
	for band in range(5):
		_world_rect(0.0, float(band * 13), WORLD_WIDTH, 14.0,
			[Color("#0b1927"), Color("#0d1f2d"), Color("#102332"),
				Color("#132a36"), Color("#17313b")][band])
	for i in range(10):
		var bx := float(i * 68 - 10)
		var width := float(40 + (i * 17) % 25)
		var height := float(28 + (i * 19) % 33)
		var roof_y := 67.0 - height
		_world_polygon([
			Vector2(bx, roof_y + 5.0), Vector2(bx + width - 7.0, roof_y),
			Vector2(bx + width, roof_y + 6.0), Vector2(bx + 7.0, roof_y + 12.0)
		], Color("#18303d"))
		_world_rect(bx + 5.0, roof_y + 10.0, width - 12.0, height - 4.0, Color("#102432"))
		_world_rect(bx + 5.0, roof_y + 10.0, 2.0, height - 4.0, Color("#294351"))
		for wy in range(3):
			for wx in range(3):
				var lit := (i * 5 + wx * 3 + wy * 7) % 5 != 0
				if lit:
					var window_color := Color("#36505a") if (i + wy) % 3 != 0 else Color("#87664f")
					_world_rect(bx + 11.0 + float(wx * 11), roof_y + 16.0 + float(wy * 9),
						3.0, 4.0, window_color)
		_world_rect(bx + width - 7.0, roof_y + 7.0, 2.0, height, Color("#071722"))
	# Distant cranes, gantry beams and stacked harbor lights.
	_world_rect(42.0, 31.0, 2.0, 37.0, Color("#40505a"))
	_world_rect(36.0, 31.0, 70.0, 2.0, Color("#40505a"))
	_world_line(42.0, 33.0, 83.0, 69.0, Color("#344c59"), 1.0)
	_world_line(103.0, 33.0, 103.0, 69.0, Color("#344c59"), 1.0)
	_world_rect(85.0, 28.0, 20.0, 3.0, Color("#53636a"))
	_world_rect(104.0, 34.0, 1.0, 24.0, Color("#53636a"))
	_world_line(0.0, 73.0, WORLD_WIDTH, 73.0, Color("#47707a"), 1.0)
	_world_line(0.0, 77.0, WORLD_WIDTH, 77.0, Color("#1f4855"), 1.0)
	for x in [28.0, 117.0, 336.0, 520.0, 604.0]:
		_world_rect(x, 67.0, 2.0, 8.0, Color("#d49b67"))
		_world_rect(x - 2.0, 66.0, 6.0, 2.0, Color("#f0bd82"))


func _draw_repair_shop() -> void:
	# Weathered repair shop, with a visible side wall and layered roof edge.
	_world_polygon([Vector2(137, 60), Vector2(155, 52), Vector2(155, 111), Vector2(137, 119)],
		Color("#0c202a"))
	_world_rect(5, 62, 137, 55, Color("#223d47"))
	_world_rect(8, 66, 130, 47, Color("#294954"))
	_world_polygon([Vector2(4, 63), Vector2(18, 54), Vector2(158, 54), Vector2(143, 63)],
		Color("#385560"))
	_world_rect(8, 62, 134, 3, Color("#77918b"))
	_world_rect(8, 65, 134, 2, Color("#152c37"))
	_draw_wall_texture(10, 69, 126, 41, 1)
	# Top mezzanine windows and vent.
	_draw_window(18, 73, 28, 17, Color("#b87553"))
	_draw_window(52, 73, 28, 17, Color("#55a4a1"))
	_draw_window(86, 73, 28, 17, Color("#bb8c5f"))
	_world_rect(120, 71, 12, 7, Color("#142b36"))
	for i in range(4):
		_world_rect(122, 72 + i * 2, 8, 1, Color("#536c70"))
	# Roller shutter with individual slats and caution corners.
	_world_rect(16, 94, 46, 19, Color("#101d29"))
	_world_rect(18, 96, 42, 15, Color("#40535a"))
	for y in range(98, 111, 3):
		_world_line(19, float(y), 59, float(y), Color("#647578"), 1.0)
	_world_rect(18, 96, 2, 15, Color("#8a7658"))
	_world_rect(58, 96, 2, 15, Color("#8a7658"))
	_world_rect(23, 105, 6, 2, Color("#e2ad64"))
	# Tool bay: pegboard, hanging tools, welding sparks and workbench.
	_world_rect(70, 95, 60, 18, Color("#132631"))
	_world_rect(73, 98, 54, 12, Color("#1a313b"))
	for x in [78, 90, 102, 114]:
		_world_rect(x, 98, 2, 7, Color("#8e9a85"))
		_world_rect(x - 2, 103, 6, 1, Color("#c28e5e"))
	_world_rect(72, 108, 55, 3, Color("#b27a51"))
	_world_rect(82, 89, 22, 4, Color("#182e38"))
	_world_rect(84, 90, 3, 5, Color("#d28b55"))
	_world_rect(96, 90, 2, 4, Color("#62c6b7"))
	# Sign frame and lettering panel.
	_world_rect(18, 58, 116, 12, Color("#0c2632"))
	_world_rect(20, 59, 112, 9, Color("#174b55"))
	_world_rect(20, 59, 112, 1, Color("#75d5c8"))
	_world_text(28, 66, "TIDE / REPAIR", Color("#d6eee0"), 8)
	# Exterior power box, pipes and a practical wall lamp.
	_world_rect(136, 78, 4, 36, Color("#101b24"))
	_world_rect(137, 81, 2, 12, Color("#69827d"))
	_world_rect(133, 94, 7, 12, Color("#495f60"))
	_world_rect(135, 96, 3, 3, Color("#63d1bc"))
	_world_rect(12, 83, 3, 30, Color("#52676a"))
	_world_rect(10, 82, 7, 2, Color("#94a18e"))
	_world_rect(127, 72, 5, 3, Color("#f2b879"))


func _draw_night_market() -> void:
	# Warm center piece: deep shop interior, awning, lanterns, counters and wares.
	_world_polygon([Vector2(327, 55), Vector2(350, 48), Vector2(350, 115), Vector2(327, 120)],
		Color("#241f2b"))
	_world_rect(163, 57, 168, 61, Color("#332c35"))
	_world_rect(168, 62, 158, 52, Color("#4a3940"))
	_world_polygon([Vector2(160, 61), Vector2(176, 49), Vector2(346, 49), Vector2(330, 61)],
		Color("#60434a"))
	_world_rect(176, 50, 151, 4, Color("#dcaa77"))
	_world_rect(174, 55, 154, 3, Color("#241f2b"))
	_draw_wall_texture(171, 64, 153, 48, 2)
	# Recessed interior with shelves and individually lit jars.
	_world_rect(178, 73, 139, 38, Color("#151c29"))
	_world_rect(183, 77, 129, 30, Color("#352b31"))
	_world_rect(183, 83, 129, 2, Color("#b36e50"))
	_world_rect(183, 84, 129, 1, Color("#e4a46c"))
	for x in [190, 208, 229, 250, 271, 292]:
		_world_rect(x, 88, 7, 10, Color("#68504a"))
		_world_rect(x + 1, 86, 5, 3, Color("#d39b61"))
		_world_rect(x + 2, 91, 3, 4, Color("#e2c18c"))
		_world_rect(x + 2, 96, 3, 1, Color("#513d3a"))
	# Signboard with bilingual shop identity and a proper frame.
	_world_rect(193, 57, 110, 15, Color("#141e29"))
	_world_rect(196, 59, 104, 11, Color("#673b43"))
	_world_rect(196, 59, 104, 1, Color("#f1c184"))
	_world_rect(196, 69, 104, 1, Color("#9b6b57"))
	_world_text(207, 67, "潮 汐 夜 市", Color("#ffe0a8"), 8)
	# Individually cut awning panels with scalloped lower edges.
	for i in range(9):
		var ax := 169.0 + float(i * 18)
		var stripe := Color("#b85f4d") if i % 2 == 0 else Color("#50404a")
		_world_rect(ax, 73, 18, 8, stripe)
		_world_rect(ax + 1, 73, 16, 1, Color("#e4a16b"))
		_world_polygon([Vector2(ax, 81), Vector2(ax + 18, 81),
			Vector2(ax + 15, 86), Vector2(ax + 9, 88), Vector2(ax + 3, 86)], stripe)
		_world_rect(ax + 7, 83, 2, 2, Color("#efc78e"))
	# Serving counter: layered wood top, steel edge, stools and food trays.
	_world_rect(171, 103, 156, 11, Color("#1a222b"))
	_world_rect(171, 102, 156, 3, Color("#9a6249"))
	_world_rect(171, 101, 156, 2, Color("#e0a36e"))
	for x in [180, 211, 244, 276, 308]:
		_world_rect(x, 94, 10, 6, Color("#57443e"))
		_world_rect(x + 1, 95, 8, 2, Color("#e2b57b"))
		_world_rect(x + 2, 97, 6, 2, Color("#8d5945"))
	# Steam vents, hanging lanterns, paper tags and overhead wiring.
	for x in [187.0, 246.0, 316.0]:
		_world_line(x, 70, x, 78, Color("#97745f"), 1.0)
		_world_rect(x - 3, 77, 7, 7, Color("#a95f45"))
		_world_rect(x - 1, 78, 3, 5, Color("#ffe0a0"))
		_world_rect(x - 4, 76, 9, 1, Color("#f7bd76"))
	_world_rect(236, 90, 2, 6, Color("#d9d2b5"))
	_world_rect(234, 92, 6, 2, Color("#d9d2b5"))
	_world_line(300, 53, 315, 69, Color("#88756b"), 1.0)
	_world_rect(311, 67, 6, 8, Color("#d8a66f"))


func _draw_clinic() -> void:
	# Cool medical facade with recessed doors, translucent windows and pipework.
	_world_polygon([Vector2(511, 63), Vector2(532, 55), Vector2(532, 116), Vector2(511, 120)],
		Color("#10232e"))
	_world_rect(357, 61, 155, 56, Color("#233f4a"))
	_world_rect(362, 66, 146, 47, Color("#315862"))
	_world_polygon([Vector2(355, 63), Vector2(371, 54), Vector2(527, 54), Vector2(511, 63)],
		Color("#3d6068"))
	_world_rect(371, 58, 138, 3, Color("#9ad9d2"))
	_draw_wall_texture(367, 66, 137, 46, 3)
	# Upper translucent windows.
	_draw_window(372, 75, 42, 22, Color("#75bcb8"))
	_draw_window(421, 75, 38, 22, Color("#8bc9bd"))
	_draw_window(466, 75, 34, 22, Color("#679f9f"))
	# Entrance with a lit glass door and side transom.
	_world_rect(375, 100, 43, 15, Color("#0e1e2b"))
	_world_rect(378, 102, 37, 12, Color("#397a7c"))
	_world_rect(380, 103, 15, 10, Color("#69a9a2"))
	_world_rect(398, 103, 14, 10, Color("#244c5b"))
	_world_rect(396, 103, 1, 11, Color("#c2ddd0"))
	_world_rect(409, 107, 2, 2, Color("#e3c389"))
	# Medical cross, status strips and a narrow illuminated sign.
	_world_rect(469, 59, 33, 11, Color("#102f3d"))
	_world_rect(482, 60, 5, 9, Color("#d66f75"))
	_world_rect(479, 63, 11, 3, Color("#d66f75"))
	_world_rect(490, 63, 8, 2, Color("#b4ebe0"))
	_world_rect(490, 67, 8, 1, Color("#b4ebe0"))
	# Exterior medical waste box and emergency conduit.
	_world_rect(488, 101, 14, 13, Color("#182e39"))
	_world_rect(490, 103, 10, 9, Color("#6b8a83"))
	_world_rect(493, 105, 4, 2, Color("#d06d71"))
	_world_rect(501, 78, 3, 37, Color("#708d87"))
	_world_rect(499, 77, 7, 2, Color("#a3c4b6"))


func _draw_cargo_dock() -> void:
	# Corrugated cargo container with perspective end panel and locking bars.
	_world_polygon([Vector2(626, 70), Vector2(640, 64), Vector2(640, 116), Vector2(626, 120)],
		Color("#182b36"))
	_world_rect(529, 66, 99, 52, Color("#304954"))
	_world_rect(534, 71, 88, 42, Color("#45616a"))
	_world_rect(534, 71, 88, 2, Color("#87948a"))
	_world_rect(534, 111, 88, 2, Color("#1a2b35"))
	for x in range(538, 621, 8):
		_world_rect(float(x), 74, 2, 34, Color("#71817d"))
		_world_rect(float(x) + 2.0, 74, 1, 34, Color("#334c57"))
	_world_rect(542, 79, 71, 2, Color("#9b9b81"))
	_world_rect(542, 101, 71, 2, Color("#8b927c"))
	_world_rect(542, 83, 2, 16, Color("#283f4c"))
	_world_rect(610, 83, 2, 16, Color("#283f4c"))
	_world_rect(549, 87, 50, 10, Color("#283e48"))
	_world_text(556, 95, "N-17 / COLD", Color("#f0c58a"), 7)
	# Corner castings, security seal and hanging chain.
	for x in [531, 620]:
		_world_rect(x, 67, 5, 6, Color("#9a9b82"))
		_world_rect(x, 110, 5, 7, Color("#9a9b82"))
	_world_rect(602, 99, 4, 9, Color("#d26d61"))
	_world_line(604, 108, 612, 119, Color("#b69b78"), 1.0)


func _draw_overhead_cables() -> void:
	for x in [46.0, 118.0, 203.0, 329.0, 452.0, 588.0]:
		_world_rect(x, 25, 2, 29, Color("#566d72"))
		_world_rect(x - 5, 30, 12, 2, Color("#566d72"))
		_world_rect(x - 1, 51, 4, 2, Color("#8c8b76"))
		_world_line(x + 1, 30, x + 1, 33, Color("#c6a078"), 1.0)
	_world_line(0, 45, WORLD_WIDTH, 54, Color("#273e4a"), 1.0)
	_world_line(0, 48, WORLD_WIDTH, 57, Color("#152d3b"), 1.0)
	_world_line(0, 51, WORLD_WIDTH, 61, Color("#203946"), 1.0)


func _draw_street_plane() -> void:
	# Sidewalk slabs, curb cuts, wet asphalt, drains and reflective road paint.
	_world_rect(0, 116, WORLD_WIDTH, 13, Color("#3c4b4c"))
	_world_rect(0, 116, WORLD_WIDTH, 2, Color("#8b9486"))
	_world_rect(0, 119, WORLD_WIDTH, 1, Color("#1b3039"))
	for x in range(0, int(WORLD_WIDTH), 32):
		_world_line(float(x), 120, float(x + 8), 128, Color("#58645e"), 1.0)
		_world_line(float(x + 8), 128, float(x + 32), 128, Color("#253b43"), 1.0)
	_world_rect(0, 129, WORLD_WIDTH, 51, Color("#101c28"))
	_draw_ground_dual_grid()
	_world_rect(0, 129, WORLD_WIDTH, 2, Color("#263e48"))
	# Asphalt pixel grain, sparse and deterministic.
	for i in range(150):
		var gx := float((i * 37 + 13) % int(WORLD_WIDTH))
		var gy := float(133 + (i * 17) % 43)
		var grain := Color("#192a35") if i % 3 != 0 else Color("#263e47")
		_world_rect(gx, gy, 1.0 + float(i % 4), 1.0, grain)
	# Drain channel and repeating iron grates.
	_world_rect(0, 157, WORLD_WIDTH, 4, Color("#07131d"))
	_world_rect(0, 157, WORLD_WIDTH, 1, Color("#49616a"))
	for x in range(4, int(WORLD_WIDTH), 14):
		_world_rect(float(x), 158, 2, 3, Color("#354e58"))
	# Manhole, lane markings, and puddle reflections with broken highlights.
	_world_rect(58, 143, 28, 8, Color("#080f19"))
	_world_rect(61, 144, 22, 5, Color("#293d47"))
	_world_rect(64, 145, 16, 2, Color("#52656a"))
	_world_rect(66, 149, 12, 1, Color("#162d39"))
	for x in [26.0, 112.0, 196.0, 285.0, 373.0, 482.0, 556.0]:
		var reflect := Color("#2d8b91") if int(x) % 2 == 0 else Color("#a05b60")
		_world_rect(x, 145.0 + float(int(x) % 5), 21.0, 1.0, reflect)
		_world_rect(x + 9.0, 149.0 + float(int(x) % 4), 13.0, 1.0, Color("#35636a"))
		_world_rect(x + 3.0, 152.0, 4.0, 1.0, Color("#8eb2a8"))
	# Bollards, street bins, signal boxes and lamp bases.
	for x in [16.0, 159.0, 348.0, 526.0, 622.0]:
		_world_rect(x, 105, 4, 28, Color("#293d46"))
		_world_rect(x - 2, 104, 8, 3, Color("#9d9b7e"))
		_world_rect(x, 109, 2, 16, Color("#617674"))
	for x in [22.0, 146.0, 352.0, 544.0, 600.0]:
		_world_rect(x, 120, 12, 10, Color("#342f30"))
		_world_rect(x + 2, 122, 8, 6, Color("#8a654b"))
		_world_rect(x + 3, 123, 5, 1, Color("#d0a06b"))
	# Rain streaks begin behind the playable actors and continue through foreground.
func _draw_wall_texture(x: float, y: float, width: float, height: float, seed: int) -> void:
	for row in range(0, int(height), 7):
		for column in range(0, int(width), 13):
			var index := (column * 3 + row * 5 + seed * 11) % 9
			if index == 0 or index == 5:
				_world_rect(x + float(column), y + float(row), 5, 1, Color("#52666a"))
			elif index == 2:
				_world_rect(x + float(column) + 2.0, y + float(row) + 2.0, 2, 2, Color("#182f3b"))
			elif index == 7:
				_world_rect(x + float(column) + 5.0, y + float(row) + 1.0, 3, 1, Color("#9a7058"))


func _draw_window(x: float, y: float, width: float, height: float, glow: Color) -> void:
	_world_rect(x, y, width, height, Color("#0b1722"))
	_world_rect(x + 2.0, y + 2.0, width - 4.0, height - 4.0, Color("#28505b"))
	_world_rect(x + 3.0, y + 3.0, width - 6.0, height - 7.0, glow)
	_world_rect(x + 3.0, y + 3.0, width - 6.0, 1, Color("#c0d6be"))
	_world_rect(x + 3.0, y + height - 5.0, width - 6.0, 1, Color("#182f3c"))
	_world_rect(x + width * 0.5, y + 2.0, 1, height - 4.0, Color("#203d4a"))
	_world_rect(x + 2.0, y + height * 0.63, width - 4.0, 1, Color("#203d4a"))
	_world_rect(x + 4.0, y + 4.0, maxf(2.0, width * 0.18), 1, Color("#d6d8b0"))


func _world_polygon(points: Array, color: Color) -> void:
	var screen_points := PackedVector2Array()
	for point in points:
		var world_point: Vector2 = point
		screen_points.append(Vector2(world_point.x - _camera_x, world_point.y))
	draw_colored_polygon(screen_points, color)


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


func _build_character_textures() -> void:
	for role in PixelCharacterAtlas.roles():
		var frames: Array = []
		var palette := _character_palette(String(role))
		for frame_index in range(4):
			frames.append(PixelCharacterAtlas.build_texture(String(role), float(frame_index), palette))
		_character_textures[String(role)] = frames


func _character_palette(role: String) -> Dictionary:
	# All ImageTexture pixels use the locked eight-color NEON EDEN palette.
	var palette := {
		"O": Color("#0B0E17"), "H": Color("#151B2B"), "h": Color("#232D42"),
		"S": Color("#FFB800"), "s": Color("#2A153D"), "e": Color("#0B0E17"),
		"N": Color("#232D42"), "C": Color("#0D3B4C"), "c": Color("#151B2B"),
		"T": Color("#00F0FF"), "t": Color("#00F0FF"), "P": Color("#151B2B"),
		"p": Color("#0B0E17"), "B": Color("#0B0E17"), "b": Color("#232D42"),
		"M": Color("#00F0FF"), "m": Color("#0D3B4C"), "A": Color("#FFB800"),
		"a": Color("#2A153D"), "V": Color("#2A153D"), "v": Color("#151B2B")
	}
	match role:
		"player":
			palette["H"] = Color("#151B2B")
			palette["C"] = Color("#0D3B4C")
			palette["c"] = Color("#151B2B")
			palette["T"] = Color("#00F0FF")
			palette["t"] = Color("#00F0FF")
			palette["M"] = Color("#00F0FF")
			palette["m"] = Color("#0D3B4C")
			palette["A"] = Color("#FFB800")
		"kai":
			palette["H"] = Color("#232D42")
			palette["h"] = Color("#0D3B4C")
			palette["C"] = Color("#2A153D")
			palette["c"] = Color("#151B2B")
			palette["T"] = Color("#FF0055")
			palette["t"] = Color("#FF0055")
			palette["A"] = Color("#FFB800")
			palette["M"] = Color("#00F0FF")
		"auntie":
			palette["H"] = Color("#2A153D")
			palette["h"] = Color("#151B2B")
			palette["C"] = Color("#FF0055")
			palette["c"] = Color("#2A153D")
			palette["T"] = Color("#FFB800")
			palette["t"] = Color("#FFB800")
			palette["P"] = Color("#2A153D")
			palette["p"] = Color("#151B2B")
			palette["A"] = Color("#FFB800")
			palette["M"] = Color("#00F0FF")
		"doctor":
			palette["H"] = Color("#232D42")
			palette["h"] = Color("#0D3B4C")
			palette["C"] = Color("#232D42")
			palette["c"] = Color("#151B2B")
			palette["T"] = Color("#00F0FF")
			palette["t"] = Color("#00F0FF")
			palette["P"] = Color("#151B2B")
			palette["p"] = Color("#0B0E17")
			palette["A"] = Color("#FF0055")
			palette["M"] = Color("#FFB800")
			palette["m"] = Color("#0D3B4C")
	return palette


func _draw_sprite(position_world: Vector2, role: String, animation_phase: float) -> void:
	if not _character_textures.has(role):
		return
	var frames: Array = _character_textures[role]
	var frame_index := posmod(floori(animation_phase), frames.size())
	var texture := frames[frame_index] as Texture2D
	if texture == null:
		return
	var base := Vector2(round(position_world.x) - 13.0 - _camera_x,
		round(position_world.y) - 38.0)
	# High-density 52x76 source is rendered at half local size; root transform
	# maps it to the original world footprint without losing native pixel detail.
	draw_rect(Rect2(Vector2(base.x + 4.0, base.y + 36.0), Vector2(18.0, 3.0)),
		Color(0.015, 0.025, 0.04, 0.68))
	StackedPixelSprite.draw_stacked_texture(self, texture, base, 2,
		Vector2(0.5, 0.5), Color("#17222b"), 0.5)
	draw_texture_rect(texture, Rect2(base, Vector2(26.0, 38.0)), false)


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
	# All player status and transient text is drawn by RainportHighResolutionHUD.
	pass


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
	_update_high_resolution_hud()
	queue_redraw()
