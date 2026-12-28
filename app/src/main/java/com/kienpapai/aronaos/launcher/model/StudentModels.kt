package com.kienpapai.aronaos.launcher.model

enum class StudentRole(val label: String) {
    STRIKER("STRIKER"),
    SPECIAL("SPECIAL")
}

enum class TacticalClass(val label: String) {
    TANK("TANK"),
    ATTACKER("ATTACKER"),
    HEALER("HEALER"),
    SUPPORT("SUPPORT")
}

enum class AttackType(val label: String) {
    EXPLOSIVE("EXPLOSIVE"),
    PIERCING("PIERCING"),
    MYSTIC("MYSTIC"),
    SONIC("SONIC")
}

enum class Academy(val label: String, val shortLabel: String) {
    ABYDOS("Abydos High", "Abydos"),
    GEHENNA("Gehenna Academy", "Gehenna"),
    TRINITY("Trinity General", "Trinity"),
    MILLENNIUM("Millennium Science", "Millennium"),
    HYAKKIYAKO("Hyakkiyako Allied", "Hyakkiyako"),
    SHANHAIJING("Shanhaijing Senior", "Shanhaijing"),
    RED_WINTER("Red Winter Federal", "Red Winter"),
    VALKYRIE("Valkyrie Police", "Valkyrie"),
    ARIUS("Arius Branch", "Arius"),
    SRT("SRT Special", "SRT"),
    HIGHLANDER("Highlander Railway", "Highlander"),
    COLLAB("Collaboration", "Collab"),
    SCHALE("SCHALE", "SCHALE")
}

enum class AvailabilityType(val label: String) {
    STANDARD("STANDARD"),
    LIMITED("LIMITED"),
    FEST("FEST"),
    WELFARE("EVENT"),
    COLLAB("COLLAB"),
    SYSTEM("SCHALE");

    val isEventOnly: Boolean
        get() = this == LIMITED || this == FEST || this == WELFARE || this == COLLAB
}

enum class RecruitBanner(val label: String, val subtitle: String) {
    ALL_ARCHIVE("ALL ARCHIVE", "Standard + Event & Collab"),
    STANDARD("STANDARD", "Permanent Pool"),
    EVENT_LIMITED("EVENT & LIMITED", "Limited / Fest / Welfare / Collab")
}

enum class StudentFilterMode {
    ALL,
    LOCKED,
    OWNED
}

enum class StudentTypeFilter {
    ALL,
    STANDARD,
    EVENT_LIMITED,
    WELFARE,
    COLLAB
}

data class StudentProfile(
    val id: String,
    val name: String,
    val fullName: String,
    val academy: Academy,
    val baseStars: Int,
    val role: StudentRole,
    val tacticalClass: TacticalClass,
    val attackType: AttackType,
    val exSkillName: String,
    val exSkillCost: Int,
    val exSkillDesc: String,
    val accentHex: Long,
    val openingLine: String,
    val quickPrompts: List<String>,
    val aiPersonaPrompt: String,
    val isAlwaysUnlocked: Boolean = false,
    val availability: AvailabilityType = AvailabilityType.STANDARD,
    val variantLabel: String? = null
) {
    val isEventOnly: Boolean
        get() = availability.isEventOnly

    /** Eleph shards required to unlock this student without pulling them directly in Gacha. */
    val elephUnlockCost: Int
        get() = when {
            isAlwaysUnlocked -> 0
            baseStars >= 3 -> 120
            baseStars == 2 -> 40
            else -> 10
        }

    /** Eleph shards awarded when pulling a duplicate copy in Gacha. */
    val duplicateElephGain: Int
        get() = when {
            baseStars >= 3 -> 30
            baseStars == 2 -> 10
            else -> 5
        }

    /** Eligma awarded when pulling a duplicate copy in Gacha. */
    val duplicateEligmaGain: Int
        get() = when {
            baseStars >= 3 -> 50
            baseStars == 2 -> 10
            else -> 1
        }
}

data class RecruitPullResult(
    val student: StudentProfile,
    val isNew: Boolean,
    val eligmaEarned: Int,
    val elephEarned: Int = 0
)

enum class GachaPhase {
    BANNER,
    ENVELOPE_SEALED,
    RESULTS
}

data class MomoChatMessage(
    val id: String,
    val studentId: String,
    val isFromSensei: Boolean,
    val text: String,
    val timestamp: String,
    val isStreaming: Boolean = false
)
