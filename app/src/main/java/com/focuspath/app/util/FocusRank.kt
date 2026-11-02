package com.focuspath.app.util

import androidx.compose.ui.graphics.Color

object FocusRank {
    fun getTitle(score: Long, langCode: String): String {
        return when (langCode) {
            "en" -> when {
                score <= 500 -> "Intern (Garage Startup)"
                score <= 2000 -> "Entrepreneur (Freelancer)"
                score <= 7500 -> "Co-Founder (Startup)"
                score <= 20000 -> "Manager (Small Business)"
                score <= 50000 -> "CEO (HQ)"
                score <= 150000 -> "President (Skyscraper CEO)"
                else -> "Industry Giant (Global Empire)"
            }
            "es" -> when {
                score <= 500 -> "Pasante (Garaje Startup)"
                score <= 2000 -> "Emprendedor (Freelancer)"
                score <= 7500 -> "Cofundador (Startup)"
                score <= 20000 -> "Gerente (Pequeña Empresa)"
                score <= 50000 -> "CEO (Sede Central)"
                score <= 150000 -> "Presidente (CEO Rascacielos)"
                else -> "Gigante de la Industria (Imperio Global)"
            }
            else -> when {
                score <= 500 -> "Stajyer (Garaj Girişimi)"
                score <= 2000 -> "Girişimci (Serbest Çalışan)"
                score <= 7500 -> "Kurucu Ortak (Startup)"
                score <= 20000 -> "Müdür (Küçük İşletme)"
                score <= 50000 -> "CEO (Şirket Merkezi)"
                score <= 150000 -> "Başkan (Gökdelen CEO'su)"
                else -> "Sektör Devi (Global İmparatorluk)"
            }
        }
    }

    fun getTitle(score: Long, isEnglish: Boolean): String {
        return getTitle(score, if (isEnglish) "en" else "tr")
    }

    fun getColor(score: Long): Color {
        return when {
            score <= 500 -> Color.Gray
            score <= 2000 -> Color(0xFF81C784) 
            score <= 7500 -> Color(0xFF64B5F6) 
            score <= 20000 -> Color(0xFFBA68C8) 
            score <= 50000 -> Color(0xFFFFB74D) 
            score <= 150000 -> Color(0xFFE57373) 
            else -> Color(0xFFFFD700) 
        }
    }
}
