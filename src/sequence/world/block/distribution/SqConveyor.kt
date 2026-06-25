package sequence.world.block.distribution

import mindustry.world.blocks.distribution.Conveyor
import sequence.core.SeqElem

class SqConveyor(name: String) : Conveyor(name), SeqElem {
    var ord: Int = -1
    override val order: Int
        get() = ord
}