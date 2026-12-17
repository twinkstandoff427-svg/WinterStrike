extends CharacterBody3D

signal tagged(target: Node3D)

var hp: int = 3
var move_speed: float = 1.2
var target: Node3D
var turn_timer: float = 0.0

func _ready() -> void:
    var mesh := MeshInstance3D.new()
    var capsule_mesh := CapsuleMesh.new()
    capsule_mesh.radius = 0.38
    capsule_mesh.height = 1.65
    mesh.mesh = capsule_mesh
    var material := StandardMaterial3D.new()
    material.albedo_color = Color(0.12, 0.35, 0.48)
    material.roughness = 0.9
    mesh.material_override = material
    add_child(mesh)

    var collision := CollisionShape3D.new()
    var shape := CapsuleShape3D.new()
    shape.radius = 0.38
    shape.height = 1.65
    collision.shape = shape
    add_child(collision)

    target = get_tree().current_scene.get_node_or_null("Player")

func _physics_process(delta: float) -> void:
    if not is_instance_valid(target):
        return
    turn_timer -= delta
    if turn_timer <= 0.0:
        turn_timer = randf_range(1.0, 2.5)
        rotate_y(randf_range(-1.2, 1.2))
    if not is_on_floor():
        velocity.y -= 18.0 * delta
    var toward := target.global_position - global_position
    toward.y = 0.0
    if toward.length() > 5.0:
        velocity.x = toward.normalized().x * move_speed
        velocity.z = toward.normalized().z * move_speed
        look_at(Vector3(target.global_position.x, global_position.y, target.global_position.z))
    else:
        velocity.x = move_toward(velocity.x, 0.0, 5.0 * delta)
        velocity.z = move_toward(velocity.z, 0.0, 5.0 * delta)
    move_and_slide()

func take_tag() -> void:
    hp -= 1
    if hp <= 0:
        queue_free()
