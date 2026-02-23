package sequence.content

import mindustry.content.Fx
import mindustry.content.Items
import mindustry.content.Liquids
import mindustry.content.StatusEffects
import mindustry.entities.bullet.BasicBulletType
import mindustry.entities.bullet.BulletType
import mindustry.entities.bullet.LiquidBulletType
import mindustry.entities.pattern.ShootAlternate
import mindustry.gen.Sounds
import mindustry.graphics.Layer
import mindustry.graphics.Pal
import mindustry.type.Category
import mindustry.type.ItemStack.with
import sequence.util.IgnoredLocalName
import sequence.util.IgnoredSequenceElementImpl
import sequence.util.register
import sequence.world.block.turret.CompositeItemTurret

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
    }
}