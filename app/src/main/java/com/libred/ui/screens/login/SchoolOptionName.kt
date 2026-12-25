package com.libred.ui.screens.login

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.libred.R
import com.libred.data.model.school.SchoolOption

@Composable
fun SchoolOption.localizedName(): String =
    schoolOptionNameRes(name)?.let { stringResource(it) } ?: name

@StringRes
private fun schoolOptionNameRes(name: String): Int? =
    when (name.trim()) {
        "Россия" -> R.string.russia
        "Иркутская обл" -> R.string.irkutsk_oblast
        "Респ. Бурятия" -> R.string.republic_of_buryatia
        "Братский район" -> R.string.bratsk_district
        "Городской округ Иркутск" -> R.string.irkutsk_urban_okrug
        "Городской округ Нижнеудинск" -> R.string.nizhneudinsk_urban_okrug
        "Городской округ Тайшет" -> R.string.tayshet_urban_okrug
        "Городской округ Улан-Удэ" -> R.string.ulan_ude_urban_okrug
        "Кабанский район" -> R.string.kabansky_district
        "Слюдянский район" -> R.string.slyudyansky_district
        "Вихоревка, г." -> R.string.vikhorevka_city
        "Иркутск, г." -> R.string.irkutsk_city
        "Нижнеудинск, г." -> R.string.nizhneudinsk_city
        "Слюдянка, г." -> R.string.slyudyanka_city
        "Тайшет, г." -> R.string.tayshet_city
        "Танхой, рп." -> R.string.tankhoy_city
        "Улан-Удэ, г." -> R.string.ulan_ude_city
        "Общеобразовательная" -> R.string.general_education_institution
        "«РЖД лицей № 9»", "РЖД лицей № 9" -> R.string.rzd_lyceum_9
        "«РЖД лицей № 10»", "РЖД лицей № 10" -> R.string.rzd_lyceum_10
        "«РЖД лицей № 11»", "РЖД лицей № 11" -> R.string.rzd_lyceum_11
        "«РЖД лицей № 12»", "РЖД лицей № 12" -> R.string.rzd_lyceum_12
        "«РЖД лицей № 13»", "РЖД лицей № 13" -> R.string.rzd_lyceum_13
        "«РЖД лицей № 14»", "РЖД лицей №14", "РЖД лицей № 14" -> R.string.rzd_lyceum_14
        "МКОУ \"Школа-интернат№26 г. Нижнеудинск\"" -> R.string.boarding_school_26_nizhneudinsk
        else -> null
    }
