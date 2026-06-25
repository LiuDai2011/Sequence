package sequence.world.block.production

import mindustry.world.blocks.production.GenericCrafter
import sequence.core.SeqElem

class SqCrafter(name: String) : GenericCrafter(name), SeqElem {
    var ord: Int = -1
    override val order: Int
        get() = ord
}