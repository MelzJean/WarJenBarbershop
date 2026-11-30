package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.data.remote.RemoteGalleryClient
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.domain.repository.GalleryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray

class AppGalleryRepository(
    private val remoteGalleryClient: RemoteGalleryClient
) : GalleryRepository {

    private val starterCuts = listOf(
        GalleryCutItem("starter-1", "Barber Cut", "Fade", "res://cut_low_skin_fade", "WarJen Barbershop"),
        GalleryCutItem("starter-2", "Skin Fade & Beard Sculpt", "Beard", "res://cut_beard_sculpt", "WarJen Barbershop"),
        GalleryCutItem("starter-3", "Classic Scissor Haircut", "Scissor", "res://cut_classic_scissor", "WarJen Barbershop"),
        GalleryCutItem("starter-4", "Mid Taper Fade", "Fade", "res://cut_mid_taper_fade", "WarJen Barbershop"),
        GalleryCutItem("starter-5", "Textured French Crop", "Fade", "res://cut_textured_crop", "WarJen Barbershop"),
        GalleryCutItem("starter-6", "Buzz Cut & Lineup", "Fade", "res://cut_buzz_lineup", "WarJen Barbershop"),
        GalleryCutItem("starter-7", "High Drop Fade", "Fade", "res://cut_high_drop_fade", "WarJen Barbershop"),
        GalleryCutItem("starter-8", "Burst Fade Mullet", "Fade", "res://cut_burst_fade_mullet", "WarJen Barbershop"),
        GalleryCutItem("starter-9", "Curly Top Taper", "Fade", "res://cut_curly_top_fade", "WarJen Barbershop"),
        GalleryCutItem("starter-10", "Tapered Slick Back", "Scissor", "res://cut_slick_back", "WarJen Barbershop"),
        GalleryCutItem("starter-11", "Textured Quiff", "Scissor", "res://cut_quiff_taper", "WarJen Barbershop"),
        GalleryCutItem("starter-12", "Classic Pompadour", "Scissor", "res://cut_pompadour", "WarJen Barbershop"),
        GalleryCutItem("starter-13", "Disconnected Undercut", "Fade", "res://cut_undercut", "WarJen Barbershop"),
        GalleryCutItem("starter-14", "Two-Block Haircut", "Fade", "res://cut_two_block", "WarJen Barbershop"),
        GalleryCutItem("starter-15", "Wolf Cut Layers", "Scissor", "res://cut_wolf_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-16", "Curtain Middle Part", "Scissor", "res://cut_curtain_flow", "WarJen Barbershop"),
        GalleryCutItem("starter-17", "Boxed Beard & Shave", "Beard", "res://cut_boxed_beard", "WarJen Barbershop"),
        GalleryCutItem("starter-18", "The Edgar Cut", "Fade", "res://cut_edgar", "WarJen Barbershop"),
        GalleryCutItem("starter-19", "High & Tight", "Fade", "res://cut_high_and_tight", "WarJen Barbershop"),
        GalleryCutItem("starter-20", "Faux Hawk (Fohawk)", "Fade", "res://cut_fohawk", "WarJen Barbershop"),
        GalleryCutItem("starter-21", "Curly Hair Taper / Perm", "Fade", "res://cut_curly_perm", "WarJen Barbershop"),
        GalleryCutItem("starter-22", "Flat Top", "Fade", "res://cut_flat_top", "WarJen Barbershop"),
        GalleryCutItem("starter-23", "Classic Cropped Pixie", "Short", "res://cut_women_classic_pixie", "WarJen Barbershop"),
        GalleryCutItem("starter-24", "Bixie Cut", "Short", "res://cut_women_bixie", "WarJen Barbershop"),
        GalleryCutItem("starter-25", "Mixie Cut", "Short", "res://cut_women_mixie", "WarJen Barbershop"),
        GalleryCutItem("starter-26", "Boyish Tomboy Crop", "Short", "res://cut_women_tomboy_crop", "WarJen Barbershop"),
        GalleryCutItem("starter-27", "Textured Layered Pixie", "Short", "res://cut_women_textured_pixie", "WarJen Barbershop"),
        GalleryCutItem("starter-28", "Undercut Pixie", "Women • Fade", "res://cut_women_undercut_pixie", "WarJen Barbershop"),
        GalleryCutItem("starter-29", "Women's Buzz Cut", "Women • Fade", "res://cut_women_buzz_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-30", "Classic Blunt Bob", "Women • Scissor", "res://cut_women_blunt_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-31", "French Bob with Bangs", "Women • Scissor", "res://cut_women_french_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-32", "A-Line Angled Bob", "Women • Scissor", "res://cut_women_aline_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-33", "Inverted Stacked Bob", "Women • Scissor", "res://cut_women_stacked_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-34", "Korean Tassel Cut", "Women • Scissor", "res://cut_women_tassel_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-35", "Italian Bob", "Women • Scissor", "res://cut_women_italian_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-36", "Asymmetrical Bob", "Women • Scissor", "res://cut_women_asymmetrical_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-37", "Curly Bob", "Women • Scissor", "res://cut_women_curly_bob", "WarJen Barbershop"),
        GalleryCutItem("starter-38", "Classic Long Bob / Lob", "Women • Scissor", "res://cut_women_classic_lob", "WarJen Barbershop"),
        GalleryCutItem("starter-39", "Textured Wavy Lob", "Women • Scissor", "res://cut_women_textured_lob", "WarJen Barbershop"),
        GalleryCutItem("starter-40", "Shaggy Lob with Curtain Bangs", "Women • Scissor", "res://cut_women_shaggy_lob", "WarJen Barbershop"),
        GalleryCutItem("starter-41", "C-Curl Korean Medium Cut", "Women • Scissor", "res://cut_women_ccurl_medium", "WarJen Barbershop"),
        GalleryCutItem("starter-42", "Korean Hush Cut", "Women • Scissor", "res://cut_women_hush_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-43", "Butterfly Cut", "Women • Scissor", "res://cut_women_butterfly_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-44", "Female Wolf Cut", "Women • Scissor", "res://cut_women_wolf_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-45", "Octopus Cut", "Women • Scissor", "res://cut_women_octopus_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-46", "Korean Layer Cut", "Women • Scissor", "res://cut_women_korean_layers", "WarJen Barbershop"),
        GalleryCutItem("starter-47", "Japanese Hime Cut", "Women • Scissor", "res://cut_women_hime_cut", "WarJen Barbershop"),
        GalleryCutItem("starter-48", "Classic U-Shape Long Layers", "Women • Scissor", "res://cut_women_ushape_layers", "WarJen Barbershop"),
        GalleryCutItem("starter-49", "Sharp V-Cut Long Layers", "Women • Scissor", "res://cut_women_vcut_layers", "WarJen Barbershop"),
        GalleryCutItem("starter-50", "90s Blowout Layers", "Women • Scissor", "res://cut_women_90s_blowout", "WarJen Barbershop"),
        GalleryCutItem("starter-51", "One-Length Straight Trim", "Women • Scissor", "res://cut_women_one_length", "WarJen Barbershop"),
        GalleryCutItem("starter-52", "Curtain Bangs", "Fringe", "res://addon_curtain_bangs", "WarJen Barbershop")
    )

    private val _cuts = MutableStateFlow<List<GalleryCutItem>>(emptyList())
    override val cuts: StateFlow<List<GalleryCutItem>> = _cuts.asStateFlow()
    private val dismissedStarterIds = mutableSetOf<String>()

    override suspend fun refreshGallery() {
        val raw = remoteGalleryClient.fetchGallery()
        if (raw == null) {
            if (_cuts.value.isEmpty()) _cuts.value = starterCuts.filterNot { it.id in dismissedStarterIds }.sortedAlphabetically()
            return
        }
        val remote = parseCuts(raw)
        val existingUrls = remote.map { it.imageUrl }.toSet()
        val localStarters = starterCuts.filter { it.imageUrl !in existingUrls && it.id !in dismissedStarterIds }
        _cuts.value = (remote + localStarters).sortedAlphabetically()
    }

    override suspend fun addCutWithBytes(
        title: String,
        category: String,
        imageBytes: ByteArray,
        barberName: String
    ): Result<Unit> {
        val fileName = "cut_${System.currentTimeMillis()}.jpg"
        val urlResult = remoteGalleryClient.uploadImage(fileName, imageBytes)
        val url = urlResult.getOrElse { return Result.failure(it) }
        return addCutWithUrl(title, category, url, barberName)
    }

    override suspend fun addCutWithUrl(
        title: String,
        category: String,
        imageUrl: String,
        barberName: String
    ): Result<Unit> {
        val res = remoteGalleryClient.insertCut(title.trim(), category.trim(), imageUrl.trim(), barberName.trim())
        if (res.isFailure) return Result.failure(res.exceptionOrNull() ?: IllegalStateException("Save failed."))
        val inserted = res.getOrNull()?.let(::parseCuts)?.firstOrNull()
        if (inserted != null) {
            _cuts.update { (listOf(inserted) + it).sortedAlphabetically() }
        } else {
            refreshGallery()
        }
        return Result.success(Unit)
    }

    override suspend fun deleteCut(id: String): Result<Unit> {
        if (id.startsWith("starter-")) {
            dismissedStarterIds.add(id)
            _cuts.update { list -> list.filterNot { it.id == id } }
            return Result.success(Unit)
        }
        val res = remoteGalleryClient.deleteCut(id)
        if (res.isFailure) return Result.failure(res.exceptionOrNull() ?: IllegalStateException("Delete failed."))
        _cuts.update { list -> list.filterNot { it.id == id } }
        return Result.success(Unit)
    }

    override fun clearCache() {
        _cuts.value = emptyList()
        dismissedStarterIds.clear()
    }

    private fun List<GalleryCutItem>.sortedAlphabetically(): List<GalleryCutItem> =
        sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title.trim() })

    private fun parseCuts(json: String): List<GalleryCutItem> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { idx ->
            val obj = arr.getJSONObject(idx)
            GalleryCutItem(
                id = obj.optString("id"),
                title = obj.optString("title", "Haircut"),
                category = obj.optString("category", "Fade"),
                imageUrl = obj.optString("image_url", ""),
                barberName = obj.optString("barber_name", "")
            )
        }
    }.getOrDefault(emptyList())
}
