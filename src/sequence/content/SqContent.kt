package sequence.content

import sequence.SeqMod.Companion.dev
import sequence.core.ClassPutter
import sequence.core.SqSettings
import sequence.ui.SqUI
import sequence.util.EntityRegister

object SqContent {
    fun loadContent() {
        SqStatusEffects.load()
        SqItems.load()
        SqFluids.load()
        SqBulletTypes.load()
        SqBlocks.load()
        SqUnitTypes.load()
        EntityRegister.load()

        SqOverride.setup()
        SqUI.load()

        ClassPutter()

        if (dev) Test.load()
    }

    fun init() {
        SqSettings.load()
    }
}
