extends SceneTree

func _initialize() -> void:
	call_deferred("_capture_rainport")


func _capture_rainport() -> void:
	var arguments := OS.get_cmdline_user_args()
	var output_path := "user://rainport-world.png"
	if not arguments.is_empty():
		output_path = String(arguments[0])

	var packed_scene := load("res://scenes/rainport_world.tscn") as PackedScene
	if packed_scene == null:
		push_error("Rainport scene could not be loaded for screenshot capture.")
		quit(1)
		return

	var world := packed_scene.instantiate()
	if world == null:
		push_error("Rainport scene could not be instantiated.")
		quit(1)
		return

	root.add_child(world)
	await process_frame
	await process_frame
	await RenderingServer.frame_post_draw

	var viewport_texture := root.get_texture()
	if viewport_texture == null:
		push_error("Root viewport did not provide a render texture.")
		world.queue_free()
		quit(1)
		return

	var image := viewport_texture.get_image()
	if image == null or image.is_empty():
		push_error("Screenshot image is empty; rendering may not be available.")
		world.queue_free()
		quit(1)
		return

	# HDR 2D viewport textures are returned in linear space. Convert to RGBA8/sRGB
	# before saving PNG; otherwise the CI artifact looks much darker than the live game.
	image.convert(Image.FORMAT_RGBA8)
	image.linear_to_srgb()
	var error: int = image.save_png(output_path)
	if error != OK:
		push_error("Could not save screenshot: %s" % error_string(error))
		world.queue_free()
		quit(1)
		return

	var preview_path := output_path.get_basename() + "-2x.png"
	var enlarged: Image = image.duplicate()
	enlarged.resize(image.get_width() * 2, image.get_height() * 2, Image.INTERPOLATE_NEAREST)
	var preview_error: int = enlarged.save_png(preview_path)
	if preview_error != OK:
		push_error("Could not save 2x preview: %s" % error_string(preview_error))
		world.queue_free()
		quit(1)
		return

	print("RAINPORT_SCREENSHOT_OK: %d x %d -> %s" % [
		image.get_width(), image.get_height(), output_path
	])
	print("RAINPORT_SCREENSHOT_2X_OK: %d x %d -> %s" % [
		enlarged.get_width(), enlarged.get_height(), preview_path
	])
	world.queue_free()
	quit(0)
