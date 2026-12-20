shader_type canvas_item;

uniform sampler2D screen_texture : hint_screen_texture, repeat_disable, filter_nearest;
uniform float waterline = 0.64;
uniform float reflection_strength = 0.58;
uniform float wave_pixels = 3.0;

void fragment() {
	float mask = texture(TEXTURE, UV).a;
	float mirrored_y = clamp(waterline - (SCREEN_UV.y - waterline), 0.0, 1.0);
	float wave = sin(UV.y * 74.0 + TIME * 1.35) * wave_pixels / 720.0;
	vec2 reflected_uv = vec2(clamp(SCREEN_UV.x + wave, 0.0, 1.0), mirrored_y);
	vec3 reflected = texture(screen_texture, reflected_uv).rgb;
	float ripple = 0.88 + 0.12 * sin(UV.y * 110.0 + TIME * 2.4);
	vec3 wet_tint = reflected * vec3(0.68, 0.92, 1.08) * ripple;
	COLOR = vec4(wet_tint, mask * reflection_strength);
}
