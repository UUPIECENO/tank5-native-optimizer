extends RefCounted
class_name PixelCharacterAtlas

# Original hand-authored 24x48 adult-proportion pixel character matrices; 2x output pixels.
# Each role has its own silhouette, costume construction and palette.
# No generated images or external sprite sheets are used.

const WIDTH := 48
const HEIGHT := 96
const SYMBOLS := ["O", "H", "h", "S", "s", "e", "N", "C", "c", "T", "t",
	"P", "p", "B", "b", "M", "m", "A", "a", "V", "v"]

static func roles() -> Array:
	return ["player", "kai", "auntie", "doctor"]


static func get_frame(role: String, animation_phase: float = 0.0) -> Array:
	if not roles().has(role):
		return []
	var frame_index := posmod(floori(animation_phase), 4)
	var matrix := _new_matrix()
	match role:
		"player":
			_draw_player(matrix, frame_index)
		"kai":
			_draw_kai(matrix, frame_index)
		"auntie":
			_draw_auntie(matrix, frame_index)
		"doctor":
			_draw_doctor(matrix, frame_index)
	_add_fine_details(matrix, role, frame_index)
	return _to_rows(matrix)


static func build_texture(role: String, animation_phase: float, palette: Dictionary) -> Texture2D:
	var rows := get_frame(role, animation_phase)
	if rows.is_empty():
		return null
	var image := Image.create(WIDTH, HEIGHT, false, Image.FORMAT_RGBA8)
	image.fill(Color(0, 0, 0, 0))
	for y in range(rows.size()):
		var row := String(rows[y])
		for x in range(row.length()):
			var symbol := row.substr(x, 1)
			if palette.has(symbol):
				image.set_pixel(x, y, palette[symbol])
	return ImageTexture.create_from_image(image)


static func _new_matrix() -> Array:
	var matrix: Array = []
	for y in range(HEIGHT):
		var row: Array = []
		for x in range(WIDTH):
			row.append(".")
		matrix.append(row)
	return matrix


static func _put(matrix: Array, x: int, y: int, symbol: String) -> void:
	var base_x := x * 2
	var base_y := y * 2
	for dy in range(2):
		for dx in range(2):
			_fine_put(matrix, base_x + dx, base_y + dy, symbol)


static func _fine_put(matrix: Array, x: int, y: int, symbol: String) -> void:
	if y >= 0 and y < HEIGHT and x >= 0 and x < WIDTH:
		matrix[y][x] = symbol


static func _rect(matrix: Array, x: int, y: int, width: int, height: int, symbol: String) -> void:
	for py in range(y, y + height):
		for px in range(x, x + width):
			_put(matrix, px, py, symbol)


static func _to_rows(matrix: Array) -> Array:
	var result: Array = []
	for row in matrix:
		var line := ""
		for symbol in row:
			line += String(symbol)
		result.append(line)
	return result


static func _draw_common_body(matrix: Array, frame: int, coat: String,
		coat_shadow: String, trim: String, pants: String, boots: String) -> void:
	# Adult silhouette: narrow waist, visible arms, long split coat, separated legs.
	# The matrix is 24x48 logical pixels; each logical pixel becomes a 2x2 source block.
	_rect(matrix, 5, 10, 14, 18, "O")
	_rect(matrix, 6, 11, 12, 16, coat_shadow)
	_rect(matrix, 8, 11, 8, 15, coat)
	_rect(matrix, 9, 12, 6, 12, coat_shadow)
	# Shoulders and arms taper toward the wrists.
	_rect(matrix, 3, 12, 5, 13, "O")
	_rect(matrix, 4, 13, 3, 10, coat_shadow)
	_rect(matrix, 16, 12, 5, 13, "O")
	_rect(matrix, 17, 13, 3, 10, coat_shadow)
	_rect(matrix, 4, 15, 2, 7, coat)
	_rect(matrix, 18, 15, 2, 7, coat)
	_rect(matrix, 3, 22, 4, 4, "O")
	_rect(matrix, 17, 22, 4, 4, "O")
	_put(matrix, 4, 23, trim)
	_put(matrix, 19, 23, trim)
	# Collar, harness, utility belt.
	_rect(matrix, 9, 10, 6, 3, "O")
	_rect(matrix, 10, 11, 4, 2, trim)
	_rect(matrix, 7, 25, 10, 3, "O")
	_rect(matrix, 8, 26, 8, 1, "A")
	_rect(matrix, 9, 27, 2, 2, coat_shadow)
	_rect(matrix, 14, 27, 2, 2, coat_shadow)
	_put(matrix, 12, 26, "M")
	# Long, clearly separated adult legs with animated foot placement.
	var left_step := 1 if frame % 4 == 1 else (2 if frame % 4 == 3 else 0)
	var right_step := 1 if frame % 4 == 3 else (2 if frame % 4 == 1 else 0)
	_rect(matrix, 7, 28, 5, 15 - left_step, "O")
	_rect(matrix, 8, 29, 3, 13 - left_step, pants)
	_rect(matrix, 13, 28, 5, 15 - right_step, "O")
	_rect(matrix, 14, 29, 3, 13 - right_step, pants)
	_rect(matrix, 8, 35, 1, 4, coat_shadow)
	_rect(matrix, 15, 35, 1, 4, coat_shadow)
	_put(matrix, 9, 38, "h")
	_put(matrix, 15, 38, "h")
	# Boots at the bottom edge complete the 48-pixel full-body silhouette.
	_rect(matrix, 6, 42, 7, 6, "O")
	_rect(matrix, 7, 43, 5, 4, boots)
	_rect(matrix, 6, 47, 7, 1, "b")
	_rect(matrix, 13, 42, 7, 6, "O")
	_rect(matrix, 14, 43, 5, 4, boots)
	_rect(matrix, 13, 47, 7, 1, "b")
	_put(matrix, 8, 44, "m")
	_put(matrix, 16, 44, "m")

static func _draw_player(matrix: Array, frame: int) -> void:
	# Compact 1:5 head-to-body proportion: a hard-edged hood and adult facial scale.
	_rect(matrix, 6, 0, 12, 10, "O")
	_rect(matrix, 8, 1, 8, 8, "H")
	_rect(matrix, 9, 2, 6, 6, "S")
	_rect(matrix, 8, 2, 2, 6, "H")
	_rect(matrix, 15, 2, 2, 5, "H")
	_rect(matrix, 9, 1, 5, 1, "h")
	_rect(matrix, 10, 5, 1, 1, "e")
	_rect(matrix, 14, 5, 1, 1, "e")
	_rect(matrix, 11, 7, 3, 1, "s")
	_rect(matrix, 10, 9, 4, 3, "N")
	# Main torso and long split-tail coat.
	_draw_common_body(matrix, frame, "C", "c", "T", "P", "B")
	_rect(matrix, 6, 11, 12, 3, "O")
	_rect(matrix, 7, 12, 10, 2, "C")
	_rect(matrix, 6, 14, 4, 22, "O")
	_rect(matrix, 7, 15, 3, 19, "C")
	_rect(matrix, 14, 14, 4, 22, "O")
	_rect(matrix, 15, 15, 3, 19, "c")
	# Separate split hem panels, with an open center showing the long legs.
	_rect(matrix, 6, 28, 4, 10, "O")
	_rect(matrix, 7, 29, 2, 8, "C")
	_rect(matrix, 14, 28, 4, 10, "O")
	_rect(matrix, 15, 29, 2, 8, "c")
	_rect(matrix, 9, 14, 6, 11, "H")
	_rect(matrix, 10, 15, 4, 9, "C")
	# Harness, fasteners and shoulder guard.
	for index in range(7):
		_put(matrix, 9 + index, 15 + index, "t")
	_rect(matrix, 16, 12, 5, 5, "O")
	_rect(matrix, 17, 13, 3, 3, "h")
	_put(matrix, 18, 14, "M")
	# Mechanical forearm: articulated plates and one restrained signal light.
	_rect(matrix, 18, 18, 4, 8, "O")
	_rect(matrix, 19, 19, 2, 6, "h")
	_rect(matrix, 19, 21, 2, 1, "M")
	_put(matrix, 20, 24, "t")
	_rect(matrix, 3, 15, 3, 8, "O")
	_rect(matrix, 4, 16, 2, 6, "A")
	_put(matrix, 4, 14, "M")
	# Coat seam, belt hardware and boot-mounted light points.
	_rect(matrix, 11, 25, 2, 2, "A")
	_put(matrix, 10, 31, "M")
	_put(matrix, 16, 33, "M")

static func _draw_kai(matrix: Array, frame: int) -> void:
	# Wind-swept undercut, side fringe and ear-mounted radio.
	_rect(matrix, 8, 2, 11, 4, "O")
	_rect(matrix, 8, 2, 10, 3, "H")
	_rect(matrix, 7, 4, 4, 5, "H")
	_rect(matrix, 10, 3, 6, 1, "h")
	_rect(matrix, 9, 5, 8, 8, "S")
	_rect(matrix, 9, 10, 8, 3, "s")
	_rect(matrix, 8, 5, 2, 5, "H")
	_put(matrix, 11, 8, "e")
	_put(matrix, 15, 8, "e")
	_rect(matrix, 11, 12, 5, 2, "N")
	_draw_common_body(matrix, frame, "C", "c", "T", "P", "B")
	# Courier scarf, asymmetric jacket flaps and padded shoulder.
	_rect(matrix, 7, 13, 12, 3, "O")
	_rect(matrix, 8, 14, 10, 2, "A")
	_rect(matrix, 10, 16, 3, 4, "T")
	_rect(matrix, 13, 17, 2, 6, "t")
	_rect(matrix, 5, 15, 3, 8, "O")
	_rect(matrix, 6, 16, 2, 6, "c")
	_rect(matrix, 17, 15, 4, 8, "O")
	_rect(matrix, 18, 16, 2, 6, "C")
	_rect(matrix, 7, 21, 4, 4, "T")
	_rect(matrix, 15, 22, 4, 3, "A")
	# Courier satchel, zipper and radio at the shoulder.
	_rect(matrix, 2, 18, 5, 7, "O")
	_rect(matrix, 3, 19, 3, 5, "A")
	_put(matrix, 4, 20, "t")
	_put(matrix, 4, 22, "M")
	_rect(matrix, 18, 12, 3, 3, "O")
	_put(matrix, 19, 13, "M")


static func _draw_auntie(matrix: Array, frame: int) -> void:
	# Round silhouette, high bun, hair wrap and warm face.
	_rect(matrix, 8, 1, 11, 5, "O")
	_rect(matrix, 9, 2, 9, 3, "H")
	_rect(matrix, 17, 0, 5, 5, "O")
	_rect(matrix, 18, 1, 3, 3, "A")
	_rect(matrix, 7, 5, 13, 8, "O")
	_rect(matrix, 9, 6, 9, 7, "S")
	_rect(matrix, 9, 10, 9, 3, "s")
	_rect(matrix, 8, 5, 2, 6, "H")
	_rect(matrix, 17, 5, 3, 5, "H")
	_put(matrix, 11, 9, "e")
	_put(matrix, 16, 9, "e")
	_rect(matrix, 10, 12, 7, 2, "N")
	_draw_common_body(matrix, frame, "A", "a", "T", "V", "B")
	# Broad market apron, embroidered edge and spice pouch.
	_rect(matrix, 6, 14, 14, 3, "O")
	_rect(matrix, 7, 15, 12, 2, "A")
	_rect(matrix, 8, 17, 10, 8, "T")
	_rect(matrix, 9, 18, 8, 6, "t")
	_rect(matrix, 8, 22, 10, 2, "A")
	_put(matrix, 12, 19, "M")
	_put(matrix, 13, 20, "M")
	_rect(matrix, 3, 16, 4, 8, "O")
	_rect(matrix, 4, 17, 3, 6, "A")
	_rect(matrix, 18, 16, 4, 8, "O")
	_rect(matrix, 19, 17, 3, 6, "A")
	# Sleeves and dangling market charms.
	_put(matrix, 4, 18, "t")
	_put(matrix, 20, 19, "M")
	_put(matrix, 20, 20, "M")
	_rect(matrix, 8, 25, 3, 2, "T")
	_rect(matrix, 15, 25, 3, 2, "T")


static func _add_fine_details(matrix: Array, role: String, frame: int) -> void:
	match role:
		"player":
			# Hood seams, eye glints, jacket fasteners and cybernetic signal pixels.
			for point in [Vector2i(17, 8), Vector2i(20, 9), Vector2i(35, 34),
					Vector2i(38, 39), Vector2i(40, 43), Vector2i(42, 46),
					Vector2i(19, 30), Vector2i(31, 37), Vector2i(28, 43)]:
				_fine_put(matrix, point.x, point.y, "t")
			_fine_put(matrix, 22, 17, "e")
			_fine_put(matrix, 31, 17, "e")
			_fine_put(matrix, 39, 42, "M")
		"kai":
			# Hair strands, radio grille, scarf stitching and courier satchel clasps.
			for point in [Vector2i(23, 5), Vector2i(27, 7), Vector2i(31, 5),
					Vector2i(24, 31), Vector2i(26, 35), Vector2i(32, 37),
					Vector2i(37, 44), Vector2i(8, 44), Vector2i(9, 47)]:
				_fine_put(matrix, point.x, point.y, "t")
			_fine_put(matrix, 39, 28, "M")
			_fine_put(matrix, 8, 42, "A")
		"auntie":
			# Hair ornaments, apron embroidery, woven cuff and market charm.
			for point in [Vector2i(37, 3), Vector2i(39, 5), Vector2i(41, 7),
					Vector2i(21, 37), Vector2i(25, 39), Vector2i(29, 41),
					Vector2i(33, 39), Vector2i(35, 43), Vector2i(18, 46)]:
				_fine_put(matrix, point.x, point.y, "t")
			_fine_put(matrix, 24, 19, "e")
			_fine_put(matrix, 33, 19, "e")
			_fine_put(matrix, 40, 41, "M")
		"doctor":
			# Glasses shine, coat stitching, diagnostic case and medical insignia.
			for point in [Vector2i(20, 17), Vector2i(22, 17), Vector2i(29, 17),
					Vector2i(31, 17), Vector2i(16, 31), Vector2i(19, 35),
					Vector2i(36, 33), Vector2i(39, 39), Vector2i(42, 47)]:
				_fine_put(matrix, point.x, point.y, "t")
			_fine_put(matrix, 27, 38, "A")
			_fine_put(matrix, 40, 51, "M")


static func _draw_doctor(matrix: Array, frame: int) -> void:
	# Neat short hair, side part, glasses and medical headlamp.
	_rect(matrix, 8, 2, 11, 4, "O")
	_rect(matrix, 9, 2, 9, 3, "H")
	_rect(matrix, 8, 4, 3, 5, "H")
	_rect(matrix, 10, 5, 7, 8, "S")
	_rect(matrix, 10, 10, 7, 3, "s")
	_put(matrix, 11, 8, "e")
	_put(matrix, 15, 8, "e")
	_rect(matrix, 10, 7, 3, 1, "m")
	_rect(matrix, 14, 7, 3, 1, "m")
	_put(matrix, 13, 7, "t")
	_rect(matrix, 11, 12, 5, 2, "N")
	_draw_common_body(matrix, frame, "C", "c", "T", "P", "B")
	# Long white clinical coat with lapels and cross insignia.
	_rect(matrix, 6, 13, 14, 15, "O")
	_rect(matrix, 7, 14, 12, 13, "C")
	_rect(matrix, 8, 15, 3, 10, "t")
	_rect(matrix, 15, 15, 3, 10, "t")
	_rect(matrix, 11, 15, 4, 9, "C")
	_put(matrix, 13, 17, "A")
	_rect(matrix, 12, 19, 3, 1, "M")
	_rect(matrix, 13, 18, 1, 3, "M")
	_rect(matrix, 4, 16, 4, 8, "O")
	_rect(matrix, 5, 17, 2, 6, "C")
	_rect(matrix, 18, 16, 4, 8, "O")
	_rect(matrix, 19, 17, 2, 6, "C")
	# Portable diagnostic case and illuminated scanner.
	_rect(matrix, 18, 23, 5, 5, "O")
	_rect(matrix, 19, 24, 3, 3, "A")
	_put(matrix, 20, 25, "M")
	_put(matrix, 8, 27, "t")
