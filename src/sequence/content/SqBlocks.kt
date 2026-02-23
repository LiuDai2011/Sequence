package sequence.content

import arc.func.Prov
import mindustry.content.Fx
import mindustry.content.Items
import mindustry.content.Liquids
import mindustry.gen.Sounds
import mindustry.type.Category
import mindustry.type.ItemStack
import mindustry.type.ItemStack.with
import mindustry.type.LiquidStack
import mindustry.world.Block
import mindustry.world.blocks.defense.BuildTurret
import mindustry.world.blocks.defense.RegenProjector
import mindustry.world.blocks.environment.OreBlock
import mindustry.world.draw.DrawDefault
import mindustry.world.draw.DrawLiquidRegion
import mindustry.world.draw.DrawMulti
import mindustry.world.draw.DrawRegion
import mindustry.world.meta.BuildVisibility
import sequence.SeqMod
import sequence.core.SeqElem
import sequence.util.IgnoredLocalName
import sequence.util.IgnoredSequenceElementImpl
import sequence.util.register
import sequence.world.block.liquid.SqConduit
import sequence.world.block.power.SqConsumeGenerator
import sequence.world.block.production.SqCrafter

object SqBlocks {
    lateinit var oreIron: Block
    lateinit var oreTin: Block

    lateinit var steamBoiler: Block

    lateinit var steamEngine: Block

    lateinit var mechanicalConduit: Block

    fun load() {
        // region environment
        oreIron = object : OreBlock("ore-iron", SqItems.iron), IgnoredSequenceElementImpl {}
        oreTin = object : OreBlock("ore-tin", SqItems.tin), IgnoredSequenceElementImpl {}
        // endregion
        // region factory
        steamBoiler = SqCrafter("steam-boiler").register {
            requirements(Category.crafting, with(Items.copper, 75, SqItems.iron, 25, SqItems.tin, 15))

            craftEffect = Fx.pulverizeMedium
            outputLiquid = LiquidStack(SqFluids.steam, 1f / 60f)
            craftTime = 60f
            size = 2
            hasLiquids = true
            hasItems = true

            consumeLiquid(Liquids.water, 1f / 60f)
            consumeItem(Items.coal, 1).boost()

            drawer = DrawMulti(
                DrawRegion("-bottom"),
                DrawDefault(),
                DrawLiquidRegion(SqFluids.steam)
            )

            buildType = Prov { object : GenericCrafterBuild() {
                override fun efficiencyScale(): Float {
                    return super.efficiencyScale() * (if(items.has(Items.coal, 1)) 2.5f else 1f)
                }
            } }
        }
        // endregion
        // region power
        steamEngine = SqConsumeGenerator("steam-engine").register {
            requirements(Category.power, with(Items.copper, 35, SqItems.iron, 50, SqItems.tin, 25))
            powerProduction = 25f / 60f
            consumeLiquids(*LiquidStack.with(Liquids.water, 1f / 60f, SqFluids.steam, 2f / 60f))
            hasLiquids = true
            size = 3
            generateEffect = Fx.generatespark

            ambientSound = Sounds.loopSmelter
            ambientSoundVolume = 0.06f
        }
        // endregion
        // region liquid
        mechanicalConduit = SqConduit("mechanical-conduit").register {
            requirements(Category.liquid, with(Items.copper, 1, SqItems.iron, 1))
            liquidCapacity = 5f
            health = 17
            flammabilityScale = 10f / 20f
            explosivenessScale = flammabilityScale
        }
        // endregion
        if (!SeqMod.dev) return
        object : BuildTurret("sandbox-build-tower"), IgnoredLocalName, IgnoredSequenceElementImpl {
            init {
                requirements(Category.effect, BuildVisibility.sandboxOnly, ItemStack.empty)
                range = 5e4f
                size = 1
                buildSpeed = 1e8f
                health = Int.MAX_VALUE
            }
        }
        object : RegenProjector("sandbox-regen-projector"), IgnoredLocalName, IgnoredSequenceElementImpl {
            init {
                requirements(Category.effect, BuildVisibility.sandboxOnly, ItemStack.empty)
                size = 1
                range = 4096
                healPercent = 1e6f
            }
        }
    }

    class SqBlock(name: String) : Block(name), SeqElem {
        var ord: Int = -1
        override val order: Int
            get() = ord
    }
}
