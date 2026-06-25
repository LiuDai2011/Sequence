package sequence.world.meta.recipe

import arc.struct.ObjectMap
import arc.struct.Seq
import mindustry.Vars
import mindustry.ctype.UnlockableContent
import sequence.core.SqBundle

class ResourceType(val name: String, val category: ResourceTypes) : Comparable<ResourceType> {
    val id = uuid()
    val lowerName: String get() = name.lowercase()
    var localizedName: String = SqBundle["resource-type.$lowerName", lowerName]

    override fun compareTo(other: ResourceType): Int = id - other.id

    constructor(name: String, category: ResourceTypes, content: UnlockableContent) : this(name, category) {
        localizedName = content.localizedName
        mappedContent.put(content, this)
    }

    init {
        all.add(this)
        mapped.put(name, this)
    }

    override fun toString(): String = localizedName

    companion object {
        private var _id = 0
        fun uuid() = _id++

        val all = Seq<ResourceType>()
        private val mappedContent = ObjectMap<UnlockableContent, ResourceType>()
        private val mapped = ObjectMap<String, ResourceType>()

        fun find(content: UnlockableContent): ResourceType = mappedContent[content]
        operator fun get(content: UnlockableContent) = find(content)
        fun find(name: String): ResourceType = mapped[name]
        operator fun get(name: String) = find(name)

        init {
            for (item in Vars.content.items()) ResourceType(item.name, ResourceTypes.item, item)
            for (liquid in Vars.content.liquids()) ResourceType(liquid.name, ResourceTypes.fluid, liquid)
            ResourceType("time", ResourceTypes.time)
            ResourceType("power", ResourceTypes.power)
            ResourceType("neutron", ResourceTypes.neutron)
        }

        // TODO
    }
}