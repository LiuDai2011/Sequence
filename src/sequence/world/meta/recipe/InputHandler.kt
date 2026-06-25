package sequence.world.meta.recipe

import sequence.util.component1
import sequence.util.component2
import sequence.world.meta.recipe.RecipeGraphNode.ResourcePackNode
import sequence.world.meta.recipe.RecipeGraphNode.State

open class InputHandler(val invoker: (State, ResourcePackNode) -> Boolean) {
    operator fun invoke(state: State, input: ResourcePackNode): Boolean = invoker(state, input)

    companion object {
        val default = object : InputHandler(h@{ state, input ->
            for ((resource, amount) in input.resources)
                if (state.resources.get(resource, 0f) < amount.coerceAtLeast(0f))
                    return@h false
            true
        }) {
            override fun toString() = "$"
        }
    }
}