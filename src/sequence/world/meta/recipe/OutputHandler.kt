package sequence.world.meta.recipe

import arc.math.Rand
import arc.struct.ObjectFloatMap
import sequence.util.component1
import sequence.util.component2
import sequence.world.meta.recipe.RecipeGraphNode.ResourcePackNode
import sequence.world.meta.recipe.RecipeGraphNode.State

open class OutputHandler(val invoker: (State, ResourcePackNode, (ResourceType, Float) -> Unit) -> Unit) {
    operator fun invoke(state: State, output: ResourcePackNode, handler: (ResourceType, Float) -> Unit) =
        invoker(state, output, handler)

    companion object {
        val default = object : OutputHandler({ state, output, handler ->
            for ((resource, amount) in output.resources) handler(resource, amount)
        }) {
            override fun toString() = "$"
        }
        fun probablyOutputter(probably: ObjectFloatMap<ResourceType>) =
            object : OutputHandler({ state, output, handler ->
                for ((resource, amount) in output.resources)
                    if (rand.random(1f) <= probably[resource, 0f])
                        handler(resource, amount)
            }) {
                override fun toString() = "probablyOutputter($probably)"
            }
        fun probablyChooser(probably: ObjectFloatMap<ResourceType>) =
            object : OutputHandler({ state, output, handler ->
                val total = output.resources.fold(0f) { acc, (res, _) -> acc + probably[res, 0f] }
                if (total > 0f) {
                    var r = rand.random(total)
                    for ((resource, amount) in output.resources) {
                        r -= probably[resource, 0f]
                        if (r <= 0f) {
                            handler(resource, amount)
                            break
                        }
                    }
                }
            }) {
                override fun toString() = "ProbablyChooser($probably)"
            }
        private val rand = Rand()
    }
}