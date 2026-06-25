package sequence.content

import arc.func.Prov
import arc.graphics.Color
import arc.graphics.g2d.Draw
import arc.math.Mathf
import arc.util.Tmp
import mindustry.content.Fx
import mindustry.content.Items
import mindustry.content.Liquids
import mindustry.gen.Building
import mindustry.gen.Sounds
import mindustry.type.Category
import mindustry.type.ItemStack
import mindustry.type.ItemStack.with
import mindustry.type.LiquidStack
import mindustry.world.Block
import mindustry.world.blocks.defense.BuildTurret
import mindustry.world.blocks.defense.RegenProjector
import mindustry.world.blocks.environment.OreBlock
import mindustry.world.blocks.production.GenericCrafter
import mindustry.world.draw.*
import mindustry.world.meta.BuildVisibility
import sequence.SeqMod
import sequence.util.IgnoredLocalName
import sequence.util.IgnoredSequenceElementImpl
import sequence.util.register
import sequence.world.block.distribution.SqConveyor
import sequence.world.block.liquid.SqConduit
import sequence.world.block.power.SqConsumeGenerator
import sequence.world.block.production.SqCrafter

object SqBlocks {
    lateinit var oreIron: Block
    lateinit var oreTin: Block

    lateinit var steamBoiler: Block

    lateinit var steamEngine: Block

    lateinit var mechanicalConduit: Block

    lateinit var mechanicalConveyor: Block

    fun load() {
        // region environment
        oreIron = object : OreBlock("ore-iron", SqItems.ironOre), IgnoredSequenceElementImpl {}
        oreTin = object : OreBlock("ore-tin", SqItems.tinOre), IgnoredSequenceElementImpl {}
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
                DrawLiquidRegion(SqFluids.steam),
                DrawDefault()
            )

            buildType = Prov {
                object : GenericCrafter.GenericCrafterBuild() {
                    override fun efficiencyScale(): Float {
                        return super.efficiencyScale() * (if (items.has(Items.coal, 1)) 2.5f else 1f)
                    }
                }
            }
        }
        // endregion
        // region power
        steamEngine = SqConsumeGenerator("steam-engine").register {
            requirements(Category.power, with(Items.copper, 35, SqItems.iron, 50, SqItems.tin, 25))
            powerProduction = 25f / 60f
            consumeLiquids(*LiquidStack.with(Liquids.water, 1f / 60f, SqFluids.steam, 2f / 60f))
            hasLiquids = true
            size = 4
            generateEffect = Fx.generatespark

            ambientSound = Sounds.loopSmelter
            ambientSoundVolume = 0.06f

            drawer = DrawMulti(DrawRegion("-bottom"), object : DrawPistons() {
                override fun draw(build: Building) {
                    for (i in 0..<sides) {
                        val len = Mathf.absin(
                            build.totalProgress() + sinOffset + sideOffset * sinScl * i,
                            sinScl, sinMag) + lenOffset
                        val angle = angleOffset + i * 360f / sides
                        val reg =
                            if (regiont.found() && (Mathf.equal(angle, 315f) ||
                                        Mathf.equal(angle, 135f))) regiont
                            else if (angle in 135.0..<315.0) region2 else region1
                        if (Mathf.equal(angle, 315f)) Draw.yscl = -1f
                        Tmp.v1.trns(angle, len, -len)
                        Draw.rect(reg, build.x + Tmp.v1.x, build.y + Tmp.v1.y, angle)
                        Draw.yscl = 1f
                    }
                }
            }.register {
                sinMag = -5.6f
                sinScl = Mathf.PI * 4.5f
                sides = 4
                lenOffset = 5.5f
                sideOffset = Mathf.PI / 2
            }, DrawDefault(), DrawGlowRegion().register {
                alpha = 1f
                glowScale = Mathf.PI * 1.125f
                color = Color.valueOf("f0511d")
            })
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
        // region distribution
        mechanicalConveyor = SqConveyor("mechanical-conveyor").register {
            requirements(Category.distribution, with(Items.copper, 1, SqItems.tin, 1))
            health = 13
            speed = 0.018f
            displayedSpeed = 2.5f
            buildCostMultiplier = 8f
        }
        // endregion
        if (!SeqMod.dev) return
        // region dev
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
        // endregion
    }
}
