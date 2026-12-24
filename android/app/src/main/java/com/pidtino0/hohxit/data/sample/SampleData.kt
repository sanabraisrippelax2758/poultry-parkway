package com.pidtino0.hohxit.data.sample

import com.pidtino0.hohxit.R

data class LegendEntry(
    val spriteRes: Int,
    val titleRes: Int,
    val bodyRes: Int
)

object SampleData {

    val roadLegend: List<LegendEntry> = listOf(
        LegendEntry(
            spriteRes = R.drawable.sprite_2,
            titleRes = R.string.legend_supply_title,
            bodyRes = R.string.legend_supply_body
        ),
        LegendEntry(
            spriteRes = R.drawable.sprite_3,
            titleRes = R.string.legend_decoy_title,
            bodyRes = R.string.legend_decoy_body
        ),
        LegendEntry(
            spriteRes = R.drawable.sprite_4,
            titleRes = R.string.legend_barrier_title,
            bodyRes = R.string.legend_barrier_body
        ),
        LegendEntry(
            spriteRes = R.drawable.sprite_5,
            titleRes = R.string.legend_egg_title,
            bodyRes = R.string.legend_egg_body
        )
    )
}
