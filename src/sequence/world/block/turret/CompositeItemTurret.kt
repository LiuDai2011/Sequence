package sequence.world.block.turret

import arc.func.Prov
import arc.scene.ui.layout.Table
import arc.struct.ObjectMap
import arc.struct.OrderedMap
import arc.util.Scaling
import mindustry.entities.bullet.BulletType
import mindustry.gen.Building
import mindustry.graphics.Pal
import mindustry.type.Item
import mindustry.type.ItemStack
import mindustry.type.ItemStack.with
import mindustry.ui.Bar
import mindustry.world.blocks.defense.turrets.Turret
import mindustry.world.meta.Stat
import mindustry.world.meta.StatUnit
import mindustry.world.meta.StatValue
import mindustry.world.meta.StatValues
import mindustry.world.meta.StatValues.withTooltip
import mindustry.world.modules.ItemModule
import sequence.core.SeqElem
import sequence.util.component1
import sequence.util.component2
import sequence.world.meta.SqStatValues

class CompositeItemTurret(name: String) : Turret(name), SeqElem {
    var ord: Int = -1
    override val order: Int
        get() = ord

    var ammoTypes: ObjectMap<CompositeItem, BulletType> = OrderedMap()
    var acceptItems: MutableSet<Item> = mutableSetOf()

    init {
        hasItems = true
        buildType = Prov { CompositeItemTurretBuild() }
    }

    fun ammo(vararg objects: Any) {
        ammoTypes = OrderedMap.of(*objects)
    }

    fun composite(vararg items: Any) = CompositeItem(with(*items))

    override fun init() {
        super.init()
        for (k in ammoTypes.keys()) {
            for ((item, _) in k.items) {
                acceptItems.add(item)
            }
        }
    }

    fun limitRange(margin: Float) {
        for (entry in ammoTypes.entries()) {
            limitRange(entry.value, margin)
        }
    }

    override fun setBars() {
        super.setBars()
        addBar("ammo") { it: CompositeItemTurretBuild ->
            Bar("stat.ammo", Pal.ammo) { it.totalAmmo.toFloat() / maxAmmo }
        }
    }

    override fun setStats() {
        super.setStats()
        stats.remove(Stat.itemCapacity)
        stats.add(Stat.ammo, SqStatValues.ammo(ammoTypes) { t ->
            StatValue {
                it.table { title: Table ->
                    val type = ammoTypes[t]
                    for ((item, amount) in t.items)
                        title.add(StatValues.stack(item, amount)).size((3 * 8).toFloat()).padRight(4f).right().scaling(Scaling.fit)
                            .top().with { i -> withTooltip(i, item, false) }
                    if (displayAmmoMultiplier && type.statLiquidConsumed > 0f) {
                        title.add("[stat]" + StatValues.fixValue(type.statLiquidConsumed / type.ammoMultiplier * 60f) + " [lightgray]" + StatUnit.perSecond.localized())
                    }
                }
                it.row()
            }
        })
        stats.add(Stat.ammoCapacity, (maxAmmo / ammoPerShot).toFloat(), StatUnit.shots)
    }

    inner class CompositeItemTurretBuild : TurretBuild() {
        override fun updateTile() {
            unit.ammo(unit.type().ammoCapacity.toFloat() * totalAmmo / maxAmmo)
            super.updateTile()
            var canResupply: Boolean
            do canResupply = tryResupply()
            while (canResupply)
        }

        override fun removeStack(item: Item?, amount: Int): Int = 0

        override fun acceptItem(source: Building, item: Item): Boolean {
            return acceptItems.contains(item) && items.get(item) < itemCapacity
        }

        fun tryResupply(): Boolean {
            if (totalAmmo >= maxAmmo) return false
            for (at in ammoTypes) {
                if (at.key.match(items)) {
                    items.remove(at.key.items)
                    ammo.add(Entry(at.key, at.value.ammoMultiplier.toInt()))
                    totalAmmo += at.value.ammoMultiplier.toInt()
                    return true
                }
            }
            return false
        }
    }

    data class CompositeItem(val items: Array<ItemStack>) : Comparable<CompositeItem> {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false
            other as CompositeItem
            return items.contentEquals(other.items)
        }
        override fun hashCode(): Int = items.contentHashCode()
        private var id: UInt = 0u
        init {
            items.sort()
            for ((item, _) in items) id = id * Short.MAX_VALUE.toUInt() + item.id.toUInt()
        }

        fun match(im: ItemModule): Boolean {
            for ((item, amount) in items) if (im.get(item) < amount) return false
            return true
        }

        override fun compareTo(other: CompositeItem): Int = id.compareTo(other.id)
    }

    open inner class Entry(var item: CompositeItem, amount: Int) : AmmoEntry() {
        init {
            this.amount = amount
        }
        override fun type(): BulletType = ammoTypes[item]
        override fun toString(): String = "Entry(item=$item, amount=$amount)"
    }
}