package sequence.world.meta.recipe

import arc.struct.IntMap
import arc.struct.ObjectFloatMap
import arc.struct.Seq
import mindustry.ctype.UnlockableContent
import sequence.util.component1
import sequence.util.component2
import sequence.world.meta.recipe.RecipeGraphNode.Node
import sequence.world.meta.recipe.RecipeGraphNode.ResourcePackNode

object RecipeGraph {
    val nodes = IntMap<Node>()
    val edges = IntMap<Seq<Node>>()
    val recipeMap = IntMap<RecipeGraphNode.RecipeNode>()
    val recipes: IntMap.Values<RecipeGraphNode.RecipeNode> get() = recipeMap.values()

    fun add(node: Node) {
        if (!nodes.containsKey(node.id)) {
            nodes.put(node.id, node)
            if (node is RecipeGraphNode.RecipeNode) recipeMap.put(node.id, node)
        }
    }

    fun add(u: Node, v: Node) {
        add(u)
        add(v)
        edges[u.id, { Seq() }].addUnique(v)
    }

    fun <U, V> add(u: U, v: V) {
        val s = when (u) {
            is Node -> u
            is UnlockableContent -> RecipeGraphNode[u]
            is String -> RecipeGraphNode[u]
            is ResourceType -> RecipeGraphNode[u]
            else -> throw IllegalArgumentException("Illegal u type. ")
        }
        val t = when (v) {
            is Node -> v
            is UnlockableContent -> RecipeGraphNode[v]
            is String -> RecipeGraphNode[v]
            is ResourceType -> RecipeGraphNode[v]
            else -> throw IllegalArgumentException("Illegal v type. ")
        }
        add(s, t)
    }

    fun addRecipe(
        input: ObjectFloatMap<ResourceType>,
        output: ObjectFloatMap<ResourceType>,
        iHandler: InputHandler = InputHandler.default,
        cHandler: CostHandler = CostHandler.default,
        oHandler: OutputHandler = OutputHandler.default
    ) {
        val ip = ResourcePackNode(input)
        val op = ResourcePackNode(output)
        val rn = RecipeGraphNode.RecipeNode(ip, op, iHandler, cHandler, oHandler)
        add(rn)
        for ((key, _) in input) add(key, rn)
        for ((key, _) in output) add(rn, key)
    }

    override fun toString(): String {
        return "RecipeGraph(nodes=$nodes, edges=$edges)"
    }
}