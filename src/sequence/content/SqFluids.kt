package sequence.content

import arc.graphics.Color
import mindustry.content.Liquids
import mindustry.type.Liquid
import sequence.core.SeqElem
import sequence.util.register

object SqFluids {
    lateinit var steam: SqFluid
    lateinit var naturalGas: SqFluid
    lateinit var fuel: SqFluid
    lateinit var heavyOil: SqFluid

    fun load() {
        steam = SqFluid("steam", Color.valueOf("cccccc")).register {
            gas = true
            coolant = false
            incinerable = false
            temperature = 0.95f
            canStayOn.addAll(Liquids.water, Liquids.cryofluid)
        }
    }

    class SqFluid(name: String, color: Color = Color(Color.black)) : Liquid(name, color), SeqElem {
        var ord: Int = -1
        override val order: Int
            get() = ord
    }
}
