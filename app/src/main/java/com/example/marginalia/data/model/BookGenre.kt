package com.example.marginalia.data.model

enum class BookGenre(val label: String) {
    FICTION("Fiksi"),
    FANTASY("Fantasi"),
    SCI_FI("Fiksi Ilmiah"),
    MYSTERY("Misteri"),
    THRILLER("Thriller"),
    HORROR("Horor"),
    ROMANCE("Romansa"),
    HISTORY("Sejarah"),
    BIOGRAPHY("Biografi"),
    SELF_HELP("Pengembangan Diri"),
    PHILOSOPHY("Filsafat"),
    BUSINESS("Bisnis & Ekonomi"),
    TECHNOLOGY("Teknologi"),
    COMICS_MANGA("Komik & Manga"),
    POETRY_ESSAYS("Puisi & Esai");

    companion object {
        fun fromDatabase(value: String): BookGenre? {
            val normalized = value.trim()
            entries.firstOrNull {
                it.name.equals(normalized, ignoreCase = true) ||
                    it.label.equals(normalized, ignoreCase = true)
            }?.let { return it }

            return when (normalized.lowercase().replace("-", " ").replace("_", " ").trim()) {
                "esai", "puisi", "poetry", "poetry essays", "puisi esai" -> POETRY_ESSAYS
                "fiksi", "fiction" -> FICTION
                "fantasi", "fantasy" -> FANTASY
                "fiksi ilmiah", "science fiction", "sci fi", "scifi" -> SCI_FI
                "misteri", "mystery" -> MYSTERY
                "thriller" -> THRILLER
                "horor", "horror" -> HORROR
                "romansa", "romance" -> ROMANCE
                "sejarah", "history" -> HISTORY
                "biografi", "biography" -> BIOGRAPHY
                "pengembangan diri", "self help" -> SELF_HELP
                "filsafat", "philosophy" -> PHILOSOPHY
                "bisnis ekonomi", "bisnis & ekonomi", "business", "economics" -> BUSINESS
                "teknologi", "technology" -> TECHNOLOGY
                "komik manga", "komik & manga", "comics manga", "comics", "manga" -> COMICS_MANGA
                else -> null
            }
        }
    }
}
