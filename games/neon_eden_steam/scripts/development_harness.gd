extends Control

func _ready() -> void:
	_build_screen()


func _build_screen() -> void:
	var background := ColorRect.new()
	background.color = Color("#07121b")
	background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(background)

	var frame := PanelContainer.new()
	frame.position = Vector2(72, 58)
	frame.size = Vector2(1136, 604)
	var frame_style := StyleBoxFlat.new()
	frame_style.bg_color = Color("#0e202c")
	frame_style.border_color = Color("#285e68")
	frame_style.set_border_width_all(2)
	frame_style.set_corner_radius_all(8)
	frame.add_theme_stylebox_override("panel", frame_style)
	add_child(frame)

	var column := VBoxContainer.new()
	column.add_theme_constant_override("separation", 18)
	frame.add_child(column)

	var heading := Label.new()
	heading.text = "NEON EDEN: AFTERLIGHT"
	heading.add_theme_font_size_override("font_size", 34)
	heading.add_theme_color_override("font_color", Color("#c8f2ed"))
	column.add_child(heading)

	var subtitle := Label.new()
	subtitle.text = "STEAM EDITION  |  GODOT 4.8  |  純 2D 專案"
	subtitle.add_theme_font_size_override("font_size", 16)
	subtitle.add_theme_color_override("font_color", Color("#72c8ca"))
	column.add_child(subtitle)

	var divider := HSeparator.new()
	column.add_child(divider)

	var status := Label.new()
	status.text = "目前階段：核心系統建置，不是可遊玩交付版"
	status.add_theme_font_size_override("font_size", 22)
	status.add_theme_color_override("font_color", Color("#f1c27b"))
	column.add_child(status)

	var explanation := Label.new()
	explanation.text = "已建立雨港首章的任務／分支結局、經濟、釣魚、修理、日夜時間、角色關係與版本化本機存檔核心。"
	explanation.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	explanation.add_theme_font_size_override("font_size", 18)
	explanation.add_theme_color_override("font_color", Color("#d7e5e8"))
	column.add_child(explanation)

	var art_notice := Label.new()
	art_notice.text = "正式角色、街景、鏡頭與動畫尚未整合。為遵守原參考圖的高細節純 2D 像素美術規範，本專案不使用幾何人形或臨時場景假裝成品。"
	art_notice.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	art_notice.add_theme_font_size_override("font_size", 16)
	art_notice.add_theme_color_override("font_color", Color("#b6c8cc"))
	column.add_child(art_notice)

	var objective := Label.new()
	objective.text = "目前任務資料：" + GameState.get_objective_text()
	objective.add_theme_font_size_override("font_size", 18)
	objective.add_theme_color_override("font_color", Color("#9fe4d6"))
	column.add_child(objective)

	var clock := Label.new()
	clock.text = "遊戲時間：" + GameState.get_clock_text()
	clock.add_theme_font_size_override("font_size", 16)
	clock.add_theme_color_override("font_color", Color("#b6c8cc"))
	column.add_child(clock)

	var spacer := Control.new()
	spacer.size_flags_vertical = Control.SIZE_EXPAND_FILL
	column.add_child(spacer)

	var footer := Label.new()
	footer.text = "開發入口：games/neon_eden_steam/  |  自動測試：tests/smoke_test.gd  |  完整交接：docs/GPT_START_HERE.md"
	footer.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	footer.add_theme_font_size_override("font_size", 14)
	footer.add_theme_color_override("font_color", Color("#82a6ae"))
	column.add_child(footer)
