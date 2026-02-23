package sequence.content

import arc.graphics.Color
import mindustry.type.Item
import sequence.core.SeqElem
import sequence.util.register

object SqItems {
    lateinit var iron: SqItem
    lateinit var tin: SqItem
    lateinit var bronze: SqItem

    fun load() {
        iron = SqItem("iron", Color.valueOf("bdbcbc")).register {
            hardness = 1
            cost = 0.5f
            alwaysUnlocked = true
        }
        tin = SqItem("tin", Color.valueOf("eeeded")).register {
            hardness = 1
            cost = 0.75f
            alwaysUnlocked = true
        }
        bronze = SqItem("bronze", Color.valueOf("d7be64")).register {
            cost = 0.9f
        }
    }

    class SqItem(name: String, color: Color = Color(Color.black)) : Item(name, color), SeqElem {
        var ord: Int = -1
        override val order: Int
            get() = ord
    }
}
