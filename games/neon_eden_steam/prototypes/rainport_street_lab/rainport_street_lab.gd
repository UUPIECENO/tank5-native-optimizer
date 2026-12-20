extends Node2D
## Rainport main-street art lab.
## Pure Godot 4.8 2D drawing: 64x32 isometric pavement, cached pixel sprites,
## FastNoiseLite puddle mask, screen-space water reflections and layered GPUParticles2D.

const VIEW := Vector2(640.0, 360.0)
const ISO_X := 32.0
const ISO_Y := 16.0
const PixelAtlas = preload("res://scripts/pixel_character_atlas.gd")
const StackedSprite = preload("res://scripts/stacked_pixel_sprite.gd")
const PuddleShader = preload("res://prototypes/rainport_street_lab/puddle_reflection.gdshader")

const PALETTE := {
	"O": Color("#0B0E17"), "H": Color("#151B2B"), "h": Color("#232D42"),
	"S": Color("#FFB800"), "s": Color("#2A153D"), "e": Color("#0B0E17"),
	"N": Color("#232D42"), "C": Color("#0D3B4C"), "c": Color("#151B2B"),
	"T": Color("#00F0FF"), "t": Color("#00F0FF"), "P": Color("#151B2B"),
	"p": Color("#0B0E17"), "B": Color("#0B0E17"), "b": Color("#232D42"),
	"M": Color("#00F0FF"), "m": Color("#0D3B4C"), "A": Color("#FFB800"),
	"a": Color("#2A153D"), "V": Color("#2A153D"), "v": Color("#151B2B")
}

var _actor_textures: Dictionary = {}
var _noise := FastNoiseLite.new()
var _time := 0.0
var _puddle_sprite: Sprite2D
var _steam_particle: GPUParticles2D
var _world_environment: WorldEnvironment
var _puddle_centers: Array[Vector2] = []
var _puddle_polygons: Array[PackedVector2Array] = []
var _neon_light_nodes: Array[PointLight2D] = []
var _neon_light_positions: Array[Vector2] = []
var _environment_modulate: CanvasModulate
var _rain_streak_texture: Texture2D
var _static_background_texture: ImageTexture
@export var static_bake_only := false


class MinimalStreetHUD extends Control:
	func _ready() -> void:
		mouse_filter = Control.MOUSE_FILTER_IGNORE
		set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)

	func _draw() -> void:
		# One unobtrusive life bar; no mission panel, dialogue box or button strip.
		draw_rect(Rect2(18.0, 18.0, 148.0, 3.0), Color("#0B0E17"))
		draw_rect(Rect2(18.0, 18.0, 132.0, 2.0), Color("#FF0055"))


func _ready() -> void:
	texture_filter = CanvasItem.TEXTURE_FILTER_NEAREST
	if static_bake_only:
		_generate_puddle_geometry()
		set_process(false)
		queue_redraw()
		return
	_build_actor_textures()
	_setup_world_environment()
	_setup_neon_lights()
	_setup_weather_particles()
	_setup_puddle_reflection()
	_setup_minimal_hud()
	set_process(true)
	_bake_static_background()
	queue_redraw()


func _bake_static_background() -> void:
	# Bake the fixed street architecture once and retain an ImageTexture.
	var bake_viewport := SubViewport.new()
	bake_viewport.name = "RainportStaticBakeViewport"
	bake_viewport.size = Vector2i(int(VIEW.x), int(VIEW.y))
	bake_viewport.transparent_bg = false
	bake_viewport.use_hdr_2d = true
	bake_viewport.render_target_update_mode = SubViewport.UPDATE_ONCE
	add_child(bake_viewport)
	var renderer := Node2D.new()
	renderer.name = "RainportStaticRenderer"
	renderer.set_script(get_script())
	renderer.set("static_bake_only", true)
	bake_viewport.add_child(renderer)
	await get_tree().process_frame
	await RenderingServer.frame_post_draw
	var bake_texture := bake_viewport.get_texture()
	if bake_texture == null:
		push_warning("Rainport static background bake failed; using live draw fallback.")
		bake_viewport.queue_free()
		return
	var baked_image := bake_texture.get_image()
	if baked_image == null or baked_image.is_empty():
		push_warning("Rainport static background image is empty; using live draw fallback.")
		bake_viewport.queue_free()
		return
	# Retain HDR overbright neon pixels in a half-float texture so the parent glow pass can bloom them.
	baked_image.convert(Image.FORMAT_RGBAH)
	_static_background_texture = ImageTexture.create_from_image(baked_image)
	var background := Sprite2D.new()
	background.name = "CachedRainportStreetBackground"
	background.texture = _static_background_texture
	background.centered = true
	background.position = VIEW * 0.5
	background.texture_filter = CanvasItem.TEXTURE_FILTER_NEAREST
	background.z_index = -10
	add_child(background)
	bake_viewport.queue_free()
	queue_redraw()


func get_demo_status() -> Dictionary:
	return {
		"renderer": "2D",
		"projection": "isometric_2_to_1",
		"tile_size": Vector2i(64, 32),
		"puddle_noise": "FastNoiseLite",
		"reflection_shader": _puddle_sprite != null,
		"weather_layers": 3,
		"npc_count": 2,
		"player_present": _actor_textures.has("player"),
		"hot_soup_stall": true,
		"data_terminal": true,
		"world_environment_glow": _world_environment != null,
		"canvas_modulate": _environment_modulate != null,
		"point_light_count": _neon_light_nodes.size(),
		"three_face_buildings": true,
		"dynamic_character_scarf": true,
		"contact_shadows": true,
		"rain_splash_rings": true,
		"static_background_cached": _static_background_texture != null
	}


func _process(delta: float) -> void:
	_time += delta
	queue_redraw()


func _build_actor_textures() -> void:
	for role in ["player", "kai", "auntie"]:
		var frames: Array[Texture2D] = []
		for frame_index in range(4):
			var texture := PixelAtlas.build_texture(role, float(frame_index), PALETTE)
			if texture != null:
				frames.append(texture)
		_actor_textures[role] = frames


func _setup_world_environment() -> void:
	_environment_modulate = CanvasModulate.new()
	_environment_modulate.name = "DeepBlueNightCanvasModulate"
	_environment_modulate.color = Color("#3A4666")
	add_child(_environment_modulate)
	var environment := Environment.new()
	environment.background_mode = Environment.BG_CANVAS
	environment.glow_enabled = true
	environment.glow_intensity = 0.92
	environment.glow_bloom = 0.12
	environment.glow_hdr_threshold = 1.0
	environment.glow_hdr_scale = 1.0
	environment.glow_hdr_luminance_cap = 8.0
	_world_environment = WorldEnvironment.new()
	_world_environment.name = "RainportWorldEnvironment2D"
	_world_environment.environment = environment
	add_child(_world_environment)
	get_viewport().use_hdr_2d = true


func _create_radial_light_texture(size: int) -> Texture2D:
	var image := Image.create(size, size, false, Image.FORMAT_RGBA8)
	var center := float(size - 1) * 0.5
	var radius := maxf(1.0, center)
	for y in range(size):
		for x in range(size):
			var distance := Vector2(float(x) - center, float(y) - center).length() / radius
			var alpha := pow(maxf(0.0, 1.0 - distance), 1.28)
			image.set_pixel(x, y, Color(1.0, 1.0, 1.0, alpha))
	return ImageTexture.create_from_image(image)


func _setup_neon_lights() -> void:
	var texture := _create_radial_light_texture(128)
	var lights: Array[Dictionary] = [
		# Broad warm pool over the soup counter, pavement and nearby actors.
		{"position": _iso(Vector2(0.45, -1.35)) + Vector2(0.0, -19.0),
			"color": Color("#FFB800"), "energy": 1.45, "scale": 2.25},
		{"position": _iso(Vector2(3.5, -1.0)) + Vector2(0.0, -20.0),
			"color": Color("#FFB800"), "energy": 0.95, "scale": 1.9},
		# Wide, cool environmental fill reveals the steel planes without erasing the night.
		{"position": Vector2(320.0, 152.0), "color": Color("#7691BB"),
			"energy": 0.95, "scale": 5.2},
		# Cyan repair-shop lettering, clinic marker and data-terminal screen.
		{"position": Vector2(214.0, 103.0), "color": Color("#00F0FF"),
			"energy": 1.1, "scale": 2.35},
		{"position": _iso(Vector2(3.65, -0.15)) + Vector2(0.0, -57.0),
			"color": Color("#00F0FF"), "energy": 1.0, "scale": 2.3},
		{"position": _iso(Vector2(0.9, 0.75)) + Vector2(0.0, -18.0),
			"color": Color("#00F0FF"), "energy": 0.95, "scale": 1.55},
		# Magenta awning edge and distant vertical signage.
		{"position": _iso(Vector2(0.45, -1.35)) + Vector2(-39.0, -22.0),
			"color": Color("#FF0055"), "energy": 0.82, "scale": 1.85},
		{"position": Vector2(500.0, 120.0), "color": Color("#FF0055"),
			"energy": 0.82, "scale": 2.0}
	]
	for entry in lights:
		var light := PointLight2D.new()
		light.name = "PointLight_%s" % _neon_light_nodes.size()
		light.texture = texture
		light.texture_scale = float(entry["scale"])
		light.texture_filter = CanvasItem.TEXTURE_FILTER_LINEAR
		light.color = entry["color"]
		light.energy = float(entry["energy"])
		light.position = entry["position"]
		light.shadow_enabled = false
		add_child(light)
		_neon_light_nodes.append(light)
		_neon_light_positions.append(Vector2(entry["position"]))

func _create_rain_streak_texture() -> Texture2D:
	var image := Image.create(5, 14, false, Image.FORMAT_RGBA8)
	image.fill(Color(1.0, 1.0, 1.0, 0.0))
	for y in range(14):
		var center_x := 1 + int(float(y) / 7.0)
		var fade := 0.35 + 0.65 * (1.0 - float(y) / 14.0)
		for x in range(5):
			var distance := absf(float(x - center_x))
			if distance <= 1.0:
				image.set_pixel(x, y, Color(0.78, 0.93, 1.0, fade * (1.0 - distance * 0.48)))
	return ImageTexture.create_from_image(image)


func _make_rain_layer(layer_name: String, amount_value: int, speed_min: float,
		speed_max: float, alpha: float, particle_scale: float) -> GPUParticles2D:
	var particles := GPUParticles2D.new()
	particles.name = layer_name
	particles.texture = _rain_streak_texture
	particles.amount = amount_value
	particles.lifetime = 2.6
	particles.preprocess = 2.2
	particles.position = VIEW * 0.5
	particles.emitting = true
	var material := ParticleProcessMaterial.new()
	material.emission_shape = ParticleProcessMaterial.EMISSION_SHAPE_BOX
	material.emission_box_extents = Vector3(360.0, 220.0, 0.0)
	material.direction = Vector3(0.38, 1.0, 0.0)
	material.spread = 3.0
	material.gravity = Vector3(22.0, 88.0, 0.0)
	material.initial_velocity_min = speed_min
	material.initial_velocity_max = speed_max
	material.scale_min = particle_scale * 0.9
	material.scale_max = particle_scale * 1.35
	material.color = Color(0.72, 0.91, 1.0, alpha)
	particles.process_material = material
	particles.local_coords = true
	add_child(particles)
	return particles


func _setup_weather_particles() -> void:
	_rain_streak_texture = _create_rain_streak_texture()
	_make_rain_layer("RainBackground", 160, 75.0, 105.0, 0.20, 0.65)
	_make_rain_layer("RainMidground", 220, 115.0, 155.0, 0.34, 0.9)
	_make_rain_layer("RainForeground", 130, 175.0, 225.0, 0.48, 1.15)
	_steam_particle = GPUParticles2D.new()
	_steam_particle.name = "HotSoupSteam"
	_steam_particle.position = _iso(Vector2(0.45, -1.25)) + Vector2(0.0, -30.0)
	_steam_particle.amount = 20
	_steam_particle.lifetime = 2.2
	_steam_particle.preprocess = 1.8
	_steam_particle.emitting = true
	var steam_material := ParticleProcessMaterial.new()
	steam_material.emission_shape = ParticleProcessMaterial.EMISSION_SHAPE_POINT
	steam_material.direction = Vector3(-0.12, -1.0, 0.0)
	steam_material.spread = 18.0
	steam_material.gravity = Vector3(-1.0, -9.0, 0.0)
	steam_material.initial_velocity_min = 8.0
	steam_material.initial_velocity_max = 19.0
	steam_material.scale_min = 0.55
	steam_material.scale_max = 1.1
	steam_material.color = Color(0.92, 0.95, 0.96, 0.24)
	_steam_particle.process_material = steam_material
	add_child(_steam_particle)


func _generate_puddle_geometry() -> void:
	_noise.seed = 87021
	_noise.noise_type = FastNoiseLite.TYPE_SIMPLEX
	_noise.frequency = 0.026
	_noise.fractal_octaves = 3
	_noise.fractal_lacunarity = 2.0
	_puddle_centers = [Vector2(112.0, 276.0), Vector2(330.0, 318.0), Vector2(520.0, 284.0)]
	var radii := [Vector2(48.0, 15.0), Vector2(68.0, 19.0), Vector2(43.0, 14.0)]
	_puddle_polygons.clear()
	for puddle_index in range(_puddle_centers.size()):
		var center: Vector2 = _puddle_centers[puddle_index]
		var radius: Vector2 = radii[puddle_index]


func _setup_puddle_reflection() -> void:
	_generate_puddle_geometry()
	var radii := [Vector2(48.0, 15.0), Vector2(68.0, 19.0), Vector2(43.0, 14.0)]
	var mask := Image.create(int(VIEW.x), int(VIEW.y), false, Image.FORMAT_RGBA8)
	mask.fill(Color(0.0, 0.0, 0.0, 0.0))
	for puddle_index in range(_puddle_centers.size()):
		var center: Vector2 = _puddle_centers[puddle_index]
		var radius: Vector2 = radii[puddle_index]
		var polygon := PackedVector2Array()
		for index in range(40):
			var angle := TAU * float(index) / 40.0
			var nx := cos(angle)
			var ny := sin(angle)
			var edge_noise := _noise.get_noise_2d(
				center.x + nx * radius.x, center.y + ny * radius.y
			)
			var scale_factor := 0.86 + (edge_noise + 1.0) * 0.12
			polygon.append(center + Vector2(nx * radius.x * scale_factor,
				ny * radius.y * scale_factor))
		_puddle_polygons.append(polygon)
		for y in range(maxi(0, int(center.y - radius.y - 3.0)),
				mini(int(VIEW.y), int(center.y + radius.y + 4.0))):
			for x in range(maxi(0, int(center.x - radius.x - 3.0)),
					mini(int(VIEW.x), int(center.x + radius.x + 4.0))):
				var dx := (float(x) - center.x) / radius.x
				var dy := (float(y) - center.y) / radius.y
				var dist := dx * dx + dy * dy
				var edge_noise := _noise.get_noise_2d(float(x), float(y)) * 0.22
				if dist < 0.78 + edge_noise:
					var alpha := clampf(0.5 + (0.78 + edge_noise - dist), 0.0, 0.86)
					mask.set_pixel(x, y, Color("#0B0E17", alpha))
	var mask_texture := ImageTexture.create_from_image(mask)
	_puddle_sprite = Sprite2D.new()
	_puddle_sprite.name = "NoisePuddleReflectionLayer"
	_puddle_sprite.texture = mask_texture
	_puddle_sprite.position = VIEW * 0.5
	_puddle_sprite.texture_filter = CanvasItem.TEXTURE_FILTER_NEAREST
	var material := ShaderMaterial.new()
	material.shader = PuddleShader
	material.set_shader_parameter("waterline", 0.68)
	material.set_shader_parameter("reflection_strength", 0.58)
	material.set_shader_parameter("wave_pixels", 3.0)
	_puddle_sprite.material = material
	add_child(_puddle_sprite)

func _setup_minimal_hud() -> void:
	var layer := CanvasLayer.new()
	layer.name = "NativeResolutionHUD"
	layer.layer = 30
	add_child(layer)
	var hud := MinimalStreetHUD.new()
	hud.name = "MinimalStreetHUD"
	layer.add_child(hud)


func _iso(point: Vector2) -> Vector2:
	return Vector2(320.0 + (point.x - point.y) * ISO_X,
		180.0 + (point.x + point.y) * ISO_Y)


func _draw() -> void:
	if static_bake_only:
		_draw_static_world()
		return
	if _static_background_texture == null:
		_draw_static_world()
	_draw_actors()
	_draw_live_weather_effects()


func _draw_live_weather_effects() -> void:
	# The hand-drawn streaks are a crisp foreground layer; GPU layers provide depth/parallax.
	for index in range(54):
		var speed := 18.0 + float(index % 5) * 5.0
		var x := float(posmod(index * 71 + int(_time * speed), 660)) - 10.0
		var y := float(posmod(index * 43 + int(_time * (speed * 1.45)), 380)) - 10.0
		var length := 5.0 + float(index % 3) * 2.0
		var alpha := 0.13 + float(index % 4) * 0.04
		draw_line(Vector2(x, y), Vector2(x + 2.8, y + length),
			Color(0.55, 0.88, 1.0, alpha), 1.0)
	# Expanding rain rings live on the road plane and fade out before the next impact.
	for index in range(12):
		var phase := fposmod(_time * 0.72 + float(index) * 0.173, 1.0)
		var center := Vector2(24.0 + float((index * 83 + 41) % 592),
			252.0 + float((index * 37) % 94))
		var radius_x := lerpf(1.5, 7.0, phase)
		var radius_y := lerpf(0.7, 2.8, phase)
		var ring := _ellipse(center, radius_x, radius_y)
		draw_polyline(ring, Color(0.72, 0.94, 1.0, 0.72 * (1.0 - phase)), 1.0)


func _draw_static_world() -> void:
	draw_rect(Rect2(Vector2.ZERO, VIEW), Color("#0B0E17"))
	_draw_harbor_silhouette()
	_draw_asphalt()
	_draw_repair_building()
	_draw_hot_soup_stall()
	_draw_clinic_building()
	_draw_props_and_terminal()


func _draw_harbor_silhouette() -> void:
	# Deep layered port skyline: building masses replace empty horizontal bands.
	draw_rect(Rect2(0.0, 0.0, VIEW.x, 168.0), Color("#0B0E17"))
	for haze in range(4):
		var y := 24.0 + float(haze) * 28.0
		draw_line(Vector2(0.0, y), Vector2(VIEW.x, y),
			Color("#0D3B4C", 0.08 + float(haze) * 0.015), 2.0)
	var skyline: Array[Dictionary] = [
		{"x": -12.0, "w": 62.0, "h": 74.0, "c": Color("#151B2B")},
		{"x": 48.0, "w": 45.0, "h": 58.0, "c": Color("#2A153D")},
		{"x": 102.0, "w": 78.0, "h": 91.0, "c": Color("#151B2B")},
		{"x": 190.0, "w": 54.0, "h": 65.0, "c": Color("#232D42")},
		{"x": 249.0, "w": 76.0, "h": 84.0, "c": Color("#151B2B")},
		{"x": 337.0, "w": 52.0, "h": 58.0, "c": Color("#2A153D")},
		{"x": 392.0, "w": 72.0, "h": 96.0, "c": Color("#151B2B")},
		{"x": 475.0, "w": 58.0, "h": 71.0, "c": Color("#232D42")},
		{"x": 538.0, "w": 78.0, "h": 88.0, "c": Color("#151B2B")},
		{"x": 608.0, "w": 48.0, "h": 61.0, "c": Color("#2A153D")}
	]
	for building_index in range(skyline.size()):
		var building: Dictionary = skyline[building_index]
		var bx := float(building["x"])
		var bw := float(building["w"])
		var bh := float(building["h"])
		var top_y := 122.0 - bh
		var wall_color: Color = building["c"]
		# Three distinct orthographic planes: lit roof, main wall and deep return wall.
		var roof := PackedVector2Array([
			Vector2(bx, top_y + 8.0), Vector2(bx + 10.0, top_y),
			Vector2(bx + bw, top_y + 5.0), Vector2(bx + bw - 9.0, top_y + 13.0)
		])
		draw_colored_polygon(roof, Color("#2B364E"))
		draw_rect(Rect2(bx + 4.0, top_y + 10.0, bw - 12.0, bh - 2.0), Color("#1E2638"))
		draw_colored_polygon(PackedVector2Array([
			Vector2(bx + bw - 9.0, top_y + 13.0), Vector2(bx + bw, top_y + 5.0),
			Vector2(bx + bw, top_y + bh + 8.0), Vector2(bx + bw - 9.0, top_y + bh + 8.0)
		]), Color("#111622"))
		draw_line(roof[0], roof[1], Color("#4A608A"), 1.0)
		draw_line(roof[1], roof[2], Color("#4A608A"), 1.0)
		draw_line(roof[2], roof[3], Color("#4A608A"), 1.0)
		draw_line(Vector2(bx + 4.0, top_y + 10.0), Vector2(bx + 4.0, top_y + bh + 8.0),
			Color("#4A608A"), 1.0)
		draw_line(Vector2(bx + bw - 9.0, top_y + 13.0), Vector2(bx + bw - 9.0, top_y + bh + 8.0),
			Color("#4A608A"), 1.0)
		# Individual recessed windows; the pattern varies from tower to tower.
		var columns := maxi(2, int(bw / 16.0))
		var rows := maxi(2, int(bh / 17.0))
		for row in range(rows):
			for column in range(columns):
				if (building_index * 7 + row * 3 + column * 5) % 5 == 0:
					continue
				var wx := bx + 10.0 + float(column) * ((bw - 20.0) / float(columns))
				var wy := top_y + 17.0 + float(row) * 14.0
				var window_color := Color("#0D3B4C", 0.8)
				if (building_index + column) % 5 == 0 and row % 2 == 0:
					window_color = Color("#FFB800", 0.52)
				draw_rect(Rect2(wx, wy, 4.0, 6.0), window_color)
		# Occasional rooftop antenna and warning beacon.
		if building_index % 3 == 0:
			var antenna_x := bx + bw * 0.72
			draw_line(Vector2(antenna_x, top_y + 3.0),
				Vector2(antenna_x, top_y - 12.0), Color("#232D42"), 1.5)
			draw_circle(Vector2(antenna_x, top_y - 13.0), 1.7,
				Color("#FF0055") * (0.45 if sin(_time * 3.0 + building_index) > 0.0 else 0.12))
	# Port gantry and cable line connect the skyline to the street.
	draw_line(Vector2(55.0, 42.0), Vector2(55.0, 128.0), Color("#232D42"), 3.0)
	draw_line(Vector2(55.0, 45.0), Vector2(148.0, 45.0), Color("#232D42"), 3.0)
	draw_line(Vector2(59.0, 48.0), Vector2(133.0, 125.0), Color("#232D42"), 1.5)
	draw_line(Vector2(0.0, 124.0), Vector2(640.0, 124.0), Color("#232D42", 0.5), 1.0)
	for beacon_x in [82.0, 151.0, 507.0, 591.0]:
		var glow_alpha := 0.8 if sin(_time * 3.6 + beacon_x) > 0.0 else 0.16
		draw_circle(Vector2(beacon_x, 58.0), 2.0, Color("#FF0055") * (1.25 * glow_alpha))

func _draw_asphalt() -> void:
	# The road reads as one continuous deep-asphalt street, not a luminous diamond grid.
	draw_rect(Rect2(0.0, 168.0, VIEW.x, VIEW.y - 168.0), Color("#151B2B"))
	draw_rect(Rect2(0.0, 168.0, VIEW.x, 8.0), Color("#0B0E17"))
	# 64x32 isometric block seams are deliberately faint and discontinuous.
	for x in range(-6, 7):
		for z in range(-6, 7):
			var center := _iso(Vector2(x, z))
			if center.y < 172.0 or center.y > 360.0:
				continue
			var diamond := PackedVector2Array([
				center + Vector2(ISO_X, 0.0), center + Vector2(0.0, ISO_Y),
				center - Vector2(ISO_X, 0.0), center - Vector2(0.0, ISO_Y)
			])
			if (x + z) % 2 == 0:
				draw_colored_polygon(diamond, Color("#0B0E17", 0.06))
				draw_line(diamond[0], diamond[1], Color("#232D42", 0.40), 1.0)
			if (x - z) % 3 == 0:
				draw_line(diamond[1], diamond[2], Color("#232D42", 0.28), 0.9)
			if (x * 5 + z * 7) % 6 == 0:
				draw_line(center + Vector2(-9.0, 2.0), center + Vector2(-3.0, -1.0),
					Color("#0B0E17", 0.45), 1.0)
	# Irregular dark tar repairs and road wear, using only locked palette shades.
	for patch in range(18):
		var px := float((patch * 97 + 31) % 620)
		var py := float(190 + (patch * 37) % 142)
		var width := 10.0 + float((patch * 13) % 24)
		var height := 1.0 + float(patch % 3)
		draw_colored_polygon(PackedVector2Array([
			Vector2(px, py), Vector2(px + width, py - 1.0),
			Vector2(px + width - 3.0, py + height), Vector2(px + 2.0, py + height + 1.0)
		]), Color("#0B0E17", 0.24))
	# Drain channel, grate and manhole.
	draw_line(Vector2(0.0, 326.0), Vector2(640.0, 326.0), Color("#0B0E17"), 4.0)
	draw_line(Vector2(0.0, 324.0), Vector2(640.0, 324.0), Color("#232D42"), 1.0)
	for x in range(10, 640, 18):
		draw_line(Vector2(float(x), 326.0), Vector2(float(x + 5), 330.0),
			Color("#232D42"), 1.0)
	draw_ellipse_placeholder(Vector2(102.0, 304.0))
	_draw_puddle_highlights()
	# Animated rain streaks and impact rings are drawn by _draw_live_weather_effects(),
	# never baked into the static background texture.


func _draw_puddle_highlights() -> void:
	var colors: Array[Color] = [Color("#00F0FF"), Color("#FF0055"), Color("#00F0FF")]
	for index in range(_puddle_centers.size()):
		var center: Vector2 = _puddle_centers[index]
		var tint: Color = colors[index]
		if index < _puddle_polygons.size():
			draw_colored_polygon(_puddle_polygons[index], Color("#0B0E17", 0.78))
		# Stretched, broken reflections remain within each irregular puddle boundary.
		for row in range(5):
			var dy := -6.0 + float(row) * 3.0
			var ellipse_factor := sqrt(maxf(0.0, 1.0 - pow(dy / 16.0, 2.0)))
			var half_width := (18.0 + float((row * 7 + index * 5) % 11)) * ellipse_factor
			var wave := sin(_time * 1.5 + float(row * 2 + index)) * 2.0
			var left := center.x - half_width + wave
			var right := center.x + half_width + wave
			var segment_left := left + half_width * 0.18
			var segment_right := minf(right - half_width * 0.12,
				segment_left + 8.0 + float((row * 5) % 9))
			draw_line(Vector2(segment_left, center.y + dy),
				Vector2(segment_right, center.y + dy + 0.4),
				tint * (1.3 * (0.25 + 0.1 * sin(_time + row))), 1.0)
		draw_line(center + Vector2(-5.0, 8.0), center + Vector2(11.0, 8.0),
			Color("#232D42", 0.36), 1.0)

func draw_ellipse_placeholder(center: Vector2) -> void:
	draw_colored_polygon(_ellipse(center, 23.0, 8.0), Color("#0B0E17"))
	draw_polyline(_ellipse(center, 18.0, 6.0), Color("#232D42"), 1.0)
	draw_line(center + Vector2(-9.0, 0.0), center + Vector2(9.0, 0.0),
		Color("#232D42"), 1.0)


func _ellipse(center: Vector2, radius_x: float, radius_y: float) -> PackedVector2Array:
	var points := PackedVector2Array()
	for index in range(25):
		var angle := TAU * float(index) / 24.0
		points.append(center + Vector2(cos(angle) * radius_x, sin(angle) * radius_y))
	return points


func _draw_iso_building(at: Vector2, width: float, depth: float, height: float,
		top_color: Color, left_color: Color, right_color: Color) -> Dictionary:
	var base: Array[Vector2] = [
		_iso(at + Vector2(-width * 0.5, -depth * 0.5)),
		_iso(at + Vector2(width * 0.5, -depth * 0.5)),
		_iso(at + Vector2(width * 0.5, depth * 0.5)),
		_iso(at + Vector2(-width * 0.5, depth * 0.5))
	]
	var top: Array[Vector2] = []
	for point in base:
		top.append(point - Vector2(0.0, height))
	# Enforce the requested three-plane value structure for every foreground building.
	var roof_tone := Color("#2B364E")
	var key_tone := Color("#1E2638")
	var shadow_tone := Color("#111622")
	draw_colored_polygon(PackedVector2Array([base[0], base[1], top[1], top[0]]), key_tone)
	draw_colored_polygon(PackedVector2Array([base[1], base[2], top[2], top[1]]), shadow_tone)
	draw_colored_polygon(PackedVector2Array([top[0], top[1], top[2], top[3]]), roof_tone)
	# One-pixel structural rim on roof, silhouette corners and the main vertical arris.
	draw_polyline(PackedVector2Array([top[0], top[1], top[2], top[3], top[0]]),
		Color("#4A608A"), 1.0)
	draw_line(top[1], base[1], Color("#4A608A"), 1.0)
	draw_line(top[0], base[0], Color("#4A608A", 0.92), 1.0)
	return {"base": base, "top": top}


func _draw_modular_facade(building: Dictionary, height: float, sign_color: Color,
		door_width: float) -> void:
	var base: Array = building["base"]
	var top: Array = building["top"]
	var front_mid: Vector2 = top[1].lerp(top[2], 0.5)
	# Architectural facade bands and inset concrete/metal panels.
	var facade_left: Vector2 = top[1].lerp(top[2], 0.12)
	var facade_right: Vector2 = top[1].lerp(top[2], 0.88)
	draw_line(facade_left + Vector2(0.0, height * 0.30),
		facade_right + Vector2(0.0, height * 0.30), Color("#232D42"), 2.0)
	draw_line(facade_left + Vector2(0.0, height * 0.76),
		facade_right + Vector2(0.0, height * 0.76), Color("#0B0E17"), 2.0)
	for rivet in range(5):
		var rivet_pos := facade_left.lerp(facade_right, 0.12 + float(rivet) * 0.18)
		draw_rect(Rect2(rivet_pos + Vector2(0.0, height * 0.34), Vector2(2.0, 2.0)),
			Color("#232D42"))
	# Two recessed glass bays flank the shutter and make the facade readable.
	for side in [-1.0, 1.0]:
		var window_pos := front_mid + Vector2(side * (door_width * 0.5 + 11.0), height * 0.16)
		var window := Rect2(window_pos + Vector2(-8.0, 0.0), Vector2(16.0, 24.0))
		draw_rect(window, Color("#0B0E17"))
		draw_rect(window.grow(-2.0), Color("#0D3B4C"))
		draw_rect(window.grow(-5.0), Color("#151B2B"))
		draw_line(window.position + Vector2(8.0, 2.0),
			window.position + Vector2(8.0, 21.0), Color("#232D42"), 1.0)
		draw_line(window.position + Vector2(2.0, 12.0),
			window.position + Vector2(14.0, 12.0), Color("#232D42"), 1.0)
		draw_line(window.position + Vector2(2.0, 3.0),
			window.position + Vector2(14.0, 3.0), Color("#00F0FF", 0.24), 1.0)
	# Slatted roller door: recessed frame, individual steel ribs and vertical rails.
	var door := Rect2(front_mid + Vector2(-door_width * 0.5, height * 0.48),
		Vector2(door_width, height * 0.42))
	draw_rect(door, Color("#0B0E17"))
	draw_rect(door.grow(-2.0), Color("#151B2B"))
	for slat in range(7):
		var y := door.position.y + 3.0 + float(slat) * (door.size.y - 6.0) / 6.0
		draw_line(Vector2(door.position.x + 3.0, y),
			Vector2(door.end.x - 3.0, y), Color("#232D42"), 1.0)
	draw_line(door.position + Vector2(2.0, 2.0),
		door.position + Vector2(2.0, door.size.y - 2.0), Color("#232D42"), 2.0)
	draw_line(door.position + Vector2(door.size.x - 2.0, 2.0),
		door.position + Vector2(door.size.x - 2.0, door.size.y - 2.0), Color("#232D42"), 2.0)
	# Door sill and striped hazard edge.
	draw_line(door.position + Vector2(2.0, door.size.y - 1.0),
		door.end - Vector2(2.0, 1.0), Color("#FFB800", 0.65), 1.0)
	# Exposed pipework follows the building's visible side wall.
	var pipe_top: Vector2 = top[0].lerp(top[3], 0.27)
	var pipe_bottom: Vector2 = base[0].lerp(base[3], 0.27)
	draw_line(pipe_top + Vector2(5.0, 0.0), pipe_bottom + Vector2(5.0, 0.0),
		Color("#232D42"), 4.0)
	draw_line(pipe_top + Vector2(5.0, 0.0), pipe_bottom + Vector2(5.0, 0.0),
		Color("#0D3B4C"), 1.0)
	for clamp_index in range(3):
		var clamp_pos := pipe_top.lerp(pipe_bottom, 0.25 + clamp_index * 0.25)
		draw_line(clamp_pos, clamp_pos + Vector2(11.0, 0.0), Color("#232D42"), 2.0)
	# Outdoor AC condenser with fan hub and metal louvres.
	var ac: Vector2 = top[0].lerp(top[1], 0.67) + Vector2(0.0, 12.0)
	draw_rect(Rect2(ac, Vector2(26.0, 17.0)), Color("#0B0E17"))
	draw_rect(Rect2(ac + Vector2(2.0, 2.0), Vector2(22.0, 13.0)), Color("#232D42"))
	draw_circle(ac + Vector2(8.0, 8.0), 4.0, Color("#151B2B"))
	draw_arc(ac + Vector2(8.0, 8.0), 3.0, 0.0, TAU, 12, Color("#0D3B4C"), 1.0)
	for fin in range(3):
		draw_line(ac + Vector2(16.0, 4.0 + fin * 3.0),
			ac + Vector2(22.0, 4.0 + fin * 3.0), Color("#0D3B4C"), 1.0)
	# Hanging vertical sign. Character-like pixel strokes rather than tiny font text.
	var sign := front_mid + Vector2(door_width * 0.5 + 7.0, -height * 0.15)
	draw_rect(Rect2(sign, Vector2(15.0, 40.0)), Color("#0B0E17"))
	draw_rect(Rect2(sign + Vector2(2.0, 2.0), Vector2(11.0, 36.0)), Color("#151B2B"))
	for row in range(6):
		draw_rect(Rect2(sign + Vector2(4.0, 5.0 + row * 5.0), Vector2(7.0, 2.0)), sign_color * 1.35)
	# Roof parapet, antenna and blinking aviation beacon.
	draw_line(top[0] + Vector2(0.0, -2.0), top[1] + Vector2(0.0, -2.0),
		Color("#232D42"), 2.0)
	var antenna: Vector2 = top[0].lerp(top[1], 0.52)
	draw_line(antenna, antenna + Vector2(0.0, -20.0), Color("#232D42"), 2.0)
	var pulse := 1.0 if sin(_time * 4.2) > 0.0 else 0.18
	draw_circle(antenna + Vector2(0.0, -21.0), 2.0, Color("#FF0055") * (1.35 * pulse))

func _draw_repair_building() -> void:
	var building := _draw_iso_building(Vector2(-3.9, -0.35), 3.35, 1.65, 86.0,
		Color("#151B2B"), Color("#151B2B"), Color("#0B0E17"))
	_draw_modular_facade(building, 86.0, Color("#00F0FF"), 42.0)
	# TIDE repair sign and workshop bay: stacked service shutters and workbench lights.
	draw_rect(Rect2(174.0, 101.0, 68.0, 17.0), Color("#0B0E17"))
	draw_rect(Rect2(177.0, 103.0, 62.0, 13.0), Color("#151B2B"))
	for index in range(5):
		draw_line(Vector2(180.0, 105.0 + float(index) * 2.0),
			Vector2(236.0, 105.0 + float(index) * 2.0), Color("#232D42"), 1.0)
	draw_string(ThemeDB.fallback_font, Vector2(183.0, 97.0), "TIDE REPAIR",
		HORIZONTAL_ALIGNMENT_LEFT, -1.0, 8, Color("#00F0FF") * 1.25)
	# Wall junction box and exterior cable drops.
	draw_rect(Rect2(247.0, 91.0, 10.0, 24.0), Color("#0B0E17"))
	draw_rect(Rect2(249.0, 94.0, 6.0, 18.0), Color("#232D42"))
	draw_line(Vector2(252.0, 91.0), Vector2(264.0, 82.0), Color("#232D42"), 1.0)

func _draw_hot_soup_stall() -> void:
	var anchor := _iso(Vector2(0.45, -1.35))
	# Back wall, serving counter and metal support structure.
	draw_colored_polygon(PackedVector2Array([
		anchor + Vector2(-46.0, 4.0), anchor + Vector2(40.0, 4.0),
		anchor + Vector2(40.0, 22.0), anchor + Vector2(-46.0, 22.0)
	]), Color("#0B0E17"))
	draw_rect(Rect2(anchor + Vector2(-43.0, -2.0), Vector2(88.0, 29.0)), Color("#151B2B"))
	draw_rect(Rect2(anchor + Vector2(-43.0, 15.0), Vector2(88.0, 4.0)), Color("#232D42"))
	draw_rect(Rect2(anchor + Vector2(-43.0, 19.0), Vector2(88.0, 2.0)), Color("#0B0E17"))
	# Warm amber sign: readable shop name plus a tiny menu pattern.
	var menu := Rect2(anchor + Vector2(-44.0, -41.0), Vector2(88.0, 13.0))
	draw_rect(menu, Color("#0B0E17"))
	draw_rect(menu.grow(-1.0), Color("#232D42"))
	draw_string(ThemeDB.fallback_font, anchor + Vector2(-35.0, -31.0), "余姨熱湯",
		HORIZONTAL_ALIGNMENT_LEFT, -1.0, 9, Color("#FFB800") * 1.28)
	for row in range(3):
		draw_rect(Rect2(menu.position + Vector2(58.0, 2.0 + row * 3.0),
			Vector2(12.0, 1.0)), Color("#00F0FF"))
	# Deep violet awning with alternating magenta panels and an amber stitched edge.
	draw_colored_polygon(PackedVector2Array([
		anchor + Vector2(-53.0, -23.0), anchor + Vector2(34.0, -23.0),
		anchor + Vector2(48.0, -12.0), anchor + Vector2(-39.0, -12.0)
	]), Color("#2A153D"))
	for panel in range(7):
		var x := anchor.x - 47.0 + float(panel) * 13.0
		var canopy_color := Color("#FF0055") * 1.2 if panel % 2 == 0 else Color("#2A153D")
		draw_colored_polygon(PackedVector2Array([
			Vector2(x, anchor.y - 22.0), Vector2(x + 12.0, anchor.y - 22.0),
			Vector2(x + 12.0, anchor.y - 11.0), Vector2(x + 2.0, anchor.y - 11.0)
		]), canopy_color)
		draw_line(Vector2(x + 1.0, anchor.y - 21.0), Vector2(x + 10.0, anchor.y - 21.0),
			Color("#FFB800") * 1.3, 1.0)
	# Two hanging amber lamps are the warm safe-area focal point.
	for lamp_x in [-35.0, 34.0]:
		draw_line(anchor + Vector2(lamp_x, -29.0), anchor + Vector2(lamp_x, -16.0),
			Color("#232D42"), 1.0)
		draw_rect(Rect2(anchor + Vector2(lamp_x - 4.0, -18.0), Vector2(8.0, 9.0)),
			Color("#FFB800") * 1.35)
		draw_rect(Rect2(anchor + Vector2(lamp_x - 2.0, -16.0), Vector2(4.0, 5.0)),
			Color(1.0, 0.78, 0.28, 0.65))
	# Soup pot, steam opening, bowls, condiment jars and two stools.
	draw_rect(Rect2(anchor + Vector2(-11.0, 0.0), Vector2(22.0, 12.0)), Color("#0B0E17"))
	draw_rect(Rect2(anchor + Vector2(-9.0, -2.0), Vector2(18.0, 4.0)), Color("#232D42"))
	draw_circle(anchor + Vector2(0.0, -1.0), 6.0, Color("#FFB800") * 1.3)
	for bowl_x in [-30.0, 23.0]:
		draw_rect(Rect2(anchor + Vector2(bowl_x, 4.0), Vector2(10.0, 5.0)), Color("#0B0E17"))
		draw_rect(Rect2(anchor + Vector2(bowl_x + 1.0, 3.0), Vector2(8.0, 2.0)), Color("#FFB800"))
	for jar_x in [-20.0, 2.0, 34.0]:
		draw_rect(Rect2(anchor + Vector2(jar_x, -1.0), Vector2(6.0, 8.0)), Color("#0B0E17"))
		draw_rect(Rect2(anchor + Vector2(jar_x + 1.0, 0.0), Vector2(4.0, 5.0)),
			Color("#0D3B4C") if jar_x != 2.0 else Color("#2A153D"))
	for stool_x in [-28.0, 27.0]:
		draw_rect(Rect2(anchor + Vector2(stool_x, 22.0), Vector2(13.0, 3.0)), Color("#232D42"))
		draw_line(anchor + Vector2(stool_x + 2.0, 25.0),
			anchor + Vector2(stool_x + 2.0, 33.0), Color("#0B0E17"), 2.0)
		draw_line(anchor + Vector2(stool_x + 11.0, 25.0),
			anchor + Vector2(stool_x + 11.0, 33.0), Color("#0B0E17"), 2.0)

func _draw_clinic_building() -> void:
	# Smaller clinic mass: restrained steel walls, violet identity only in a small accent.
	var building := _draw_iso_building(Vector2(3.65, -0.15), 2.65, 1.15, 72.0,
		Color("#151B2B"), Color("#151B2B"), Color("#0B0E17"))
	_draw_modular_facade(building, 72.0, Color("#00F0FF"), 34.0)
	var entrance := _iso(Vector2(3.35, -0.85))
	draw_rect(Rect2(entrance + Vector2(-15.0, -41.0), Vector2(30.0, 41.0)), Color("#0B0E17"))
	draw_rect(Rect2(entrance + Vector2(-12.0, -38.0), Vector2(24.0, 35.0)),
		Color("#FFB800", 0.28))
	draw_rect(Rect2(entrance + Vector2(-8.0, -34.0), Vector2(7.0, 27.0)), Color("#232D42"))
	draw_rect(Rect2(entrance + Vector2(1.0, -34.0), Vector2(7.0, 27.0)), Color("#151B2B"))
	draw_line(entrance + Vector2(0.0, -36.0), entrance + Vector2(0.0, -4.0),
		Color("#FFB800"), 1.5)
	# Medical cross and a narrow magenta-violet clinic marker, not a giant purple wall.
	draw_rect(Rect2(entrance + Vector2(-6.0, -56.0), Vector2(12.0, 12.0)), Color("#0B0E17"))
	draw_rect(Rect2(entrance + Vector2(-2.0, -54.0), Vector2(4.0, 8.0)), Color("#FFB800"))
	draw_rect(Rect2(entrance + Vector2(-4.0, -52.0), Vector2(8.0, 4.0)), Color("#FFB800"))
	draw_rect(Rect2(entrance + Vector2(-22.0, -51.0), Vector2(12.0, 4.0)), Color("#2A153D"))
	# Two inset windows and exposed conduit break up the visible side plane.
	var clinic_top: Array = building["top"]
	var clinic_base: Array = building["base"]
	var side_top: Vector2 = clinic_top[0].lerp(clinic_top[3], 0.42)
	var side_bottom: Vector2 = clinic_base[0].lerp(clinic_base[3], 0.42)
	draw_line(side_top + Vector2(5.0, 0.0), side_bottom + Vector2(5.0, 0.0),
		Color("#232D42"), 3.0)
	for window_index in range(2):
		var window_pos := side_top.lerp(side_bottom, 0.30 + float(window_index) * 0.36)
		draw_rect(Rect2(window_pos + Vector2(10.0, -7.0), Vector2(12.0, 9.0)),
			Color("#0B0E17"))
		draw_rect(Rect2(window_pos + Vector2(12.0, -5.0), Vector2(8.0, 5.0)),
			Color("#0D3B4C"))

func _draw_street_corner_props() -> void:
	# Street furniture gives scale to the broad wet road and makes the street lived-in.
	# Two steel bollards beside the soup stall.
	for point in [Vector2(0.1, 1.15), Vector2(1.45, 1.3)]:
		var p := _iso(point)
		draw_colored_polygon(PackedVector2Array([
			p + Vector2(-4.0, -2.0), p + Vector2(0.0, -5.0),
			p + Vector2(4.0, -2.0), p + Vector2(0.0, 1.0)
		]), Color("#232D42"))
		draw_rect(Rect2(p + Vector2(-3.0, -15.0), Vector2(6.0, 13.0)), Color("#0B0E17"))
		draw_rect(Rect2(p + Vector2(-2.0, -13.0), Vector2(4.0, 8.0)), Color("#232D42"))
		draw_rect(Rect2(p + Vector2(-2.0, -7.0), Vector2(4.0, 2.0)), Color("#FFB800"))
	# A low waste bin and a utility cabinet near the clinic wall.
	var bin := _iso(Vector2(4.8, 2.35))
	draw_rect(Rect2(bin + Vector2(-8.0, -21.0), Vector2(16.0, 21.0)), Color("#0B0E17"))
	draw_rect(Rect2(bin + Vector2(-6.0, -19.0), Vector2(12.0, 16.0)), Color("#232D42"))
	draw_rect(Rect2(bin + Vector2(-7.0, -22.0), Vector2(14.0, 3.0)), Color("#151B2B"))
	draw_rect(Rect2(bin + Vector2(-2.0, -13.0), Vector2(4.0, 6.0)), Color("#0D3B4C"))
	var cabinet := _iso(Vector2(-5.3, 2.1))
	draw_rect(Rect2(cabinet + Vector2(-9.0, -25.0), Vector2(18.0, 25.0)), Color("#0B0E17"))
	draw_rect(Rect2(cabinet + Vector2(-7.0, -23.0), Vector2(14.0, 21.0)), Color("#151B2B"))
	draw_rect(Rect2(cabinet + Vector2(-4.0, -18.0), Vector2(8.0, 4.0)), Color("#0D3B4C"))
	draw_rect(Rect2(cabinet + Vector2(3.0, -7.0), Vector2(2.0, 2.0)), Color("#FFB800"))
	# A lit street pole with a hooded luminaire, kept low enough not to dominate.
	var pole := _iso(Vector2(5.25, -1.7))
	draw_line(pole, pole + Vector2(0.0, -66.0), Color("#232D42"), 3.0)
	draw_line(pole + Vector2(0.0, -63.0), pole + Vector2(-21.0, -72.0),
		Color("#232D42"), 2.0)
	draw_rect(Rect2(pole + Vector2(-25.0, -75.0), Vector2(10.0, 4.0)), Color("#FFB800") * 1.15)



func _draw_props_and_terminal() -> void:
	# Standing data terminal near the middle of the wet street.
	var terminal := _iso(Vector2(0.9, 0.75))
	draw_colored_polygon(PackedVector2Array([
		terminal + Vector2(-10.0, -18.0), terminal + Vector2(0.0, -23.0),
		terminal + Vector2(10.0, -18.0), terminal + Vector2(0.0, -13.0)
	]), Color("#232D42"))
	draw_colored_polygon(PackedVector2Array([
		terminal + Vector2(-10.0, -18.0), terminal + Vector2(0.0, -13.0),
		terminal + Vector2(0.0, 21.0), terminal + Vector2(-10.0, 16.0)
	]), Color("#151B2B"))
	draw_colored_polygon(PackedVector2Array([
		terminal + Vector2(10.0, -18.0), terminal + Vector2(0.0, -13.0),
		terminal + Vector2(0.0, 21.0), terminal + Vector2(10.0, 16.0)
	]), Color("#0B0E17"))
	draw_rect(Rect2(terminal + Vector2(-5.0, -13.0), Vector2(10.0, 15.0)), Color("#0D3B4C"))
	for row in range(4):
		draw_line(terminal + Vector2(-3.0, -10.0 + row * 3.0),
			terminal + Vector2(3.0, -10.0 + row * 3.0), Color("#00F0FF") * 1.35, 1.0)
	draw_rect(Rect2(terminal + Vector2(-1.0, 10.0), Vector2(2.0, 5.0)), Color("#232D42"))
	# Freight iron crate with corner locks and diagonal reinforcement.
	var crate := _iso(Vector2(-5.0, 1.0))
	draw_colored_polygon(PackedVector2Array([
		crate + Vector2(-20.0, -4.0), crate + Vector2(0.0, -14.0),
		crate + Vector2(20.0, -4.0), crate + Vector2(0.0, 6.0)
	]), Color("#232D42"))
	draw_colored_polygon(PackedVector2Array([
		crate + Vector2(-20.0, -4.0), crate + Vector2(0.0, 6.0),
		crate + Vector2(0.0, 35.0), crate + Vector2(-20.0, 25.0)
	]), Color("#151B2B"))
	draw_colored_polygon(PackedVector2Array([
		crate + Vector2(20.0, -4.0), crate + Vector2(0.0, 6.0),
		crate + Vector2(0.0, 35.0), crate + Vector2(20.0, 25.0)
	]), Color("#0B0E17"))
	draw_line(crate + Vector2(-14.0, 1.0), crate + Vector2(-14.0, 21.0),
		Color("#232D42"), 2.0)
	draw_line(crate + Vector2(14.0, 1.0), crate + Vector2(14.0, 21.0),
		Color("#232D42"), 2.0)
	# Vending machine: bright display, product rows and coin slot.
	var vending := _iso(Vector2(5.2, 0.8))
	draw_rect(Rect2(vending + Vector2(-10.0, -47.0), Vector2(20.0, 47.0)), Color("#0B0E17"))
	draw_rect(Rect2(vending + Vector2(-8.0, -44.0), Vector2(16.0, 41.0)), Color("#151B2B"))
	draw_rect(Rect2(vending + Vector2(-6.0, -40.0), Vector2(12.0, 12.0)), Color("#0D3B4C"))
	for item in range(3):
		draw_rect(Rect2(vending + Vector2(-5.0 + (item % 2) * 7.0,
			-24.0 + floori(float(item) / 2.0) * 7.0), Vector2(4.0, 4.0)), Color("#00F0FF") * 1.3)
	draw_rect(Rect2(vending + Vector2(3.0, 14.0), Vector2(3.0, 2.0)), Color("#FFB800"))
	_draw_street_corner_props()


func _draw_actors() -> void:
	var actors: Array[Dictionary] = [
		{"role": "kai", "pos": Vector2(-2.0, 1.0), "phase": _time * 0.08},
		{"role": "auntie", "pos": Vector2(1.3, 1.0), "phase": _time * 0.06},
		{"role": "player", "pos": Vector2(0.0, 2.45), "phase": _time * 7.0}
	]
	actors.sort_custom(func(a: Dictionary, b: Dictionary) -> bool:
		var pa: Vector2 = a["pos"]
		var pb: Vector2 = b["pos"]
		return pa.x + pa.y < pb.x + pb.y
	)
	for actor in actors:
		_draw_actor(String(actor["role"]), Vector2(actor["pos"]), float(actor["phase"]))


func _draw_dynamic_scarf(foot: Vector2, role: String, phase: float) -> void:
	if role == "auntie":
		return
	var accent := Color("#00F0FF") if role == "player" else Color("#FF0055")
	var flutter := sin(_time * 5.2 + phase) * 3.4
	var points := PackedVector2Array([
		foot + Vector2(-3.0, -35.0),
		foot + Vector2(-7.0, -34.0 + flutter * 0.18),
		foot + Vector2(-12.0, -33.0 + flutter * 0.55),
		foot + Vector2(-17.0, -31.0 + flutter),
		foot + Vector2(-21.0, -29.0 + flutter * 1.18)
	])
	# Four connected flexible segments: dark outer stroke, neon core and wet edge glint.
	draw_polyline(points, Color("#0B0E17", 0.96), 4.0)
	draw_polyline(points, accent, 2.0)
	draw_line(points[1], points[2], Color(0.82, 0.97, 1.0, 0.92), 1.0)


func _draw_actor(role: String, world_pos: Vector2, phase: float) -> void:
	if not _actor_textures.has(role):
		return
	var frames: Array = _actor_textures[role]
	var frame_index := posmod(floori(phase), frames.size())
	var texture := frames[frame_index] as Texture2D
	var foot := _iso(world_pos)
	var origin := foot - Vector2(12.0, 47.0)
	# Tight contact shadow anchors the feet to the wet asphalt instead of floating.
	draw_colored_polygon(_ellipse(foot + Vector2(0.0, 1.0), 10.5, 4.0),
		Color(0.0, 0.0, 0.0, 0.74))
	draw_polyline(_ellipse(foot + Vector2(0.0, 0.8), 7.4, 2.4),
		Color("#4A608A", 0.38), 1.0)
	_draw_dynamic_scarf(foot, role, phase)
	StackedSprite.draw_stacked_texture(self, texture, origin - Vector2(0.5, 0.5),
		3, Vector2(0.5, 0.5), Color("#151B2B"), 0.5)
	draw_texture_rect(texture, Rect2(origin, Vector2(24.0, 48.0)), false)

