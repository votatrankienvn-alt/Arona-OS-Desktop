package com.kienpapai.aronaos.launcher.data.catalog

import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AttackType
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.model.TacticalClass

internal fun baStudent(
    id: String,
    name: String,
    fullName: String,
    academy: Academy,
    stars: Int,
    role: StudentRole,
    tacticalClass: TacticalClass,
    attackType: AttackType,
    exSkill: String,
    cost: Int,
    accent: Long,
    club: String,
    trait: String,
    availability: AvailabilityType = AvailabilityType.STANDARD,
    variant: String? = null,
    openingLine: String? = null,
    quickPrompts: List<String>? = null,
    aiPersonaPrompt: String? = null,
    isAlwaysUnlocked: Boolean = false
): StudentProfile {
    val displayTitle = if (variant != null) "$name ($variant)" else name
    val displayFull = if (variant != null) "$fullName ($variant)" else fullName
    val resolvedOpening = openingLine ?: when (availability) {
        AvailabilityType.WELFARE -> "Sensei! Event check-in from $displayTitle—ready to work together during the special operation!"
        AvailabilityType.COLLAB -> "Hello, Sensei! $displayTitle reporting in from the crossover event at SCHALE."
        AvailabilityType.FEST -> "Sensei... $displayTitle is here on a special Archive signal. Let's make today unforgettable."
        AvailabilityType.LIMITED -> "Surprise, Sensei! $displayTitle is visiting SCHALE for this special event."
        else -> "Sensei! $displayTitle from ${academy.shortLabel}'s $club checking in on MomoTalk."
    }
    val resolvedPrompts = quickPrompts ?: listOf(
        if (variant != null) "Love the $variant outfit!" else "How's $club today?",
        "Ready for squad deployment?",
        "Take a break at SCHALE!"
    )
    val resolvedPersona = aiPersonaPrompt ?: buildString {
        append("You are $displayFull from ${academy.label}'s $club in Blue Archive (Kivotos). ")
        append("Personality & flavor: $trait ")
        if (variant != null) append("You are currently in your $variant event/alt variant. ")
        append("Address the user as 'Sensei' naturally and keep replies in authentic MomoTalk instant-messenger style (1-3 short, expressive sentences).")
    }
    val exDesc = when (tacticalClass) {
        TacticalClass.TANK -> "$displayTitle holds the line with defensive cover and tactical durability."
        TacticalClass.HEALER -> "$displayTitle restores squad HP and stabilizes allies on the field."
        TacticalClass.SUPPORT -> "$displayTitle boosts team combat efficiency and tactical positioning."
        TacticalClass.ATTACKER -> "$displayTitle unleashes high-impact ${attackType.label.lowercase()} firepower."
    }
    return StudentProfile(
        id = id,
        name = displayTitle,
        fullName = displayFull,
        academy = academy,
        baseStars = stars,
        role = role,
        tacticalClass = tacticalClass,
        attackType = attackType,
        exSkillName = exSkill,
        exSkillCost = cost,
        exSkillDesc = exDesc,
        accentHex = accent,
        openingLine = resolvedOpening,
        quickPrompts = resolvedPrompts,
        aiPersonaPrompt = resolvedPersona,
        isAlwaysUnlocked = isAlwaysUnlocked,
        availability = availability,
        variantLabel = variant
    )
}
