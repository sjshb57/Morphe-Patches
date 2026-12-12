package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideTaxiPromotionPopupPatch = patch(
    name = "Hide Taxi Promotion Popup",
    description = "Hides promotional popups on the taxi home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/homepage/scene/card/NewHomeFullScreenCard;"
        val entity = "Lmap/android/baidu/rentcaraar/homepage/entry/activity/model/OperationEntity;"
        val method = mutableClassDefBy(owner).methods.single {
            it.name == "showActivityBanner" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(entity)
        }
        val index = method.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "$entity->getPromoPushActivity()Ljava/util/ArrayList;"
        )
        val instructions = checkNotNull(method.implementation).instructions
        val result = instructions[index + 1]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT) { "Unexpected taxi promotion list result" }
        val register = result.registersUsed.single()
        val insertIndex = index + 2
        val branch = instructions[insertIndex]
        check(branch.opcode == Opcode.IF_EQZ && branch.registersUsed.single() == register &&
            !instructions.hasBranchTargetIn(insertIndex..insertIndex)) {
            "Unexpected taxi promotion list branch"
        }

        method.addInstruction(insertIndex, "const/4 v$register, 0x0")
    }
}
