package sequence.world.meta.recipe

import arc.struct.ObjectFloatMap
import arc.struct.ObjectMap
import mindustry.ctype.UnlockableContent
import sequence.util.constructObjectFloatMap
import sequence.util.constructResourcePack
import sequence.util.set

class RecipeGraphNode {
    sealed class Node {
        val id = uuid()
    }
    sealed class Resource : Node()
    class ResourceNode(val resource: ResourceType) : Resource() {
        override fun toString(): String = "ResourceNode<$id>[${resource}]"
    }
    class ResourcePackNode(val resources: ObjectFloatMap<ResourceType>) : Resource() {
        constructor(vararg entries: Pair<ResourceType, Float>) : this(constructObjectFloatMap(*entries))
        override fun toString(): String = "ResourcePackNode<$id>${resources}"
    }
    class RecipeNode(
        val input: ResourcePackNode,
        val output: ResourcePackNode,
        val iHandler: InputHandler = InputHandler.default,
        val cHandler: CostHandler = CostHandler.default,
        val oHandler: OutputHandler = OutputHandler.default
    ) : Node() {
        override fun toString(): String =
            "RecipeNode<$id>[input=$input, output=$output, handler=($iHandler, $cHandler, $oHandler)]"
        fun valid(state: State) = iHandler(state, input)
    }

    data class State(var resources: ObjectFloatMap<ResourceType> = constructResourcePack()) {
        override fun toString() = "State$resources"
        fun add(type: ResourceType, amount: Float) {
            resources[type] = resources[type, 0f] + amount
        }
        operator fun set(type: ResourceType, amount: Float) {
            resources[type] = amount
        }
        operator fun get(type: ResourceType) = resources[type, 0f]
    }

    companion object {
        private var _id = 0
        fun uuid() = _id++

        private val mappedResourceNode = ObjectMap<ResourceType, Node>()
        fun <T> find(arg: T) =
            when (arg) {
                is String -> mappedResourceNode[ResourceType[arg], { ResourceNode(ResourceType[arg]) }]
                is UnlockableContent -> mappedResourceNode[ResourceType[arg], { ResourceNode(ResourceType[arg]) }]
                is ResourceType -> mappedResourceNode[arg, { ResourceNode(arg) }]
                else -> throw IllegalArgumentException("Illegal arg type. ")
            }!!
        operator fun <T> get(arg: T) = find(arg)
    }
}
