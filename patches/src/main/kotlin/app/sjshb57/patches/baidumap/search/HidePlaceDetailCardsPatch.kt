package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val PLACE_DETAIL_FILTER = "Lapp/morphe/extension/baidumap/search/PlaceDetailFilter;"

private val placeDetailCardsPatch = patch {
    extendWith("extensions/baidumap.mpe")

    execute {
        mutableClassDefBy("Lcom/baidu/mapframework/braavos/CallbackContext;").methods.single {
            it.name == "success" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }.addInstructions(0, """
            invoke-static {p1}, $PLACE_DETAIL_FILTER->filter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """.trimIndent())
    }
}

@Suppress("unused")
val hidePlaceDetailFeedPatch = placeDetailCardPatch(
    name = "Hide Place Detail Feed",
    description = "Hides the recommendation feed on place detail pages.",
    filter = "hideFeed",
)

@Suppress("unused")
val hidePlaceDetailHotelRecommendationsPatch = placeDetailCardPatch(
    name = "Hide Place Detail Hotel Recommendations",
    description = "Hides nearby hotel recommendations on place detail pages.",
    filter = "hideHotels",
)

@Suppress("unused")
val hidePlaceDetailMorePatch = placeDetailCardPatch(
    name = "Hide Place Detail More Section",
    description = "Hides cards in the More section, including related notes and nearby gas station recommendations.",
    filter = "hideMore",
)

@Suppress("unused")
val hidePlaceDetailBusinessRecommendationsPatch = placeDetailCardPatch(
    name = "Hide Place Detail Business Recommendations",
    description = "Hides recommendations for similar businesses on place detail pages.",
    filter = "hideRelatedBusinesses",
)

private fun placeDetailCardPatch(name: String, description: String, filter: String) = patch(
    name = name,
    description = description,
    default = true,
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")
    dependsOn(placeDetailCardsPatch)

    execute {
        mutableClassDefBy(PLACE_DETAIL_FILTER).methods.single {
            it.name == filter && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.returnEarly(true)
    }
}
