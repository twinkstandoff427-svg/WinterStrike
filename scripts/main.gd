extends Node3D

const BOT_SCRIPT = preload("res://scripts/bot.gd")
var player: CharacterBody3D
var info: Label
var bot_count: int = 0

func _ready() -> void:
    player = get_node("Player")
    info = get_node("HUD/Info")
    _build_winter_arena()
    _spawn_bots(3)
    _setup_mobile_hud()
    info.text = "WINTER STRIKE | TRAINING | Targets: %d" % bot_count

func _build_winter_arena() -> void:
    var ground := StaticBody3D.new()
    ground.name = "SnowGround"
    var mesh := MeshInstance3D.new()
    var plane := PlaneMesh.new()
    plane.size = Vector2(42.0, 42.0)
    mesh.mesh = plane
    var mat := StandardMaterial3D.new()
    mat.albedo_color = Color(0.78, 0.88, 0.94)
    mat.roughness = 1.0
    mesh.material_override = mat
    ground.add_child(mesh)
    var col := CollisionShape3D.new()
    var box := BoxShape3D.new()
    box.size = Vector3(42.0, 0.3, 42.0)
    col.shape = box
    col.position.y = -0.15
    ground.add_child(col)
    add_child(ground)

    for i in range(12):
        var cover := StaticBody3D.new()
        var block := MeshInstance3D.new()
        var block_mesh := BoxMesh.new()
        block_mesh.size = Vector3(2.2, 1.4, 1.1)
        block.mesh = block_mesh
        var block_mat := StandardMaterial3D.new()
        block_mat.albedo_color = Color(0.30, 0.64, 0.78) if i % 2 == 0 else Color(0.82, 0.91, 0.96)
        block.material_override = block_mat
        cover.add_child(block)
        var bc := CollisionShape3D.new()
        var bs := BoxShape3D.new()
        bs.size = block_mesh.size
        bc.shape = bs
        cover.add_child(bc)
        cover.position = Vector3(-12.0 + float(i % 6) * 4.8, 0.7, -8.0 + float(i / 6) * 15.0)
        add_child(cover)

func _spawn_bots(amount: int) -> void:
    for i in range(amount):
        var bot := CharacterBody3D.new()
        bot.set_script(BOT_SCRIPT)
        bot.position = Vector3(-6.0 + i * 6.0, 1.0, -8.0)
        add_child(bot)
        bot_count += 1

func _setup_mobile_hud() -> void:
    var hud := get_node("HUD")
    var help := Label.new()
    help.text = "Arrows: move | Mouse: look | FIRE: tag targets"
    help.position = Vector2(18.0, 54.0)
    help.add_theme_font_size_override("font_size", 16)
    hud.add_child(help)

    var fire := Button.new()
    fire.text = "FIRE"
    fire.position = Vector2(1080.0, 570.0)
    fire.size = Vector2(150.0, 90.0)
    fire.pressed.connect(_fire)
    hud.add_child(fire)

    var forward := Button.new()
    forward.text = "MOVE"
    forward.position = Vector2(30.0, 560.0)
    forward.size = Vector2(130.0, 90.0)
    forward.button_down.connect(func(): player.set_meta("mobile_forward", true))
    forward.button_up.connect(func(): player.set_meta("mobile_forward", false))
    hud.add_child(forward)

func _fire() -> void:
    var camera: Camera3D = player.get_node("Head/Camera3D")
    var query := PhysicsRayQueryParameters3D.create(
        camera.global_position,
        camera.global_position + -camera.global_basis.z * 45.0
    )
    query.exclude = [player.get_rid()]
    var hit := get_world_3d().direct_space_state.intersect_ray(query)
    if not hit.is_empty() and hit.collider.has_method("take_tag"):
        hit.collider.take_tag()
        info.text = "WINTER STRIKE | TARGET TAGGED"
