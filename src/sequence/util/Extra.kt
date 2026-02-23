package sequence.util

import mindustry.gen.Unit
import mindustry.type.Item
import mindustry.type.ItemStack

typealias MUnit = Unit

inline fun <reified T : SignBase> Any.hasSign() = this is T

operator fun ItemStack.component1(): Item = item
operator fun ItemStack.component2(): Int = amount