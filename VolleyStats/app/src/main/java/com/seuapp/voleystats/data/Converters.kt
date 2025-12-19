
package com.seuapp.voleystats.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromSkill(skill: Skill): String = skill.name
    @TypeConverter
    fun toSkill(value: String): Skill = Skill.valueOf(value)

    @TypeConverter
    fun fromOutcome(o: Outcome): String = o.name
    @TypeConverter
    fun toOutcome(v: String): Outcome = Outcome.valueOf(v)

    @TypeConverter
    fun fromReceptionGrade(g: ReceptionGrade?): String? = g?.name
    @TypeConverter
    fun toReceptionGrade(v: String?): ReceptionGrade? = v?.let { ReceptionGrade.valueOf(it) }

    @TypeConverter
    fun fromServeType(s: ServeType?): String? = s?.name
    @TypeConverter
    fun toServeType(v: String?): ServeType? = v?.let { ServeType.valueOf(it) }

    @TypeConverter
    fun fromAttackType(a: AttackType?): String? = a?.name
    @TypeConverter
    fun toAttackType(v: String?): AttackType? = v?.let { AttackType.valueOf(it) }
}
