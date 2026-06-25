package sequence.core

import mindustry.Vars

object SqSettings {
    var simplify = false

    fun load() {
        Vars.ui.settings.addCategory("seq") { t ->
            t.checkPref("simplify", true)
        }
    }
}