package sequence.world.meta

import arc.Core
import arc.math.Mathf
import arc.scene.Element
import arc.scene.style.TextureRegionDrawable
import arc.scene.ui.ImageButton
import arc.scene.ui.layout.Cell
import arc.scene.ui.layout.Collapser
import arc.scene.ui.layout.Table
import arc.struct.ObjectMap
import arc.util.Nullable
import arc.util.Scaling
import arc.util.Strings
import mindustry.Vars
import mindustry.content.StatusEffects
import mindustry.ctype.UnlockableContent
import mindustry.entities.bullet.BulletType
import mindustry.entities.bullet.EmpBulletType
import mindustry.entities.bullet.LaserBulletType
import mindustry.gen.Icon
import mindustry.graphics.Pal
import mindustry.ui.Styles
import mindustry.world.blocks.defense.turrets.Turret
import mindustry.world.meta.StatUnit
import mindustry.world.meta.StatValue
import mindustry.world.meta.StatValues

object SqStatValues {
    fun <T> ammo(
        map: ObjectMap<T, BulletType>,
        icon: (T) -> StatValue = { t ->
            StatValue {
                if (t !is UnlockableContent) return@StatValue
                it.table { title: Table ->
                    val type = map[t]
                    title.image(t.uiIcon).size((3 * 8).toFloat()).padRight(4f).right().scaling(Scaling.fit)
                        .top().with { i -> StatValues.withTooltip(i, t, false) }
                    title.add(t.localizedName).padRight(10f).left().top()
                    if (type.displayAmmoMultiplier && type.statLiquidConsumed > 0f) {
                        title.add("[stat]" + StatValues.fixValue(type.statLiquidConsumed / type.ammoMultiplier * 60f) + " [lightgray]" + StatUnit.perSecond.localized())
                    }
                }
                it.row()
            }
        }
    ): StatValue = StatValue { table ->
        table.row()

        val orderedKeys = map.keys().toSeq()
        orderedKeys.sort()

        for (t in orderedKeys) {
            val type = map.get(t)
            if (type.spawnUnit != null && type.spawnUnit.weapons.size > 0) {
                ammo(ObjectMap.of(t, type.spawnUnit.weapons.first().bullet), icon).display(table)
                continue
            }

            table.table(Styles.grayPanel) { bt ->
                bt.left().top().defaults().padRight(3f).left()
                icon(t).display(bt)

                val compact = false

                if (type.damage > 0 && (type.collides || type.splashDamage <= 0)) {
                    bt.add(
                        Core.bundle.format(
                            "bullet.damage",
                            type.damage
                        ) + (if (type.continuousDamage() > 0) "[lightgray] ~ [stat]" + Core.bundle.format(
                            "bullet.damage",
                            type.continuousDamage()
                        ) + StatUnit.perSecond.localized() else "")
                    )
                }

                if (type.buildingDamageMultiplier != 1f) {
                    sep(
                        bt,
                        Core.bundle.format(
                            "bullet.buildingdamage",
                            ammoStat((type.buildingDamageMultiplier * 100 - 100).toInt().toFloat())
                        )
                    )
                }

                if (type.rangeChange != 0f && !compact) {
                    sep(
                        bt,
                        Core.bundle.format("bullet.range", ammoStat(type.rangeChange / Vars.tilesize))
                    )
                }

                if (type.shieldDamageMultiplier != 1f) {
                    sep(
                        bt,
                        Core.bundle.format(
                            "bullet.shielddamage",
                            ammoStat((type.shieldDamageMultiplier * 100 - 100).toInt().toFloat())
                        )
                    )
                }

                if (type.splashDamage > 0) {
                    sep(
                        bt,
                        Core.bundle.format(
                            "bullet.splashdamage",
                            type.splashDamage.toInt(),
                            Strings.fixed(type.splashDamageRadius / Vars.tilesize, 1)
                        )
                    )
                }

                if (type.statLiquidConsumed <= 0f && !compact && !Mathf.equal(
                        type.ammoMultiplier,
                        1f
                    ) && type.displayAmmoMultiplier && (t !is Turret || t.displayAmmoMultiplier)
                ) {
                    sep(bt, Core.bundle.format("bullet.multiplier", type.ammoMultiplier.toInt()))
                }

                if (!compact && !Mathf.equal(type.reloadMultiplier, 1f)) {
                    val `val` = (type.reloadMultiplier * 100 - 100).toInt()
                    sep(bt, Core.bundle.format("bullet.reload", ammoStat(`val`.toFloat())))
                }

                if (type.knockback > 0) {
                    sep(bt, Core.bundle.format("bullet.knockback", Strings.autoFixed(type.knockback, 2)))
                }

                if (type.healPercent > 0f) {
                    sep(bt, Core.bundle.format("bullet.healpercent", Strings.autoFixed(type.healPercent, 2)))
                }

                if (type.healAmount > 0f) {
                    sep(bt, Core.bundle.format("bullet.healamount", Strings.autoFixed(type.healAmount, 2)))
                }

                if (type.pierce || type.pierceCap != -1) {
                    sep(
                        bt,
                        if (type.pierceCap == -1) "@bullet.infinitepierce" else Core.bundle.format(
                            "bullet.pierce",
                            type.pierceCap
                        )
                    )
                }

                if (type.incendAmount > 0) {
                    sep(bt, "@bullet.incendiary")
                }

                if (type.homingPower > 0.01f) {
                    sep(bt, "@bullet.homing")
                }

                if (type.lightning > 0) {
                    sep(
                        bt,
                        Core.bundle.format(
                            "bullet.lightning",
                            type.lightning,
                            if (type.lightningDamage < 0) type.damage else type.lightningDamage
                        )
                    )
                }

                if (type is LaserBulletType && type.lightningSpacing > 0) {
                    val count = (type.length / type.lightningSpacing).toInt() * 2 + 2
                    val damage = if (type.lightningDamage < 0) type.damage else type.lightningDamage
                    sep(bt, Core.bundle.format("bullet.lightning", count, damage))
                    note(
                        bt,
                        Core.bundle.format(
                            "bullet.lightninginterval",
                            Strings.autoFixed(type.lightningSpacing / Vars.tilesize, 2),
                            Strings.autoFixed(type.lightningLength.toFloat(), 2)
                        )
                    )?.left()
                }

                if (type is EmpBulletType && type.radius > 0f) {
                    sep(
                        bt,
                        Core.bundle.format("bullet.empradius", Strings.fixed(type.radius / Vars.tilesize, 1))
                    )
                    if (type.timeDuration > 0f && type.timeIncrease > 1f) {
                        sep(
                            bt, Core.bundle.format(
                                "bullet.empboost", Strings.autoFixed(type.timeIncrease * 100f, 2),
                                Strings.autoFixed(type.timeDuration / 60f, 1)
                            ) + " " + StatUnit.seconds.localized()
                        )
                    }
                    if (type.timeDuration > 0f && type.powerSclDecrease < 1f) {
                        sep(
                            bt, Core.bundle.format(
                                "bullet.empslowdown",
                                "[negstat]" + Strings.autoFixed(
                                    (type.powerSclDecrease - 1f) * 100f,
                                    2
                                ),
                                Strings.autoFixed(type.timeDuration / 60f, 1)
                            ) + " " + StatUnit.seconds.localized()
                        )
                    }
                    if (!Mathf.equal(type.powerDamageScl, 1f)) {
                        sep(
                            bt,
                            Core.bundle.format("bullet.empdamage", Strings.autoFixed(type.powerDamageScl * 100f, 2))
                        )
                    }
                    if (type.hitUnits) {
                        sep(
                            bt, Core.bundle.format(
                                "bullet.empunitdamage",
                                (if (type.unitDamageScl < 1f) "[negstat]" else "") + Strings.autoFixed(
                                    type.unitDamageScl * 100f,
                                    2
                                )
                            )
                        )
                    }
                }

                if (type.pierceArmor) {
                    sep(bt, "@bullet.armorpierce")
                }

                if (type.armorMultiplier != 1f) {
                    if (type.armorMultiplier > 1f) {
                        sep(
                            bt,
                            Core.bundle.format("bullet.armorweakness", (type.armorMultiplier * 100).toInt())
                        )
                    } else if (Mathf.sign(type.armorMultiplier) == 1) {
                        sep(
                            bt,
                            Core.bundle.format("bullet.armorpiercing", ((1 - type.armorMultiplier) * 100).toInt())
                        )
                    } else {
                        sep(bt, Core.bundle.format("bullet.antiarmor", (-type.armorMultiplier)))
                    }
                }

                if (type.maxDamageFraction > 0) {
                    sep(
                        bt,
                        Core.bundle.format("bullet.maxdamagefraction", (type.maxDamageFraction * 100).toInt())
                    )
                }

                if (type.suppressionRange > 0) {
                    sep(
                        bt,
                        Core.bundle.format(
                            "bullet.suppression",
                            Strings.autoFixed(type.suppressionDuration / 60f, 2),
                            Strings.fixed(type.suppressionRange / Vars.tilesize, 1)
                        )
                    )
                }

                if (type.status !== StatusEffects.none) {
                    sep(
                        bt,
                        (if (type.status.hasEmoji()) type.status.emoji() else "") + "[stat]" + type.status.localizedName + (if (type.status.reactive) "" else ("[lightgray] ~ [stat]" +
                                Strings.autoFixed(
                                    type.statusDuration / 60f,
                                    1
                                ) + "[lightgray] " + Core.bundle.get("unit.seconds")))
                    ).with { c: Element -> StatValues.withTooltip(c, type.status) }
                }

                if (!type.targetMissiles) {
                    sep(bt, "@bullet.notargetsmissiles")
                }

                if (!type.targetBlocks) {
                    sep(bt, "@bullet.notargetsbuildings")
                }

                if (type.intervalBullet != null) {
                    bt.row()

                    val ic = Table()
                    ammo(ObjectMap.of(t, type.intervalBullet), icon).display(ic)
                    val coll = Collapser(ic, true)
                    coll.setDuration(0.1f)

                    bt.table { it: Table? ->
                        it!!.left().defaults().left()
                        it.add(
                            Core.bundle.format(
                                "bullet.interval",
                                Strings.autoFixed(type.intervalBullets / type.bulletInterval * 60, 2)
                            )
                        )
                        it.button(Icon.downOpen, Styles.emptyi) { coll.toggle(false) }
                            .update { i: ImageButton? ->
                                i!!.style.imageUp = (if (!coll.isCollapsed) Icon.upOpen else Icon.downOpen)
                            }.size(8f).padLeft(16f).expandX()
                    }
                    bt.row()
                    bt.add(coll)
                }

                if (type.fragBullet != null) {
                    bt.row()

                    val fc = Table()
                    ammo(ObjectMap.of(t, type.fragBullet), icon).display(fc)
                    val coll = Collapser(fc, true)
                    coll.setDuration(0.1f)

                    bt.table { ft: Table? ->
                        ft!!.left().defaults().left()
                        ft.add(Core.bundle.format("bullet.frags", type.fragBullets))
                        ft.button(Icon.downOpen, Styles.emptyi) { coll.toggle(false) }
                            .update { i: ImageButton? ->
                                i!!.style.imageUp = (if (!coll.isCollapsed) Icon.upOpen else Icon.downOpen)
                            }.size(8f).padLeft(16f).expandX()
                    }
                    bt.row()
                    bt.add(coll)
                }

                if (type.spawnBullets != null && type.spawnBullets.size > 0) {
                    bt.row()

                    val sc = Table()
                    for (spawn in type.spawnBullets) {
                        if (spawn.showStats)
                            ammo(ObjectMap.of(t, spawn), icon).display(sc)
                    }
                    val coll = Collapser(sc, true)
                    coll.setDuration(0.1f)

                    bt.table { st: Table? ->
                        st!!.left().defaults().left()
                        st.add(Core.bundle.format("bullet.spawnBullets", type.spawnBullets.size))
                        if (sc.getChildren().size > 0) st.button(
                            Icon.downOpen,
                            Styles.emptyi
                        ) { coll.toggle(false) }.update { i: ImageButton? ->
                            i!!.style.imageUp = (if (!coll.isCollapsed) Icon.upOpen else Icon.downOpen)
                        }.size(8f).padLeft(16f).expandX()
                    }
                    bt.row()
                    bt.add(coll)
                }
            }.padLeft(5f).padTop(5f).padBottom(5f).growX().margin(10f)
            table.row()
        }
    }

    private fun sep(table: Table, text: String): Cell<*> {
        table.row()
        return table.add(text)
    }

    private fun note(table: Table, text: String?): Cell<*>? {
        table.row()
        return table.table { t: Table? ->
            if (noteIcon != null) {
                noteIcon!!.minWidth = 15f
                noteIcon!!.minHeight = 15f
                t!!.image(noteIcon).color(Pal.stat).scaling(Scaling.fit).padRight(6f).padLeft(12f)
            }
            t!!.add(text)
        }
    }

    private fun ammoStat(`val`: Float): String {
        return (if (`val` > 0) "[stat]+" else "[negstat]") + Strings.autoFixed(`val`, 1)
    }

    @Nullable
    var noteIcon: TextureRegionDrawable? =
        if (Icon.arrowNoteSmall != null) TextureRegionDrawable(Icon.arrowNoteSmall) else null
}