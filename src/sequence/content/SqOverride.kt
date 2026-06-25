package sequence.content

import arc.Events
import mindustry.content.Blocks
import mindustry.content.Items
import mindustry.ctype.UnlockableContent
import mindustry.game.EventType.ClientLoadEvent
import mindustry.type.Category
import mindustry.type.ItemStack.with
import mindustry.world.blocks.environment.OreBlock
import mindustry.world.blocks.production.Drill
import mindustry.world.blocks.production.Pump
import mindustry.world.consumers.ConsumeLiquid
import mindustry.world.consumers.ConsumeLiquidBase
import mindustry.world.meta.Stats
import sequence.graphic.SqColor

object SqOverride {
    fun setup() {
        Blocks.mechanicalDrill.override<Drill> {
            requirements(Category.production, with(Items.copper, 12, SqItems.iron, 6))
            hasPower = true
            drillTime = 600f
            consumePower(5f / 60f)
            findConsumer<ConsumeLiquid?> { f -> f is ConsumeLiquidBase && f.booster }?.amount = 4.8f / 60f
        }
        Blocks.pneumaticDrill.override<Drill> {
            requirements(Category.production, with(Items.copper, 24, SqItems.iron, 15, SqItems.bronze, 9))
            hasPower = true
            drillTime = 280f
            consumePower(8.1f / 60f)
            findConsumer<ConsumeLiquid?> { f -> f is ConsumeLiquidBase && f.booster }?.amount = 5.6f / 60f
        }
        Blocks.laserDrill.override<Drill> {
            drillTime = 200f
            liquidBoostIntensity = 1.95f
            consumePower(21.2f / 60f)
            findConsumer<ConsumeLiquid?> { f -> f is ConsumeLiquidBase && f.booster }?.amount = 8.4f / 60f
        }
        Blocks.blastDrill.override<Drill> {
            drillTime = 175f
            liquidBoostIntensity = 2.04f
            consumePower(46.8f / 60f)
            findConsumer<ConsumeLiquid?> { f -> f is ConsumeLiquidBase && f.booster }?.amount = 9.8f / 60f
        }
        Blocks.mechanicalPump.override<Pump> {
            requirements(Category.liquid, with(Items.copper, 25, SqItems.iron, 15, SqItems.tin, 15))
            pumpAmount = 1.02f / 60f
            liquidCapacity = 20f
        }
        Blocks.oreCopper.override<OreBlock> {
            setup(SqItems.copperOre)
        }
        Blocks.oreLead.override<OreBlock> {
            setup(SqItems.leadOre)
        }
        Events.on(ClientLoadEvent::class.java) {
            SqContentMap.init()
            Blocks.itemSource.health = Int.MAX_VALUE
            Blocks.liquidSource.health = Int.MAX_VALUE
            Blocks.powerSource.health = Int.MAX_VALUE
            Blocks.payloadSource.health = Int.MAX_VALUE
            Blocks.heatSource.health = Int.MAX_VALUE
            Blocks.itemVoid.health = Int.MAX_VALUE
            Blocks.liquidVoid.health = Int.MAX_VALUE
            Blocks.powerVoid.health = Int.MAX_VALUE
            Blocks.payloadVoid.health = Int.MAX_VALUE
        }
    }

    fun addOverrideTag(content: UnlockableContent) {
        content.description = content.description ?: ""
        content.description += "\n[#${SqColor.LiuDai}]Override by [#${SqColor.NedKelly}]Sequence[]"
    }

    fun <T : UnlockableContent> T.setupStats(): Stats {
        checkStats()
        return this.stats
    }

    inline fun <reified T : UnlockableContent> UnlockableContent.override(builder: T.() -> Unit) {
        addOverrideTag(this)
        builder(this as T)
    }
}
