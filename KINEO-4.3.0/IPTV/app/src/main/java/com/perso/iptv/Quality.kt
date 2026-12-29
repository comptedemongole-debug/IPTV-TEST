package com.perso.iptv

/** Pastilles qualité lues UNIQUEMENT dans le titre (rien d'inventé). */
object Quality {
    private val r4k = Regex("(?i)(?<![a-z0-9])(4k|uhd|2160p?)(?![a-z0-9])")
    private val r1080 = Regex("(?i)(?<![a-z0-9])(1080p?|fhd|full\\s?hd)(?![a-z0-9])")
    private val r720 = Regex("(?i)(?<![a-z0-9])(720p?)(?![a-z0-9])")
    private val rDv = Regex("(?i)(?<![a-z0-9])(dolby\\s?vision|dovi|dv)(?![a-z0-9])")
    private val rHdr10p = Regex("(?i)hdr10\\+|hdr10plus")
    private val rHdr = Regex("(?i)(?<![a-z0-9])hdr(10)?(?![a-z0-9+])")

    private val rBracket = Regex("[\\[(][^\\])]*[\\])]")
    private val rNoise = Regex(
        "(?i)(?<![a-z0-9])(4k|uhd|2160p?|1080p?|fhd|full\\s?hd|720p?|480p?|hd|sd|hdr10\\+|hdr10plus|hdr10|hdr|dolby\\s?vision|dovi|dv|" +
            "hevc|x265|h\\.?265|x264|h\\.?264|av1|10\\s?bits?|atmos|remux|blu-?ray|bdrip|brrip|web-?dl|webrip|dvdrip|" +
            "vf|vff|vfq|vfi|vostfr|vost|multi|truefrench|french|vo)(?![a-z0-9])"
    )
    private val rNonAlnum = Regex("[^\\p{L}\\p{N}]+")

    /** Titre sans qualité, langue ni parenthèses : sert à regrouper les différentes versions d'un même film. */
    fun baseTitle(name: String): String =
        name.replace(rBracket, " ").replace(rNoise, " ").replace(rNonAlnum, " ").trim().lowercase()

    fun badges(name: String): List<String> {
        val out = ArrayList<String>(3)
        when {
            r4k.containsMatchIn(name) -> out.add("4K")
            r1080.containsMatchIn(name) -> out.add("1080p")
            r720.containsMatchIn(name) -> out.add("720p")
        }
        when {
            rDv.containsMatchIn(name) -> out.add("Dolby Vision")
            rHdr10p.containsMatchIn(name) -> out.add("HDR10+")
            rHdr.containsMatchIn(name) -> out.add("HDR")
        }
        return out
    }
}
