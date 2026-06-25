package sequence.content

import arc.func.Prov
import arc.graphics.Color
import arc.graphics.g2d.Draw
import arc.math.Angles
import arc.math.Interp
import arc.math.Mathf
import arc.math.Rand
import arc.util.Time
import mindustry.Vars
import mindustry.content.Fx
import mindustry.content.Items
import mindustry.content.Liquids
import mindustry.content.StatusEffects
import mindustry.entities.Damage
import mindustry.entities.Effect
import mindustry.entities.bullet.BasicBulletType
import mindustry.entities.bullet.BulletType
import mindustry.entities.bullet.LiquidBulletType
import mindustry.entities.pattern.ShootAlternate
import mindustry.gen.Building
import mindustry.gen.Bullet
import mindustry.gen.Sounds
import mindustry.graphics.Drawf
import mindustry.graphics.Layer
import mindustry.graphics.Pal
import mindustry.type.Category
import mindustry.type.Item
import mindustry.type.ItemStack
import mindustry.type.ItemStack.with
import mindustry.world.Block
import mindustry.world.meta.BuildVisibility
import sequence.core.SqLog
import sequence.util.*
import sequence.world.block.turret.CompositeItemTurret
import sequence.world.meta.recipe.*

object Test {
    fun load() {
        object : CompositeItemTurret("test"), IgnoredLocalName, IgnoredSequenceElementImpl {
            init {
                requirements(Category.turret, with(Items.copper, 35))
                ammo(
                    composite(Items.copper, 1, SqItems.tin, 2),
                    BasicBulletType(2.5f, 9f).register {
                        width = 7f
                        height = 9f
                        lifetime = 60f
                        ammoMultiplier = 2f

                        hitEffect = Fx.hitBulletColor
                        despawnEffect = Fx.hitBulletColor
                        trailColor = Pal.copperAmmoBack
                        backColor = Pal.copperAmmoBack
                        trailColor = Pal.copperAmmoBack
                        frontColor = Pal.copperAmmoFront
                    },
                    composite(Items.copper, 2, SqItems.bronze, 1),
                    BulletType(4f, 30f).register {
                        ammoMultiplier = 10f
                        hitSize = 7f
                        lifetime = 18f
                        pierce = true
                        collidesAir = false
                        statusDuration = 60f * 10
                        shootEffect = Fx.shootPyraFlame
                        hitEffect = Fx.hitFlameSmall
                        despawnEffect = Fx.none
                        status = StatusEffects.burning
                        hittable = false
                    },
                    composite(SqItems.tin, 9, SqItems.bronze, 9, SqItems.iron, 9),
                    BasicBulletType(25f, 999f).register {
                        width = 2.5f
                        height = 11f
                        lifetime = 120f
                        ammoMultiplier = 2f
                        randomAngleOffset = 7.5f
                        knockback = 3.5f
                        rangeChange = 125f
                        pierceCap = 3
                        reloadMultiplier = 3.33f
                        hitEffect = Fx.hitBulletColor
                        despawnEffect = Fx.hitBulletColor
                        trailColor = Pal.copperAmmoBack
                        backColor = Pal.copperAmmoBack
                        trailColor = Pal.copperAmmoBack
                        frontColor = Pal.copperAmmoFront
                    },
                    composite(Items.coal, 5, SqItems.iron, 5),
                    BasicBulletType().register {
                        speed = 20f
                        width = 2.5f
                        height = 11f
                        lifetime = 300f
                        reloadMultiplier = 10f
                        intervalBullets = 10
                        bulletInterval = 2f
                        rangeChange = 125f
                        intervalBullet = LiquidBulletType(Liquids.water).register {
                            lifetime = 450f
                            speed = 4f
                            knockback = 1.7f
                            puddleSize = 8f
                            orbSize = 4f
                            drag = 0.001f
                            ammoMultiplier = 0.4f
                            statusDuration = 60f * 4f
                            damage = 0.2f
                            layer = Layer.bullet - 2f
                            homingPower = 999999f
                            homingRange = 999999f
                        }
                    }
                )
                shoot = ShootAlternate(3.5f)

                recoils = 2

                shootSound = Sounds.shootDuo
                recoil = 0.5f
                shootY = 3f
                reload = 20f
                range = 160f
                shootCone = 15f
                ammoUseEffect = Fx.casing1
                health = 250
                inaccuracy = 2f
                rotateSpeed = 10f
                coolant = consumeCoolant(0.1f)
                coolantMultiplier = 10f
                researchCostMultiplier = 0.05f
                depositCooldown = 2.0f

                itemCapacity = 20

                limitRange(5f)
            }
        }
        object : CompositeItemTurret("test-turret"), IgnoredLocalName, IgnoredSequenceElementImpl {
            init {
                requirements(Category.effect, BuildVisibility.sandboxOnly, ItemStack.empty)
                range = 200f
                size = 1
                health = Int.MAX_VALUE

                val rand = Rand()

                val eff = Effect(25f) { e ->
                    Draw.color(Color.valueOf("e99bf8"))
                    Draw.alpha(e.fout(Interp.circleOut))
                    rand.setSeed(e.id.toLong())
                    val angle = e.rotation
                    val len = rand.random(30f) * e.fin(Interp.circleOut)
                    Drawf.tri(e.x + Angles.trnsx(angle, len), e.y + Angles.trnsy(angle, len), 4f, 3.5f, e.rotation)
                    Draw.reset()
                }

                ammo(
                    composite(Items.copper, 1),
                    object : BasicBulletType(4f, 12f) {
                        override fun draw(b: Bullet?) {
                            b ?: return
                            drawTrail(b)
                            drawParts(b)

                            Draw.color(Color.valueOf("d294cc"))
                            Draw.alpha(b.fout(Interp.circleOut))
                            Drawf.tri(b.x, b.y, 5f * Mathf.sin(b.time / b.lifetime * 10), 25f, b.rotation())
                            Draw.reset()

                            if (Mathf.chance(0.2)) eff.at(b.x, b.y, rand.nextFloat() * 360)
                        }

                        override fun update(b: Bullet?) {
                            super.update(b)
                            b ?: return
                            Damage.damage(b.team, b.x, b.y, 4f, Time.delta * damage * Mathf.pow(2f, rand.random(1f, 6f)))
                        }

                        init {
                            lifetime = 120f
                            ammoMultiplier = 2f
                            pierce = true
                            pierceArmor = true
                            clearEffect()
                            homingRange = lifetime / 2
                            homingPower = 0.08f
                            rangeChange = 150f
                        }
                    }
                )

                recoils = 2
                recoil = 0.5f
                reload = 20f
                range = 160f
                shootCone = 15f
                inaccuracy = 2f
                rotateSpeed = 1000000f

                limitRange(5f)
            }
        }

//        for (item in Vars.content.items()) RecipeGraph.add(RecipeGraphNode[item])
//        for (liquid in Vars.content.liquids()) RecipeGraph.add(RecipeGraphNode[liquid])

        val time = ResourceType["time"]
        val power = ResourceType["power"]
        RecipeGraph.addRecipe(
            constructResourcePack(Liquids.water to 1f, time to 35f),
            constructResourcePack(SqFluids.steam to 1f)
        )
        RecipeGraph.addRecipe(
            constructResourcePack(SqItems.tinOre to 1f, time to 60f),
            constructResourcePack(SqItems.tin to 1f)
        )
        RecipeGraph.addRecipe(
            constructResourcePack(SqItems.ironOre to 1f, time to 90f),
            constructResourcePack(SqItems.iron to 1f)
        )
        RecipeGraph.addRecipe(
            constructResourcePack(SqItems.copperOre to 1f, time to 75f),
            constructResourcePack(Items.copper to 1f)
        )
        RecipeGraph.addRecipe(
            constructResourcePack(
                SqItems.tin to 2f,
                SqItems.iron to 1f,
                power to 8f,
                time to 120f
            ),
            constructResourcePack(SqItems.bronze to 3f)
        )
//        RecipeGraph.addRecipe(
//            constructResourcePack(SqItems.iron to 1f, time to 135f, power to 15f),
//            constructResourcePack(SqItems.magnet to 1f)
//        )
        if (true) {
            val ironPoint = ResourceType("iron-point", ResourceTypes.progress)
            val magnetPoint = ResourceType("magnet-point", ResourceTypes.progress)
            RecipeGraph.addRecipe(
                constructResourcePack(SqItems.iron to 1f),
                constructResourcePack(ironPoint to 135f)
            )
            RecipeGraph.addRecipe(
                constructResourcePack(ironPoint to 1f, time to 1f, power to 15f / 135f),
                constructResourcePack(magnetPoint to 1f)
            )
            RecipeGraph.addRecipe(
                constructResourcePack(magnetPoint to 135f),
                constructResourcePack(SqItems.magnet to 1f)
            )
        }
        RecipeGraph.addRecipe(
            constructResourcePack(SqItems.iron to 2f, time to 360f),
            constructResourcePack(SqItems.magnet to 1f, SqItems.iron to 2f),
            oHandler = OutputHandler.probablyChooser(constructResourcePack(
                SqItems.iron to .9f, SqItems.magnet to .1f
            ))
        )
        SqLog.info(RecipeGraph.toString()
            .replace("RecipeNode", "RpN")
            .replace("ResourcePackNode", "RPN")
            .replace("ResourceNode", "RsN")
            .replace("input", "ip")
            .replace("output", "op")
            .replace("handler", "hdr")
        )
        val state = RecipeGraphNode.State(constructResourcePack(
            SqItems.iron to 8f, power to 999999f, time to 800f
        ))
        for (recipe in RecipeGraph.recipes) if (recipe.valid(state)) SqLog.debug(recipe)

        object : Block("test-power"), IgnoredLocalName, IgnoredSequenceElementImpl {
            init {
                size = 2
                requirements(Category.effect, ItemStack.empty)
                update = true
                hasPower = true
                hasItems = true
                itemCapacity = 999
                acceptsItems = true
                solid = true
                destructible = true
                buildType = Prov { object : Building() {
                    val resources = RecipeGraphNode.State()

                    override fun updateTile() {
                        super.updateTile()
                        resources.add(time, Time.delta)
                        val graph = this.power.graph
                        val lastPower = (graph.batteryStored + graph.powerBalance * Time.delta) * graph.satisfaction
                        resources[power] = lastPower
                        resources.resources.keys()
                            .filter { it.category == ResourceTypes.item }
                            .forEach { resources[it] = 0f }
                        items.each { item, i -> resources[ResourceType[item]] = i.toFloat() }
                        val costInvoker: (ResourceType, Float) -> Unit = { type, amount ->
                            resources.add(type, -amount)
                        }
                        val outputInvoker: (ResourceType, Float) -> Unit = { type, amount ->
                            resources.add(type, amount)
                        }
                        while (true) {
                            var flag = true
                            for (recipe in RecipeGraph.recipes)
                                if (recipe.valid(resources)) {
                                    recipe.cHandler(resources, recipe.input, costInvoker)
                                    recipe.oHandler(resources, recipe.output, outputInvoker)
                                    flag = false
                                }
                            if (flag) break
                        }
                        graph.transferPower(resources[power] - lastPower)
                        for ((type, amount) in resources.resources)
                            if (type.category == ResourceTypes.item)
                                items.set(Vars.content.item(type.name), Mathf.floor(amount))
                        SqLog.info(resources)
                    }

                    override fun itemTaken(item: Item) {
                        resources.add(ResourceType[item], -1f)
                    }

                    override fun acceptItem(source: Building?, item: Item?): Boolean {
                        return items.get(item) < getMaximumAccepted(item)
                    }
                } }
            }
        }
    }
}