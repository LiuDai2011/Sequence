package sequence.world.meta.recipe

import arc.struct.Seq
import sequence.core.SqBundle

class ResourceTypes(val name: String, val category: ResourceCategory) : Comparable<ResourceTypes> {
    val id = uuid()
    val lowerName: String get() = name.lowercase()
    var localizedName: String = SqBundle["resource-types.$lowerName", lowerName]

    override fun compareTo(other: ResourceTypes): Int = id - other.id

    init {
        all.add(this)
    }

    override fun toString(): String = localizedName

    companion object {
        private var _id = 0
        fun uuid() = _id++

        val all = Seq<ResourceTypes>()

        val item = ResourceTypes("item", ResourceCategory.general)
        val fluid = ResourceTypes("fluid", ResourceCategory.general)
        val power = ResourceTypes("power", ResourceCategory.energy)
        val heat = ResourceTypes("heat", ResourceCategory.energy)
        val neutron = ResourceTypes("neutron", ResourceCategory.energy)
        val radiation = ResourceTypes("radiation", ResourceCategory.energy)
        val temperature = ResourceTypes("temperature", ResourceCategory.environment)
        val pressure = ResourceTypes("pressure", ResourceCategory.environment)
        val space = ResourceTypes("space", ResourceCategory.spatial)
        val time = ResourceTypes("time", ResourceCategory.special)
        val progress = ResourceTypes("progress", ResourceCategory.special)
    }
}