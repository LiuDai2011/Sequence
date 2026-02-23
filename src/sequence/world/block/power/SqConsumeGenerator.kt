package sequence.world.block.power

import mindustry.world.blocks.power.ConsumeGenerator
import sequence.core.SeqElem

class SqConsumeGenerator(name: String) : ConsumeGenerator(name), SeqElem {
    var ord: Int = -1
    override val order: Int
        get() = ord
}