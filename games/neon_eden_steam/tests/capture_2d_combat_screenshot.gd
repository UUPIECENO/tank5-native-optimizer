extends SceneTree

func _initialize() -> void:
	call_deferred("_capture_combat")


func _capture_combat() -> void:
	var args := OS.get_cmdline_user_args()
	var output_path := "user://2d-isometric-combat.png"
	if not args.is_empty():
		output_path = String(args[0])

	var packed := load("res://prototypes/2d_pseudo3d_combat/iso_combat_lab.tscn") as PackedScene
	if packed == null:
		push_error("2D isometric combat lab scene could not be loaded.")
		quit(1)
		return
	var lab := packed.instantiate()
	if not lab is Node2D:
		push_error("Combat lab must use a Node2D root (pure 2D).")
		quit(1)
		return
	root.add_child(lab)
	for frame_index in range(8):
		await process_frame
	await RenderingServer.frame_post_draw

	var viewport_texture := root.get_texture()
	if viewport_texture == null:
		push_error("Combat lab viewport has no render texture.")
		lab.queue_free()
		quit(1)
		return
	var image := viewport_texture.get_image()
	if image == null or image.is_empty():
		push_error("Combat lab screenshot is empty.")
		lab.queue_free()
		quit(1)
		return
	# HDR 2D viewport textures are returned in linear space. Convert to RGBA8/sRGB
	# before saving PNG; otherwise the CI artifact looks much darker than the live game.
	image.convert(Image.FORMAT_RGBA8)
	image.linear_to_srgb()
	var error: int = image.save_png(output_path)
	if error != OK:
		push_error("Could not save 2D combat screenshot: %s" % error_string(error))
		lab.queue_free()
		quit(1)
		return
	var preview_path := output_path.get_basename() + "-2x.png"
	var preview: Image = image.duplicate()
	preview.resize(image.get_width() * 2, image.get_height() * 2, Image.INTERPOLATE_NEAREST)
	var preview_error: int = preview.save_png(preview_path)
	if preview_error != OK:
		push_error("Could not save 2D combat preview: %s" % error_string(preview_error))
		lab.queue_free()
		quit(1)
		return
	print("2D_ISOMETRIC_COMBAT_SCREENSHOT_OK: %d x %d" % [image.get_width(), image.get_height()])
	print("2D_ISOMETRIC_COMBAT_PREVIEW_OK: %d x %d" % [preview.get_width(), preview.get_height()])
	lab.queue_free()
	quit(0)
