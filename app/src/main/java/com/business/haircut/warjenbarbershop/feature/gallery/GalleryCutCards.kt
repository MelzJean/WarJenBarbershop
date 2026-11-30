package com.business.haircut.warjenbarbershop.feature.gallery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.R
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem

@Composable
internal fun galleryCutResId(imageUrl: String): Int? = when (imageUrl) {
    "res://cut_low_skin_fade" -> R.drawable.cut_low_skin_fade
    "res://cut_mid_taper_fade" -> R.drawable.cut_mid_taper_fade
    "res://cut_classic_scissor" -> R.drawable.cut_classic_scissor
    "res://cut_textured_crop" -> R.drawable.cut_textured_crop
    "res://cut_buzz_lineup" -> R.drawable.cut_buzz_lineup
    "res://cut_beard_sculpt" -> R.drawable.cut_beard_sculpt
    "res://cut_high_drop_fade" -> R.drawable.cut_high_drop_fade
    "res://cut_burst_fade_mullet" -> R.drawable.cut_burst_fade_mullet
    "res://cut_curly_top_fade" -> R.drawable.cut_curly_top_fade
    "res://cut_slick_back" -> R.drawable.cut_slick_back
    "res://cut_quiff_taper" -> R.drawable.cut_quiff_taper
    "res://cut_pompadour" -> R.drawable.cut_pompadour
    "res://cut_undercut" -> R.drawable.cut_undercut
    "res://cut_two_block" -> R.drawable.cut_two_block
    "res://cut_wolf_cut" -> R.drawable.cut_wolf_cut
    "res://cut_curtain_flow" -> R.drawable.cut_curtain_flow
    "res://cut_boxed_beard" -> R.drawable.cut_boxed_beard
    "res://cut_edgar" -> R.drawable.cut_edgar
    "res://cut_high_and_tight" -> R.drawable.cut_high_and_tight
    "res://cut_fohawk" -> R.drawable.cut_fohawk
    "res://cut_curly_perm" -> R.drawable.cut_curly_perm
    "res://cut_flat_top" -> R.drawable.cut_flat_top
    "res://cut_women_classic_pixie" -> R.drawable.cut_women_classic_pixie
    "res://cut_women_bixie" -> R.drawable.cut_women_bixie
    "res://cut_women_mixie" -> R.drawable.cut_women_mixie
    "res://cut_women_tomboy_crop" -> R.drawable.cut_women_tomboy_crop
    "res://cut_women_textured_pixie" -> R.drawable.cut_women_textured_pixie
    "res://cut_women_undercut_pixie" -> R.drawable.cut_women_undercut_pixie
    "res://cut_women_buzz_cut" -> R.drawable.cut_women_buzz_cut
    "res://cut_women_blunt_bob" -> R.drawable.cut_women_blunt_bob
    "res://cut_women_french_bob" -> R.drawable.cut_women_french_bob
    "res://cut_women_aline_bob" -> R.drawable.cut_women_aline_bob
    "res://cut_women_stacked_bob" -> R.drawable.cut_women_stacked_bob
    "res://cut_women_tassel_cut" -> R.drawable.cut_women_tassel_cut
    "res://cut_women_italian_bob" -> R.drawable.cut_women_italian_bob
    "res://cut_women_asymmetrical_bob" -> R.drawable.cut_women_asymmetrical_bob
    "res://cut_women_curly_bob" -> R.drawable.cut_women_curly_bob
    "res://cut_women_classic_lob" -> R.drawable.cut_women_classic_lob
    "res://cut_women_textured_lob" -> R.drawable.cut_women_textured_lob
    "res://cut_women_shaggy_lob" -> R.drawable.cut_women_shaggy_lob
    "res://cut_women_ccurl_medium" -> R.drawable.cut_women_ccurl_medium
    "res://cut_women_hush_cut" -> R.drawable.cut_women_hush_cut
    "res://cut_women_butterfly_cut" -> R.drawable.cut_women_butterfly_cut
    "res://cut_women_wolf_cut" -> R.drawable.cut_women_wolf_cut
    "res://cut_women_octopus_cut" -> R.drawable.cut_women_octopus_cut
    "res://cut_women_korean_layers" -> R.drawable.cut_women_korean_layers
    "res://cut_women_hime_cut" -> R.drawable.cut_women_hime_cut
    "res://cut_women_ushape_layers" -> R.drawable.cut_women_ushape_layers
    "res://cut_women_vcut_layers" -> R.drawable.cut_women_vcut_layers
    "res://cut_women_90s_blowout" -> R.drawable.cut_women_90s_blowout
    "res://cut_women_one_length" -> R.drawable.cut_women_one_length
    "res://addon_curtain_bangs" -> R.drawable.addon_curtain_bangs
    else -> null
}

@Composable
internal fun GalleryCutCard(
    item: GalleryCutItem,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val localResId = galleryCutResId(item.imageUrl)
    val bmp = if (localResId == null) rememberRemoteImage(item.imageUrl) else null
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(WarJenColors.SurfaceLowest), contentAlignment = Alignment.Center) {
            if (localResId != null) {
                Image(painter = painterResource(id = localResId), contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else if (bmp != null) {
                Image(bitmap = bmp, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text("Loading...", color = WarJenColors.TextMuted, fontSize = 11.sp)
            }
        }
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.title, color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.category, color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Remove", color = WarJenColors.ErrorBorder, fontSize = 11.sp, modifier = Modifier.clickable(onClick = onDeleteClick))
            }
        }
    }
}
