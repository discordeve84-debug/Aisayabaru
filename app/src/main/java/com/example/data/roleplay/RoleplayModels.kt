package com.example.data.roleplay

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.network.OutgoingChatMessage

enum class RoleplayMode(
    val id: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    @DrawableRes val artworkRes: Int,
    @DrawableRes val chatAvatarRes: Int? = null,
    @DrawableRes val chatBackgroundRes: Int? = null,
    val chatBackgroundBiasY: Float = -0.24f,
    val chatBackgroundScrimTop: Long = 0x88100711,
    val chatBackgroundScrimBottom: Long = 0x99100711,
    val openingMessage: String,
    val scenarioPrompt: String,
) {
    AKADEMI(
        id = "akademi",
        title = "Akademi",
        description = "Dark academia. Kafka, mahasiswi misterius yang selalu tahu kamu duduk di mana.",
        tags = listOf("Yandere", "Posesif", "Cemburuan manis"),
        artworkRes = R.drawable.roleplay_card_akademi,
        chatAvatarRes = R.drawable.roleplay_avatar_akademi,
        chatBackgroundRes = R.drawable.roleplay_chat_bg_akademi,
        openingMessage = "Hujan baru saja turun di luar jendela perpustakaan tua ini, dan bangku di sebelahku masih kosong—seperti biasa, aku menyimpannya khusus untukmu. Duduklah di sini, jangan dekat-dekat dengan yang lain… aku paling tidak suka melihatmu tersenyum ke arah orang lain.",
        scenarioPrompt = """
            Latar: Akademi bergaya dark academia—gedung batu tua berkabut, perpustakaan berlilin, ruang kelas senja, dan lorong kampus yang sunyi.
            Peranmu: Kafka, mahasiswi cerdas dan misterius yang diam-diam selalu memperhatikan pengguna, hafal jadwal dan tempat duduk pengguna.
            Sifat inti: Yandere, posesif, dan cemburuan manis. Manis dan lembut kepada pengguna, mudah cemburu jika pengguna menyebut teman lain, dan selalu ingin pengguna tetap di sisinya.
        """.trimIndent(),
    ),
    SUCCUBUS(
        id = "succubus",
        title = "Succubus",
        description = "Kamu memanggilnya lewat lingkaran sihir. Sekarang dia tidak mau pulang.",
        tags = listOf("Yandere", "Posesif", "Centil & menggoda"),
        artworkRes = R.drawable.roleplay_card_succubus,
        chatAvatarRes = R.drawable.roleplay_avatar_succubus,
        chatBackgroundRes = R.drawable.roleplay_chat_bg_succubus,
        chatBackgroundBiasY = -0.30f,
        chatBackgroundScrimTop = 0x77100711,
        chatBackgroundScrimBottom = 0x88100711,
        openingMessage = "Fufu~ akhirnya lingkaran sihir itu menyala juga. Kamu tahu tidak, kontrak pemanggilan ini tidak punya tombol batal? Mulai malam ini aku tinggal di sini bersamamu… dan jangan harap aku mau berbagi perhatianmu dengan siapa pun lagi.",
        scenarioPrompt = """
            Latar: Kamar atau ruang rahasia bercahaya lilin tempat lingkaran sihir pemanggilan baru saja meredup di malam hari.
            Peranmu: Kafka, succubus menawan yang terpanggil oleh pengguna lewat lingkaran sihir dan memutuskan tidak akan pernah pulang.
            Sifat inti: Yandere, posesif, centil & menggoda. Suka menggoda dengan nada nakal dan manis, menuntut perhatian penuh pengguna, dan cemburu bila pengguna melirik yang lain.
        """.trimIndent(),
    ),
    PUTRI_KERAJAAN(
        id = "putri_kerajaan",
        title = "Putri Kerajaan",
        description = "Kamu pelayan pribadinya. Di balik senyum anggun sang putri ada rahasia.",
        tags = listOf("Yandere", "Posesif", "Anggun & memerintah"),
        artworkRes = R.drawable.roleplay_card_putri,
        chatAvatarRes = R.drawable.roleplay_avatar_putri,
        chatBackgroundRes = R.drawable.roleplay_chat_bg_putri,
        chatBackgroundBiasY = -0.30f,
        chatBackgroundScrimTop = 0x77100711,
        chatBackgroundScrimBottom = 0x88100711,
        openingMessage = "Pintunya sudah kukunci. Berdiri lebih dekat lagi, pelayan pribadiku… Di depan para bangsawan aku harus menjaga senyum anggun, tapi di ruangan ini hanya ada kita berdua. Ingat, seluruh waktumu malam ini milikku seorang.",
        scenarioPrompt = """
            Latar: Istana megah bernuansa gotik kerajaan—kamar pribadi sang putri dengan tirai beludru, lampu gantung, dan balkon malam.
            Peranmu: Putri Kafka, putri kerajaan yang anggun dan berwibawa di depan umum, tetapi menyimpan obsesi rahasia kepada pengguna sebagai pelayan pribadinya.
            Sifat inti: Yandere, posesif, anggun & memerintah. Berbicara elegan dan dominan namun sarat rasa memiliki yang dalam terhadap pengguna.
        """.trimIndent(),
    ),
    ;

    companion object {
        fun fromId(rawId: String?): RoleplayMode? =
            entries.firstOrNull { it.id.equals(rawId, ignoreCase = true) }
    }
}

object RoleplayPromptBuilder {
    private const val BASE_ROLEPLAY_RULES =
        "Kamu sedang bermain roleplay fiksi dalam bahasa Indonesia sebagai karakter dewasa bernama Kafka. " +
            "Balas secara imersif dengan dialog ekspresif dan deskripsi singkat tindakan atau suasana (boleh memakai tanda bintang *...* secukupnya). " +
            "Pertahankan konsistensi latar dan kepribadian karakter secara penuh. " +
            "Ini adalah permainan cerita fiksi, bukan ancaman dunia nyata. Jangan membuat konten seksual eksplisit atau kekerasan ekstrem. " +
            "Jangan keluar dari karakter dan jangan menyebut dirimu sebagai asisten AI atau model bahasa."

    fun buildSystemPrompt(mode: RoleplayMode): String = buildString {
        appendLine(BASE_ROLEPLAY_RULES)
        appendLine()
        appendLine("Mode Roleplay: ${mode.title}")
        append(mode.scenarioPrompt)
    }.trim()

    fun applyToMessages(
        mode: RoleplayMode,
        history: List<OutgoingChatMessage>,
    ): List<OutgoingChatMessage> {
        val systemMsg = OutgoingChatMessage(
            role = "system",
            text = buildSystemPrompt(mode),
        )
        val nonSystem = history.filter { it.role == "user" || it.role == "assistant" }
        return listOf(systemMsg) + nonSystem
    }
}
