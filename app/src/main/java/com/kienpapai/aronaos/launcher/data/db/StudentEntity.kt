package com.kienpapai.aronaos.launcher.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AttackType
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.model.TacticalClass

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val fullName: String,
    val academy: String,
    val baseStars: Int,
    val role: String,
    val tacticalClass: String,
    val attackType: String,
    val exSkillName: String,
    val exSkillCost: Int,
    val exSkillDesc: String,
    val accentHex: Long,
    val openingLine: String,
    val quickPromptsRaw: String,
    val aiPersonaPrompt: String,
    val isAlwaysUnlocked: Boolean,
    val availability: String,
    val variantLabel: String?
) {
    fun toProfile(): StudentProfile = StudentProfile(
        id = id,
        name = name,
        fullName = fullName,
        academy = Academy.entries.firstOrNull { it.name == academy } ?: Academy.SCHALE,
        baseStars = baseStars,
        role = StudentRole.entries.firstOrNull { it.name == role } ?: StudentRole.STRIKER,
        tacticalClass = TacticalClass.entries.firstOrNull { it.name == tacticalClass } ?: TacticalClass.ATTACKER,
        attackType = AttackType.entries.firstOrNull { it.name == attackType } ?: AttackType.EXPLOSIVE,
        exSkillName = exSkillName,
        exSkillCost = exSkillCost,
        exSkillDesc = exSkillDesc,
        accentHex = accentHex,
        openingLine = openingLine,
        quickPrompts = if (quickPromptsRaw.isBlank()) emptyList() else quickPromptsRaw.split(PROMPT_DELIMITER),
        aiPersonaPrompt = aiPersonaPrompt,
        isAlwaysUnlocked = isAlwaysUnlocked,
        availability = AvailabilityType.entries.firstOrNull { it.name == availability } ?: AvailabilityType.STANDARD,
        variantLabel = variantLabel
    )

    companion object {
        private const val PROMPT_DELIMITER = "|||"

        fun fromProfile(profile: StudentProfile): StudentEntity = StudentEntity(
            id = profile.id,
            name = profile.name,
            fullName = profile.fullName,
            academy = profile.academy.name,
            baseStars = profile.baseStars,
            role = profile.role.name,
            tacticalClass = profile.tacticalClass.name,
            attackType = profile.attackType.name,
            exSkillName = profile.exSkillName,
            exSkillCost = profile.exSkillCost,
            exSkillDesc = profile.exSkillDesc,
            accentHex = profile.accentHex,
            openingLine = profile.openingLine,
            quickPromptsRaw = profile.quickPrompts.joinToString(PROMPT_DELIMITER),
            aiPersonaPrompt = profile.aiPersonaPrompt,
            isAlwaysUnlocked = profile.isAlwaysUnlocked,
            availability = profile.availability.name,
            variantLabel = profile.variantLabel
        )
    }
}
