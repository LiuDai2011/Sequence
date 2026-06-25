package sequence.util

import arc.struct.ObjectFloatMap
import mindustry.content.Fx
import mindustry.ctype.UnlockableContent
import mindustry.entities.bullet.BulletType
import mindustry.type.Item
import mindustry.type.ItemStack
import sequence.world.meta.recipe.ResourceType

typealias MUnit = mindustry.gen.Unit

inline fun <reified T : SignBase> Any.hasSign() = this is T

operator fun ItemStack.component1(): Item = item
operator fun ItemStack.component2(): Int = amount

operator fun <K> ObjectFloatMap.Entry<K>.component1(): K = key
operator fun <K> ObjectFloatMap.Entry<K>.component2(): Float = value
operator fun <K> ObjectFloatMap<K>.set(key: K, value: Float) = put(key, value)

fun <K> constructObjectFloatMap(vararg entries: Pair<K, Float>): ObjectFloatMap<K> {
    val r = ObjectFloatMap<K>()
    for ((k, v) in entries) r.put(k, v)
    return r
}
fun constructResourcePack(vararg entries: Pair<Any, Float>): ObjectFloatMap<ResourceType> {
    val r = ObjectFloatMap<ResourceType>()
    for ((k, v) in entries) r.put(when (k) {
        is String -> ResourceType[k]
        is ResourceType -> k
        is UnlockableContent -> ResourceType[k]
        else -> throw IllegalArgumentException("Illegal entry key type. ")
    }, v)
    return r
}

fun BulletType.clearEffect() {
    hitEffect = Fx.none
    shootEffect = Fx.none
    despawnEffect = Fx.none
    healEffect = Fx.none
    smokeEffect = Fx.none
    chargeEffect = Fx.none
    trailEffect = Fx.none
}