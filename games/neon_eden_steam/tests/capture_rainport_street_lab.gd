extends SceneTree

func _initialize() -> void:
	call_deferred("_capture_rainport_street")


func _capture_rainport_street() -> void:
	var args := OS.get_cmdline_user_args()
	var output_path := "user://rainport-street-lab.png"
	if not args.is_empty():
		output_path = String(args[0])
	var packed := load("res://prototypes/rainport_street_lab/rainport_street_lab.tscn") as PackedScene
	if packed == null:
		push_error("Rainport street lab scene could not be loaded.")
		quit(1)
		return
	var lab := packed.instantiate()
	if not lab is Node2D:
		push_error("Rainport street lab must be pure 2D.")
		quit(1)
		return
	root.add_child(lab)
	for frame_index in range(18):
		await process_frame
	await RenderingServer.frame_post_draw
	var street_status: Dictionary = lab.call("get_demo_status")
	if not bool(street_status.get("static_background_cached", false)):
		push_error("Rainport static architecture was not baked to ImageTexture.")
		lab.queue_free()
		quit(1)
		return
	print("RAINPORT_STATIC_BACKGROUND_CACHE_OK")
	var texture := root.get_texture()
	if texture == null:
		push_error("Rainport street lab viewport has no render texture.")
		lab.queue_free()
		quit(1)
		return
	var image := texture.get_image()
	if image == null or image.is_empty():
		push_error("Rainport street lab screenshot is empty.")
		lab.queue_free()
		quit(1)
		return
	# HDR 2D viewport textures are returned in linear space. Convert to RGBA8/sRGB
	# before saving PNG; otherwise the CI artifact looks much darker than the live game.
	image.convert(Image.FORMAT_RGBA8)
	image.linear_to_srgb()
	var error: int = image.save_png(output_path)
	if error != OK:
		push_error("Could not save Rainport street PNG: %s" % error_string(error))
		lab.queue_free()
		quit(1)
		return
	var preview_path := output_path.get_basename() + "-2x.png"
	var preview: Image = image.duplicate()
	preview.resize(image.get_width() * 2, image.get_height() * 2, Image.INTERPOLATE_NEAREST)
	var preview_error: int = preview.save_png(preview_path)
	if preview_error != OK:
		push_error("Could not save Rainport street preview: %s" % error_string(preview_error))
		lab.queue_free()
		quit(1)
		return
	print("RAINPORT_STREET_SCREENSHOT_OK: %d x %d" % [image.get_width(), image.get_height()])
	print("RAINPORT_STREET_PREVIEW_OK: %d x %d" % [preview.get_width(), preview.get_height()])
	lab.queue_free()
	quit(0)
