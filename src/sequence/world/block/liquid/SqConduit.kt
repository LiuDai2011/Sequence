package sequence.world.block.liquid

import mindustry.world.blocks.liquid.Conduit
import sequence.core.SeqElem

class SqConduit(name: String) : Conduit(name), SeqElem {
    var ord: Int = -1
    override val order: Int
        get() = ord
}