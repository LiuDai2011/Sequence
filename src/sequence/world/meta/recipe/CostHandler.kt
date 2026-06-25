package sequence.world.meta.recipe

import sequence.util.component1
import sequence.util.component2
import sequence.world.meta.recipe.RecipeGraphNode.ResourcePackNode
import sequence.world.meta.recipe.RecipeGraphNode.State

open class CostHandler(val invoker: (State, ResourcePackNode, (ResourceType, Float) -> Unit) -> Unit) {
    operator fun invoke(state: State, input: ResourcePackNode, handler: (ResourceType, Float) -> Unit) =
        invoker(state, input, handler)

    companion object {
        val default = object : CostHandler({ state, input, handler ->
            for ((resource, amount) in input.resources) handler(resource, amount)
        }) {
            override fun toString() = "$"
        }
    }
}