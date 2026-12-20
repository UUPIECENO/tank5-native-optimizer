extends RefCounted
class_name DualGridTerrain

# Runtime-generated 4x8 atlas: 16 cardinal-edge patterns for dry and wet ground.
const NORTH := 1
const EAST := 2
const SOUTH := 4
const WEST := 8
const DEFAULT_TILE_SIZE := 8
const GROUND_TOP := 128

static func all_masks() -> Array:
	var result: Array = []
	for mask in range(16):
		result.append(mask)
	return result

static func pattern_for_neighbors(center_type: int, north_type: int, east_type: int,
		south_type: int, west_type: int) -> int:
	var mask := 0
	if north_type != center_type:
		mask |= NORTH
	if east_type != center_type:
		mask |= EAST
	if south_type != center_type:
		mask |= SOUTH
	if west_type != center_type:
		mask |= WEST
	return mask

static func terrain_type_at(tile_x: int, tile_y: int) -> int:
	if tile_y < 0 or tile_y >= 7 or tile_x < 0 or tile_x >= 80:
		return 0
	var x := float(tile_x)
	var y := float(tile_y)
	var puddle_a := pow((x - 12.0) / 4.5, 2.0) + pow((y - 2.3) / 1.15, 2.0)
	var puddle_b := pow((x - 35.0) / 5.0, 2.0) + pow((y - 4.8) / 0.9, 2.0)
	var puddle_c := pow((x - 57.0) / 4.0, 2.0) + pow((y - 2.0) / 1.0, 2.0)
	return 1 if puddle_a <= 1.0 or puddle_b <= 1.0 or puddle_c <= 1.0 else 0

static func atlas_region(mask: int, terrain_type: int,
		tile_size: int = DEFAULT_TILE_SIZE) -> Rect2:
	var safe_mask := posmod(mask, 16)
	var safe_type := clampi(terrain_type, 0, 1)
	var atlas_x := (safe_mask % 4) * tile_size
	var atlas_y := (safe_type * 4 + int(safe_mask / 4)) * tile_size
	return Rect2(float(atlas_x), float(atlas_y), float(tile_size), float(tile_size))

static func build_atlas(tile_size: int = DEFAULT_TILE_SIZE) -> Image:
	var size := maxi(4, tile_size)
	var atlas := Image.create(size * 4, size * 8, false, Image.FORMAT_RGBA8)
	for terrain_type in range(2):
		for mask in range(16):
			var base_x := (mask % 4) * size
			var base_y := (terrain_type * 4 + int(mask / 4)) * size
			var base_color := Color("#101d28") if terrain_type == 0 else Color("#143a46")
			var edge_color := Color("#2b424b") if terrain_type == 0 else Color("#34727b")
			for py in range(size):
				for px in range(size):
					var color := base_color
					var grain := (px * 11 + py * 7 + mask * 3 + terrain_type * 5) % 19
					if terrain_type == 0 and grain < 3:
						color = Color("#172a35")
					elif terrain_type == 1 and grain < 4:
						color = Color("#1b4c58")
					if (mask & NORTH) != 0 and py < 2:
						color = edge_color
					if (mask & EAST) != 0 and px >= size - 2:
						color = edge_color
					if (mask & SOUTH) != 0 and py >= size - 2:
						color = edge_color
					if (mask & WEST) != 0 and px < 2:
						color = edge_color
					if terrain_type == 1 and py == 2 and (px + mask) % 4 == 0:
						color = Color("#55939a")
					atlas.set_pixel(base_x + px, base_y + py, color)
	return atlas

static func draw_ground(canvas: CanvasItem, atlas_texture: Texture2D,
		camera_x: float, world_width: int = 640, tile_size: int = DEFAULT_TILE_SIZE) -> void:
	var columns := int(ceil(float(world_width) / float(tile_size)))
	for tile_y in range(7):
		for tile_x in range(columns):
			var screen_x := float(tile_x * tile_size) - camera_x
			if screen_x > 320.0 or screen_x + float(tile_size) < 0.0:
				continue
			var center := terrain_type_at(tile_x, tile_y)
			var north := terrain_type_at(tile_x, tile_y - 1)
			var east := terrain_type_at(tile_x + 1, tile_y)
			var south := terrain_type_at(tile_x, tile_y + 1)
			var west := terrain_type_at(tile_x - 1, tile_y)
			var mask := pattern_for_neighbors(center, north, east, south, west)
			var destination := Rect2(screen_x, float(GROUND_TOP + tile_y * tile_size),
				float(tile_size), float(tile_size))
			canvas.draw_texture_rect_region(atlas_texture, destination,
				atlas_region(mask, center, tile_size))
