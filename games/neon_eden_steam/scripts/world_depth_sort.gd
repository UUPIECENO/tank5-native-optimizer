extends RefCounted
class_name WorldDepthSort

# Stable painter order, back-to-front by foot/pivot Y and then X.
static func sort_by_pivot(items: Array) -> Array:
	var sorted := items.duplicate()
	sorted.sort_custom(func(a, b):
		var a_item: Dictionary = a
		var b_item: Dictionary = b
		var a_y := float(a_item.get("sort_y", 0.0))
		var b_y := float(b_item.get("sort_y", 0.0))
		if is_equal_approx(a_y, b_y):
			return float(a_item.get("sort_x", 0.0)) < float(b_item.get("sort_x", 0.0))
		return a_y < b_y
	)
	return sorted
