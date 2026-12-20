shader_type canvas_item;

uniform sampler2D screen_texture : hint_screen_texture, repeat_disable, filter_nearest;
uniform float waterline = 0.64;
uniform float reflection_strength = 0.35;
uniform float wave_pixels = 1.8;

void fragment() {
	float mask = texture(TEXTURE, UV).a;
	float mirrored_y = clamp(waterline - (SCREEN_UV.y - waterline), 0.0, 1.0);
	float wave = sin(UV.y * 74.0 + TIME * 1.35) * wave_pixels / 720.0;
	vec2 reflected_uv = vec2(clamp(SCREEN_UV.x + wave, 0.0, 1.0), mirrored_y);
	vec3 reflected = texture(screen_texture, reflected_uv).rgb;
	vec3 wet_tint = reflected * vec3(0.42, 0.74, 0.82);
	COLOR = vec4(wet_tint, mask * reflection_strength);
}
