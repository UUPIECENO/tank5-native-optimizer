extends RefCounted
class_name ProceduralNormalMap

# Height-field normal map generator used by wet-surface CanvasTextures.

static func build_height_map(width: int, height: int) -> PackedFloat32Array:
	var safe_width := maxi(1, width)
	var safe_height := maxi(1, height)
	var values := PackedFloat32Array()
	values.resize(safe_width * safe_height)
	for y in range(safe_height):
		for x in range(safe_width):
			var u := (float(x) - float(safe_width - 1) * 0.5) / maxf(1.0, float(safe_width) * 0.48)
			var v := (float(y) - float(safe_height - 1) * 0.5) / maxf(1.0, float(safe_height) * 0.48)
			var radius := u * u + v * v
			var ripple := sin(float(x) * 0.58 + float(y) * 0.21) * 0.045
			values[y * safe_width + x] = maxf(0.0, 1.0 - radius) * (0.22 + ripple)
	return values

static func build_normal_map(heights: PackedFloat32Array, width: int, height: int,
		strength: float = 2.5) -> Image:
	var safe_width := maxi(1, width)
	var safe_height := maxi(1, height)
	var image := Image.create(safe_width, safe_height, false, Image.FORMAT_RGBA8)
	if heights.size() < safe_width * safe_height:
		image.fill(Color(0.5, 0.5, 1.0, 1.0))
		return image
	for y in range(safe_height):
		for x in range(safe_width):
			var left_x := maxi(0, x - 1)
			var right_x := mini(safe_width - 1, x + 1)
			var up_y := maxi(0, y - 1)
			var down_y := mini(safe_height - 1, y + 1)
			var dx := (heights[y * safe_width + right_x] - heights[y * safe_width + left_x]) * 0.5
			var dy := (heights[down_y * safe_width + x] - heights[up_y * safe_width + x]) * 0.5
			var normal := Vector3(-dx * strength, -dy * strength, 1.0).normalized()
			image.set_pixel(x, y, Color(normal.x * 0.5 + 0.5,
				normal.y * 0.5 + 0.5, normal.z * 0.5 + 0.5, 1.0))
	return image

static func build_water_canvas_texture(width: int = 48, height: int = 16) -> CanvasTexture:
	var safe_width := maxi(8, width)
	var safe_height := maxi(4, height)
	var diffuse := Image.create(safe_width, safe_height, false, Image.FORMAT_RGBA8)
	var heights := build_height_map(safe_width, safe_height)
	for y in range(safe_height):
		for x in range(safe_width):
			var u := (float(x) - float(safe_width - 1) * 0.5) / maxf(1.0, float(safe_width) * 0.5)
			var v := (float(y) - float(safe_height - 1) * 0.5) / maxf(1.0, float(safe_height) * 0.5)
			var edge := u * u + v * v
			if edge <= 1.0:
				var alpha := clampf((1.0 - edge) * 0.9 + 0.12, 0.0, 0.48)
				var shimmer := 0.5 + 0.5 * sin(float(x) * 0.33 + float(y) * 0.19)
				diffuse.set_pixel(x, y, Color(0.08 + shimmer * 0.04,
					0.28 + shimmer * 0.12, 0.38 + shimmer * 0.13, alpha))
			else:
				diffuse.set_pixel(x, y, Color(0.0, 0.0, 0.0, 0.0))
	var normal_image := build_normal_map(heights, safe_width, safe_height, 3.2)
	var texture := CanvasTexture.new()
	texture.diffuse_texture = ImageTexture.create_from_image(diffuse)
	texture.normal_texture = ImageTexture.create_from_image(normal_image)
	texture.specular_color = Color("#9ad8df")
	texture.specular_shininess = 0.62
	return texture
