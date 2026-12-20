extends RefCounted
class_name StackedPixelSprite

# Pixel-matrix extrusion. Quarter-turns are supported for props; characters
# still require authored directional silhouettes before full rotation is used.

static func slice_offsets(depth: int) -> Array:
	var result: Array = []
	for layer in range(maxi(0, depth), 0, -1):
		result.append(Vector2i(-layer, layer))
	return result

static func rotate_rows(rows: Array, quarter_turns: int = 0) -> Array:
	if rows.is_empty():
		return []
	var matrix: Array = []
	var width := 0
	for row in rows:
		var line := String(row)
		width = maxi(width, line.length())
		matrix.append(line)
	for index in range(matrix.size()):
		var padded := String(matrix[index])
		while padded.length() < width:
			padded += "."
		matrix[index] = padded
	var rotated: Array = matrix.duplicate()
	for turn in range(posmod(quarter_turns, 4)):
		var old_height := rotated.size()
		var old_width := String(rotated[0]).length()
		var next_rows: Array = []
		for new_y in range(old_width):
			var next_line := ""
			for new_x in range(old_height):
				var old_y := old_height - 1 - new_x
				next_line += String(rotated[old_y]).substr(new_y, 1)
			next_rows.append(next_line)
		rotated = next_rows
	return rotated

static func draw_stacked(canvas: CanvasItem, source_rows: Array, palette: Dictionary,
		origin: Vector2, quarter_turns: int = 0, depth: int = 2,
		pixel_size: float = 1.0) -> void:
	var rows := rotate_rows(source_rows, quarter_turns)
	if rows.is_empty():
		return
	var width := String(rows[0]).length()
	var height := rows.size()
	canvas.draw_rect(Rect2(origin + Vector2(3.0, float(height) * pixel_size),
		Vector2(maxf(1.0, float(width - 6) * pixel_size), 2.0 * pixel_size)),
		Color(0.01, 0.025, 0.04, 0.8))
	for offset in slice_offsets(depth):
		_draw_pixel_layer(canvas, rows, palette,
			origin + Vector2(float(offset.x), float(offset.y)), 0.42, pixel_size)
	_draw_pixel_layer(canvas, rows, palette, origin, 0.0, pixel_size)

static func _draw_pixel_layer(canvas: CanvasItem, rows: Array, palette: Dictionary,
		origin: Vector2, shade: float, pixel_size: float) -> void:
	for row_index in range(rows.size()):
		var row := String(rows[row_index])
		for column in range(row.length()):
			var symbol := row.substr(column, 1)
			if not palette.has(symbol):
				continue
			var color: Color = palette[symbol]
			if shade > 0.0:
				color = color.darkened(shade)
			canvas.draw_rect(Rect2(origin + Vector2(float(column) * pixel_size,
				float(row_index) * pixel_size), Vector2(pixel_size, pixel_size)), color)


static func draw_stacked_texture(canvas: CanvasItem, texture: Texture2D, origin: Vector2,
		depth: int = 2, pixel_offset: Vector2 = Vector2(0.5, 0.5),
		side_tint: Color = Color("#17222b"), pixel_scale: float = 0.5) -> void:
	if texture == null:
		return
	var draw_size := Vector2(texture.get_width(), texture.get_height()) * pixel_scale
	for layer in range(maxi(0, depth), 0, -1):
		var offset := pixel_offset * float(layer)
		canvas.draw_texture_rect(texture, Rect2(origin + offset, draw_size), false, side_tint)
