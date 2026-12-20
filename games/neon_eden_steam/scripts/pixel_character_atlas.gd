extends RefCounted
class_name PixelCharacterAtlas

# Hand-authored 2D pixel sprites. Each character has a distinct silhouette,
# clothing palette and two alternating movement frames. No generated images.

const SPRITES := {
	"player": [
		[
			".....HHHHHH.....",
			"....HHHHHHHH....",
			"...HHHSSSSHHH...",
			"..HHSSSESSSSHH..",
			"..HSSSSSSSSSSH..",
			"...SSSSSSSSSS...",
			"....NNNNNNNN....",
			"...CCCCCCCCCC...",
			"..CCCTTCCCCCC...",
			"..CCCTTCCCCCC...",
			"...CCCCMCCCCC...",
			"....PPPPPPPP....",
			"...PPP.PPPP.....",
			"...PPP.PPPP.....",
			"..BBB...BBB.....",
			"..BBB...BBB....."
		],
		[
			".....HHHHHH.....",
			"....HHHHHHHH....",
			"...HHHSSSSHHH...",
			"..HHSSSESSSSHH..",
			"..HSSSSSSSSSSH..",
			"...SSSSSSSSSS...",
			"....NNNNNNNN....",
			"...CCCCCCCCCC...",
			"..CCCTTCCCCCC...",
			"..CCCTTCCCCCC...",
			"...CCCCMCCCCC...",
			"....PPPPPPPP....",
			"....PPPP.PPP....",
			"...PPP...PPP....",
			"...BBB...BBB....",
			"...BBB...BBB...."
		]
	],
	"kai": [
		[
			"......HHHHHH....",
			".....HHHHHHHH...",
			"....HHHHHHHHHH..",
			"....HSSSSSSSHH..",
			".....SSSESSSS...",
			".....SSSSSSSS...",
			"......NNNNNN....",
			"...CCCCCCCCCC...",
			"..CCCCCTCCCCCC..",
			"..CCCCCCTCCCCC..",
			"...CCCCCCMCCC...",
			"....PPPPPPPP....",
			"...PPP.PPPP.....",
			"...PPP.PPPP.....",
			"..BBB...BBB.....",
			"..BBB...BBB....."
		],
		[
			"......HHHHHH....",
			".....HHHHHHHH...",
			"....HHHHHHHHHH..",
			"....HSSSSSSSHH..",
			".....SSSESSSS...",
			".....SSSSSSSS...",
			"......NNNNNN....",
			"...CCCCCCCCCC...",
			"..CCCCCTCCCCCC..",
			"..CCCCCCTCCCCC..",
			"...CCCCCCMCCC...",
			"....PPPPPPPP....",
			"....PPPP.PPP....",
			"...PPP...PPP....",
			"...BBB...BBB....",
			"...BBB...BBB...."
		]
	],
	"auntie": [
		[
			".....HHHHHH.....",
			"...HHHHHHHHHH...",
			"..HHHHHHHHHHHH..",
			"..HHSSSSSSSSHH..",
			"...SSSESSSSSS...",
			"...SSSSSSSSSS...",
			"....AAAAAA......",
			"..CCCCCCCCCCCC..",
			".CCCTTTTTTCCCC..",
			".CCCTTTTTTCCCC..",
			"..CCCCCCCCCCCC..",
			"...PPPPPPPPPP...",
			"...PPPPPPPPPP...",
			"...PPP....PPP...",
			"..BBBB....BBBB..",
			"..BBBB....BBBB.."
		],
		[
			".....HHHHHH.....",
			"...HHHHHHHHHH...",
			"..HHHHHHHHHHHH..",
			"..HHSSSSSSSSHH..",
			"...SSSESSSSSS...",
			"...SSSSSSSSSS...",
			"....AAAAAA......",
			"..CCCCCCCCCCCC..",
			".CCCTTTTTTCCCC..",
			".CCCTTTTTTCCCC..",
			"..CCCCCCCCCCCC..",
			"...PPPPPPPPPP...",
			"....PPPPPPPP....",
			"...PPP....PPP...",
			"...BBBB..BBBB...",
			"...BBBB..BBBB..."
		]
	],
	"doctor": [
		[
			".....HHHHHH.....",
			"....HHHHHHHH....",
			"...HHHHHHHHHH...",
			"...HSSSSSSSS....",
			"....SSSESSSS....",
			"....SSSSSSSS....",
			".....NNNNNN.....",
			"..CCCCCCCCCCCC..",
			"..CTCCCCCCCTCC..",
			"..CTCCCCCCCTCC..",
			"..CCCCMCCCCCCC..",
			"...CCCCCCCCCC...",
			"...PPPPPPPPPP...",
			"...PPP....PPP...",
			"..BBB......BBB..",
			"..BBB......BBB.."
		],
		[
			".....HHHHHH.....",
			"....HHHHHHHH....",
			"...HHHHHHHHHH...",
			"...HSSSSSSSS....",
			"....SSSESSSS....",
			"....SSSSSSSS....",
			".....NNNNNN.....",
			"..CCCCCCCCCCCC..",
			"..CTCCCCCCCTCC..",
			"..CTCCCCCCCTCC..",
			"..CCCCMCCCCCCC..",
			"...CCCCCCCCCC...",
			"...PPPPPPPPPP...",
			"....PPP...PPP...",
			"...BBB....BBB...",
			"...BBB....BBB..."
		]
	]
}

static func roles() -> Array:
	return SPRITES.keys()

static func get_frame(role: String, animation_phase: float = 0.0) -> Array:
	if not SPRITES.has(role):
		return []
	var frames: Array = SPRITES[role]
	var frame_index := posmod(floori(animation_phase), frames.size())
	return frames[frame_index].duplicate()
