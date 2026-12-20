extends SceneTree

func _initialize() -> void:
	call_deferred("_capture_combat_prototype")


func _capture_combat_prototype() -> void:
	var arguments := OS.get_cmdline_user_args()
	var output_path := "user://maple2-combat-prototype.png"
	if not arguments.is_empty():
		output_path = String(arguments[0])

	var packed_scene := load("res://prototypes/maple2_style/maple2_combat_prototype.tscn") as PackedScene
	if packed_scene == null:
		push_error("MapleStory 2-style combat prototype scene could not be loaded.")
		quit(1)
		return

	var world := packed_scene.instantiate()
	if world == null:
		push_error("Combat prototype scene could not be instantiated.")
		quit(1)
		return

	root.add_child(world)
	for frame_index in range(8):
		await process_frame
	await RenderingServer.frame_post_draw

	var viewport_texture := root.get_texture()
	if viewport_texture == null:
		push_error("Combat prototype viewport has no render texture.")
		world.queue_free()
		quit(1)
		return

	var image := viewport_texture.get_image()
	if image == null or image.is_empty():
		push_error("Combat prototype screenshot is empty.")
		world.queue_free()
		quit(1)
		return

	var error: int = image.save_png(output_path)
	if error != OK:
		push_error("Could not save combat screenshot: %s" % error_string(error))
		world.queue_free()
		quit(1)
		return

	var preview_path := output_path.get_basename() + "-2x.png"
	var enlarged: Image = image.duplicate()
	enlarged.resize(image.get_width() * 2, image.get_height() * 2, Image.INTERPOLATE_NEAREST)
	var preview_error: int = enlarged.save_png(preview_path)
	if preview_error != OK:
		push_error("Could not save 2x combat preview: %s" % error_string(preview_error))
		world.queue_free()
		quit(1)
		return

	print("MAPLE2_COMBAT_SCREENSHOT_OK: %d x %d -> %s" % [
		image.get_width(), image.get_height(), output_path
	])
	print("MAPLE2_COMBAT_SCREENSHOT_2X_OK: %d x %d -> %s" % [
		enlarged.get_width(), enlarged.get_height(), preview_path
	])
	world.queue_free()
	quit(0)
