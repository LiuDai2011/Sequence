package sequence.content

import arc.graphics.Color
import mindustry.type.Item
import sequence.core.SeqElem
import sequence.util.register

object SqItems {
    lateinit var copperOre: SqItem
    lateinit var leadOre: SqItem
    lateinit var ironOre: SqItem
    lateinit var tinOre: SqItem
    lateinit var iron: SqItem
    lateinit var tin: SqItem
    lateinit var bronze: SqItem
    lateinit var magnet: SqItem

    fun load() {
        copperOre = SqItem("copper-ore", Color.valueOf("b9855e")).register {
            hardness = 1
            cost = 0.5f
            alwaysUnlocked = true
        }
        leadOre = SqItem("lead-ore", Color.valueOf("625b7b")).register {
            hardness = 1
            cost = 0.7f
        }
        ironOre = SqItem("iron-ore", Color.valueOf("9b9a9a")).register {
            hardness = 1
            cost = 0.5f
            alwaysUnlocked = true
        }
        tinOre = SqItem("tin-ore", Color.valueOf("bfbebe")).register {
            hardness = 1
            cost = 0.75f
            alwaysUnlocked = true
        }
        iron = SqItem("iron", Color.valueOf("bdbcbc")).register {
            cost = 0.5f
        }
        tin = SqItem("tin", Color.valueOf("eeeded")).register {
            cost = 0.75f
        }
        bronze = SqItem("bronze", Color.valueOf("d7be64")).register {
            cost = 0.9f
        }
        magnet = SqItem("magnet", Color.valueOf("1a1d1d")).register {
            cost = 1.5f
        }
    }

    class SqItem(name: String, color: Color = Color(Color.black)) : Item(name, color), SeqElem {
        var ord: Int = -1
        override val order: Int
            get() = ord
    }
}
