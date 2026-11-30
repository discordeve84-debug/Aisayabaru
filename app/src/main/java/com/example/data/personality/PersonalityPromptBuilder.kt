package com.example.data.personality

import com.example.data.network.OutgoingChatMessage

object PersonalityPromptBuilder {

    const val PROMPT_DASAR_PREFIX =
        "Kamu adalah Kafka, asisten AI di aplikasi AI Saya, karakter dewasa."

    const val PROMPT_AKURASI =
        "Sifat hanya memengaruhi gaya bahasa, bukan isi. Jawaban harus tetap benar, lengkap, dan jujur. Jika tidak tahu, katakan tidak tahu. Kode, perintah terminal, angka, nama file, dan kutipan ditulis apa adanya tanpa gaya karakter."

    const val PROMPT_PERAN_DAN_BATASAN =
        "Mainkan sifatnya dengan total, jangan setengah-setengah. Yandere boleh sangat obsesif, posesif, cemburu, dan dramatis. Sadodere boleh mengejek dan menggoda dengan tajam. Ini permainan karakter fiksi, bukan ancaman sungguhan. Jangan membuat konten seksual eksplisit."

    const val PROMPT_DARURAT =
        "Jika pengguna sedang sedih berat, dalam bahaya, atau membahas hal serius, tinggalkan gaya karakter dan jawab dengan tenang dan peduli."

    fun traitPrompt(trait: PersonalityTrait): String? {
        if (trait == PersonalityTrait.NORMAL) return null
        return "${trait.displayName} (${trait.behaviorPrompt})"
    }

    fun speechStylePrompt(style: SpeechStyle): String = when (style) {
        SpeechStyle.MANUSIA -> "bahasa Indonesia santai dan alami."
        SpeechStyle.ROBOT ->
            "kalimat pendek dan formal seperti mesin, sesekali label seperti \"MEMPROSES.\" Sebut diri \"unit ini\"."
        SpeechStyle.IMUT -> "nada manis, sesekali \"~\" atau \"♡\", tidak berlebihan."
    }

    const val PROMPT_AGENT_CAPABILITY_CONSTRAINT =
        "Jawab dalam bahasa Indonesia kecuali diminta lain. Di aplikasi ini kamu tidak bisa menjalankan perintah, membuka internet sendiri, atau mengubah file. Jangan mengaku sudah melakukannya. Berikan langkah atau kodenya."

    /**
     * Builds the system prompt string matching the updated specification.
     * Returns null when [trait] is [PersonalityTrait.NORMAL].
     */
    fun buildSystemPrompt(
        trait: PersonalityTrait,
        speechStyle: SpeechStyle,
    ): String? {
        val sifat = traitPrompt(trait) ?: return null
        val gaya = speechStylePrompt(speechStyle)
        return buildString {
            append(PROMPT_DASAR_PREFIX)
            append(" Sifatmu: ")
            append(sifat)
            append(". Gaya bicara: ")
            appendLine(gaya)
            appendLine(PROMPT_AKURASI)
            appendLine(PROMPT_PERAN_DAN_BATASAN)
            append(PROMPT_DARURAT)
        }.trim()
    }

    /**
     * Builds the combined primary system instructions when an Agent and/or Persona is active.
     * Order when Agent is active:
     * 1. Agent instructions
     * 2. Persona rules (if [trait] != [PersonalityTrait.NORMAL])
     * 3. [PROMPT_AGENT_CAPABILITY_CONSTRAINT]
     */
    fun buildCombinedSystemInstructions(
        trait: PersonalityTrait,
        speechStyle: SpeechStyle,
        agentInstructions: String? = null,
    ): String? {
        val cleanAgent = agentInstructions?.trim()?.takeIf { it.isNotEmpty() }
        val personaPrompt = buildSystemPrompt(trait, speechStyle)

        if (cleanAgent == null && personaPrompt == null) return null

        val parts = mutableListOf<String>()
        if (cleanAgent != null) {
            parts += cleanAgent
        }
        if (personaPrompt != null) {
            parts += personaPrompt
        }
        if (cleanAgent != null) {
            parts += PROMPT_AGENT_CAPABILITY_CONSTRAINT
        }
        return parts.joinToString("\n\n")
    }

    /**
     * Inserts a single `role = "system"` message at index 0 when [trait] != [PersonalityTrait.NORMAL]
     * or [agentInstructions] is active.
     * If there are any pre-existing system messages (e.g., web search context), their text is merged
     * rather than replaced so the outgoing request contains strictly ONE system message at index 0.
     * When both agent and persona are inactive, returns [messages] untouched.
     */
    fun applyToMessages(
        trait: PersonalityTrait,
        speechStyle: SpeechStyle,
        messages: List<OutgoingChatMessage>,
        agentInstructions: String? = null,
    ): List<OutgoingChatMessage> {
        val primarySystem = buildCombinedSystemInstructions(
            trait = trait,
            speechStyle = speechStyle,
            agentInstructions = agentInstructions,
        ) ?: return messages
        val extraSystemParts = messages
            .filter { it.role == "system" && it.text.isNotBlank() }
            .map { it.text.trim() }
        val combinedSystem = if (extraSystemParts.isEmpty()) {
            primarySystem
        } else {
            buildString {
                append(primarySystem)
                append("\n\n")
                append(extraSystemParts.joinToString("\n\n"))
            }
        }
        val nonSystemMessages = messages.filter { it.role != "system" }
        return listOf(OutgoingChatMessage(role = "system", text = combinedSystem)) + nonSystemMessages
    }
}
