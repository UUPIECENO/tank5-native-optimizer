extends RefCounted
class_name PixelCharacterAtlas

# Original high-density 26x38 hand-authored pixel characters.
# Each role has its own silhouette, costume construction and palette.
# No generated images or external sprite sheets are used.

const WIDTH := 26
const HEIGHT := 38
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
	# Jacket / arms: dark contour, layered fabric, cuff and belt details.
	_rect(matrix, 4, 14, 18, 13, "O")
	_rect(matrix, 5, 15, 16, 11, coat_shadow)
	_rect(matrix, 7, 14, 12, 13, coat)
	_rect(matrix, 7, 15, 2, 10, coat_shadow)
	_rect(matrix, 17, 15, 2, 10, coat_shadow)
	_rect(matrix, 10, 15, 1, 10, trim)
	_rect(matrix, 15, 15, 1, 8, trim)
	_put(matrix, 12, 16, "t")
	_put(matrix, 13, 17, "t")
	_put(matrix, 12, 19, "c")
	_put(matrix, 13, 20, "c")
	_rect(matrix, 5, 17, 3, 6, coat)
	_rect(matrix, 18, 17, 3, 6, coat)
	_rect(matrix, 4, 22, 4, 3, "O")
	_rect(matrix, 18, 22, 4, 3, "O")
	_rect(matrix, 5, 22, 2, 2, "A")
	_rect(matrix, 19, 22, 2, 2, "A")
	# Belt, two utility pockets and small buckles.
	_rect(matrix, 7, 26, 12, 2, "O")
	_rect(matrix, 8, 26, 10, 1, "A")
	_rect(matrix, 9, 27, 3, 2, coat_shadow)
	_rect(matrix, 15, 27, 3, 2, coat_shadow)
	_put(matrix, 13, 26, "M")
	# Asymmetric trouser folds and animated foot placement.
	var left_step := 1 if frame % 4 == 1 else (2 if frame % 4 == 3 else 0)
	var right_step := 1 if frame % 4 == 3 else (2 if frame % 4 == 1 else 0)
	_rect(matrix, 7, 28, 6, 7 - left_step, "O")
	_rect(matrix, 8, 28, 4, 6 - left_step, pants)
	_rect(matrix, 14, 28, 6, 7 - right_step, "O")
	_rect(matrix, 15, 28, 4, 6 - right_step, pants)
	_put(matrix, 9, 30, "p")
	_put(matrix, 16, 31, "p")
	# Separate boot silhouettes, soles and metal eyelets.
	_rect(matrix, 6, 34, 7, 4, "O")
	_rect(matrix, 7, 34, 5, 3, boots)
	_rect(matrix, 6, 37, 7, 1, "b")
	_rect(matrix, 14, 34, 7, 4, "O")
	_rect(matrix, 15, 34, 5, 3, boots)
	_rect(matrix, 14, 37, 7, 1, "b")
	_put(matrix, 8, 35, "m")
	_put(matrix, 17, 35, "m")


static func _draw_player(matrix: Array, frame: int) -> void:
	# Weather-sealed hood, reinforced collar and exposed face.
	_rect(matrix, 7, 1, 12, 4, "O")
	_rect(matrix, 8, 2, 10, 3, "H")
	_rect(matrix, 10, 2, 5, 1, "h")
	_rect(matrix, 6, 4, 3, 7, "O")
	_rect(matrix, 17, 4, 3, 7, "O")
	_rect(matrix, 7, 5, 2, 5, "H")
	_rect(matrix, 18, 5, 1, 5, "H")
	_rect(matrix, 9, 5, 8, 8, "S")
	_rect(matrix, 9, 10, 8, 3, "s")
	_rect(matrix, 8, 5, 2, 5, "H")
	_rect(matrix, 16, 5, 2, 4, "H")
	_rect(matrix, 10, 8, 2, 1, "e")
	_rect(matrix, 14, 8, 2, 1, "e")
	_put(matrix, 12, 10, "s")
	_rect(matrix, 10, 12, 6, 2, "N")
	_draw_common_body(matrix, frame, "C", "c", "T", "P", "B")
	# Hooded split coat with one shoulder guard and diagonal harness.
	_rect(matrix, 6, 13, 14, 2, "O")
	_rect(matrix, 7, 14, 12, 2, "C")
	_rect(matrix, 8, 15, 2, 8, "c")
	_rect(matrix, 16, 15, 2, 8, "c")
	_put(matrix, 9, 17, "t")
	_put(matrix, 10, 18, "t")
	_put(matrix, 11, 19, "t")
	_put(matrix, 12, 20, "t")
	_put(matrix, 13, 21, "t")
	_put(matrix, 14, 22, "t")
	_rect(matrix, 17, 14, 4, 4, "O")
	_rect(matrix, 18, 15, 2, 2, "m")
	# Visible cybernetic forearm and cyan status strips.
	_rect(matrix, 18, 19, 3, 4, "O")
	_rect(matrix, 19, 19, 2, 3, "m")
	_put(matrix, 19, 20, "M")
	_put(matrix, 20, 22, "t")
	# Shoulder-mounted utility pack and short antenna.
	_rect(matrix, 3, 15, 3, 8, "O")
	_rect(matrix, 4, 16, 2, 6, "A")
	_put(matrix, 4, 14, "M")
	# Hem panels and hanging strap.
	_rect(matrix, 8, 23, 3, 3, "T")
	_rect(matrix, 15, 23, 3, 3, "T")
	_put(matrix, 18, 26, "M")
	_put(matrix, 18, 27, "M")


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
