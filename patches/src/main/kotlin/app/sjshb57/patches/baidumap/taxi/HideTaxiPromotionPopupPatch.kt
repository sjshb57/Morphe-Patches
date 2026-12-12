package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
    description = "Hides large-image promotional popups on the taxi home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/homepage/scene/card/NewHomeFullScreenCard;"
        val entity = "Lmap/android/baidu/rentcaraar/homepage/entry/activity/model/OperationEntity;"
        val promotion = "Lmap/android/baidu/rentcaraar/common/model/Entrance\$PromoPushActivity;"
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

        method.addInstructions(
            insertIndex,
            """
                if-eqz v$register, :keep_promotions
                new-instance t0, Ljava/util/ArrayList;
                invoke-direct { t0, v$register }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                invoke-virtual { t0 }, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
                move-result-object t1

                :filter_promotions
                invoke-interface { t1 }, Ljava/util/Iterator;->hasNext()Z
                move-result t2
                if-eqz t2, :filtered_promotions
                invoke-interface { t1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object t2
                instance-of t3, t2, $promotion
                if-eqz t3, :filter_promotions
                check-cast t2, $promotion
                iget t2, t2, $promotion->type:I
                const/4 t3, 0x2
                if-ne t2, t3, :filter_promotions
                invoke-interface { t1 }, Ljava/util/Iterator;->remove()V
                goto :filter_promotions

                :filtered_promotions
                move-object v$register, t0
                :keep_promotions
            """.trimIndent()
        )
    }
}
