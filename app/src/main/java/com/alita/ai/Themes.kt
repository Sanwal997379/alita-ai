package com.alita.ai

data class AlitaTheme(val name: String, val accent: Long, val bg: Long)

val ALITA_THEMES = listOf(
    AlitaTheme("Lava Red", 0xFFFF3B30, 0xFF2A0606),
    AlitaTheme("Desert Sunset", 0xFFD9822B, 0xFF2B1A0E),
    AlitaTheme("Candy Pink", 0xFFFF5FA8, 0xFF2B0A1A),
    AlitaTheme("Beach Gold", 0xFFFFA64D, 0xFF2B1606),
    AlitaTheme("Galaxy Blue", 0xFF2F6BFF, 0xFF050B2A),
    AlitaTheme("Forest Green", 0xFF3DDC84, 0xFF062414),
    AlitaTheme("Cyber Teal", 0xFF1FE5D0, 0xFF04262A),
    AlitaTheme("Ice Blue", 0xFF7FD4FF, 0xFF0B1E2B),
    AlitaTheme("Autumn Orange", 0xFFFF8A1F, 0xFF2A1204),
    AlitaTheme("Neon Night", 0xFFE040FB, 0xFF14062B),
    AlitaTheme("Sakura Pink", 0xFFFF8FC7, 0xFF2A0F1C),
    AlitaTheme("Royal Purple", 0xFF9D4DFF, 0xFF160A2B),
    AlitaTheme("Midnight Silver", 0xFFC0C6D6, 0xFF0A0C10),
    AlitaTheme("Rose Gold", 0xFFE8B4A0, 0xFF1E120E)
)

/** Preview image for each ALiTA model, same order as ALITA_THEMES (file-number order of the uploaded designs). */
val ALITA_MODEL_IMAGES = listOf(
    R.drawable.model_01, R.drawable.model_02, R.drawable.model_03, R.drawable.model_04,
    R.drawable.model_05, R.drawable.model_06, R.drawable.model_07, R.drawable.model_08,
    R.drawable.model_09, R.drawable.model_10, R.drawable.model_11, R.drawable.model_12,
    R.drawable.model_13, R.drawable.model_14
)
