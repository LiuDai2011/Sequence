package sequence.world.meta.recipe

import arc.struct.Seq
import sequence.core.SqBundle

class ResourceCategory(val name: String) : Comparable<ResourceCategory> {
    val id = uuid()
    val lowerName: String get() = name.lowercase()
    var localizedName: String = SqBundle["resource-category.$lowerName", lowerName]

    override fun compareTo(other: ResourceCategory): Int = id - other.id

    init {
        all.add(this)
    }

    override fun toString(): String = localizedName

    companion object {
        private var _id = 0
        fun uuid() = _id++

        val all = Seq<ResourceCategory>()

        val general = ResourceCategory("general")
        val energy = ResourceCategory("energy")
        val environment = ResourceCategory("environment")
        val spatial = ResourceCategory("spatial")
        val special = ResourceCategory("special")
    }
}
