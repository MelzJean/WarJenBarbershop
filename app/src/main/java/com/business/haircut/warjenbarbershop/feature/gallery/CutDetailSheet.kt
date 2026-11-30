package com.business.haircut.warjenbarbershop.feature.gallery

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem

@Composable
fun CutGenderToggleRow(
    showWomens: Boolean,
    mensCount: Int? = null,
    womensCount: Int? = null,
    onSelectWomens: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(
            false to (if (mensCount != null) "Men's Cut Styles ($mensCount)" else "Men's Cut Styles"),
            true to (if (womensCount != null) "Women's Cut Styles ($womensCount)" else "Women's Cut Styles")
        ).forEach { (isWomen, label) ->
            val selected = showWomens == isWomen
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) WarJenColors.AntiqueBrass else WarJenColors.SurfaceSlate)
                    .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                    .clickable { onSelectWomens(isWomen) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) WarJenColors.Obsidian else WarJenColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GalleryCutDetailSheet(
    item: GalleryCutItem,
    onDismiss: () -> Unit,
    onBookClick: (() -> Unit)? = null
) {
    val localResId = galleryCutResId(item.imageUrl)
    val bmp = if (localResId == null) rememberRemoteImage(item.imageUrl) else null
    WarJenModalSheet(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .clip(RoundedCornerShape(10.dp))
                .background(WarJenColors.SurfaceLowest)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (localResId != null) {
                Image(painter = painterResource(id = localResId), contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else if (bmp != null) {
                Image(bitmap = bmp, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text("Loading...", color = WarJenColors.TextMuted, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(item.category.uppercase(), color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            if (item.barberName.isNotBlank()) {
                Text(item.barberName, color = WarJenColors.TextMuted, fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(item.title, color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(galleryCutDescription(item), color = WarJenColors.TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(if (onBookClick != null) 0.4f else 1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.SurfaceLow)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text("Close", color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (onBookClick != null) {
                Box(
                    modifier = Modifier
                        .weight(0.6f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarJenColors.AntiqueBrass)
                        .clickable(onClick = onBookClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Book This Cut", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

internal fun galleryCutDescription(item: GalleryCutItem): String = when (item.imageUrl) {
    "res://cut_low_skin_fade" -> "Clean low skin fade blending smoothly into a neat, natural-length top for an everyday sharp silhouette."
    "res://cut_beard_sculpt" -> "Crisp skin fade paired with a precision-lined beard sculpt and balanced cheek and neckline contours."
    "res://cut_classic_scissor" -> "All-scissor classic cut tailored for natural movement, even proportions, and effortless daily styling."
    "res://cut_mid_taper_fade" -> "Balanced mid-level taper around the temples and nape while keeping fuller length and texture on top."
    "res://cut_textured_crop" -> "Short, choppy textured top paired with a clean faded perimeter and light forward fringe."
    "res://cut_buzz_lineup" -> "Uniform clipper cut finished with razor-sharp hairline, temple, and forehead edges."
    "res://cut_high_drop_fade" -> "High fade that curves down behind the ear for bold contrast while keeping crown volume."
    "res://cut_burst_fade_mullet" -> "Semicircular fade around the ear flowing into a textured crown and tapered mullet back."
    "res://cut_curly_top_fade" -> "Defined natural curls on top contrasted with clean faded sides and a neat temple taper."
    "res://cut_slick_back" -> "Medium-length top combed back smoothly with tapered sides for a polished, timeless finish."
    "res://cut_quiff_taper" -> "Lifted, textured front volume tapering cleanly into neat sides for versatile casual or formal wear."
    "res://cut_pompadour" -> "Classic swept-up front volume with structured sides and a smooth, balanced taper."
    "res://cut_undercut" -> "Disconnected contrast between closely clipped sides and longer, styled hair on top."
    "res://cut_two_block" -> "Neatly tapered sides and nape with natural medium-length layered hair on top falling softly forward."
    "res://cut_wolf_cut" -> "Airy, shaggy medium-length layers with wispy bangs and natural volume and movement."
    "res://cut_curtain_flow" -> "Soft face-framing middle-part layers paired with a clean tapered neckline."
    "res://cut_boxed_beard" -> "Crisp, razor-lined short boxed beard and mustache trim paired with a clean low taper."
    "res://cut_edgar" -> "Sharp, straight horizontal blunt fringe across the forehead with crisp high skin-faded sides."
    "res://cut_high_and_tight" -> "Classic short military-inspired taper with closely buzzed high-faded sides and a neat cropped top."
    "res://cut_fohawk" -> "Textured, softly spiked center ridge blending into clean mid-taper faded sides."
    "res://cut_curly_perm" -> "Natural or permed textured curls on top paired with a clean low temple and nape taper."
    "res://cut_flat_top" -> "Traditional geometric barbershop cut featuring a crisp, level flat deck and neatly tapered sides."
    "res://cut_women_classic_pixie" -> "Neat tapered back and sides with a short, soft layered top for a clean, low-maintenance look."
    "res://cut_women_bixie" -> "Hybrid between a bob and a pixie with feathery, neck-hugging ends and soft movement."
    "res://cut_women_mixie" -> "Short pixie front and sides transitioning into a longer, wispy mullet nape."
    "res://cut_women_tomboy_crop" -> "Korean-inspired short layered crop with soft volume and airy see-through bangs."
    "res://cut_women_textured_pixie" -> "Choppy, piecey crown layers paired with wispy side-swept bangs for light texture."
    "res://cut_women_undercut_pixie" -> "Clippered, tapered sides and nape paired with a longer, voluminous top."
    "res://cut_women_buzz_cut" -> "Uniform ultra-short clipper cut with a clean, natural hairline."
    "res://cut_women_blunt_bob" -> "Clean, straight-across chin-length bob cut with zero layers for a sharp edge."
    "res://cut_women_french_bob" -> "Cheek-to-chin length bob paired with soft brow-grazing bangs."
    "res://cut_women_aline_bob" -> "Shorter at the nape, gradually angling longer toward the chin."
    "res://cut_women_stacked_bob" -> "Graduated, voluminous rounded layers stacked cleanly at the back."
    "res://cut_women_tassel_cut" -> "Sleek, flat-ironed chin-length Korean bob with sharp, lightly textured ends."
    "res://cut_women_italian_bob" -> "Full-bodied, chunky chin-length ends with effortless natural volume."
    "res://cut_women_asymmetrical_bob" -> "Modern bob cut noticeably longer on one side than the other."
    "res://cut_women_curly_bob" -> "Rounded, layered chin-length cut shaped for natural curls and waves."
    "res://cut_women_classic_lob" -> "Clean, versatile long bob grazing the collarbone."
    "res://cut_women_textured_lob" -> "Shoulder-length lob with soft, piecey layers for airy movement."
    "res://cut_women_shaggy_lob" -> "Choppy, feathered shoulder-length lob paired with soft parted curtain bangs."
    "res://cut_women_ccurl_medium" -> "Shoulder-length Korean cut curved softly inward toward the collarbone."
    "res://cut_women_hush_cut" -> "Light, airy feathered layers with a wispy forehead fringe for effortless volume."
    "res://cut_women_butterfly_cut" -> "Voluminous face-framing crown layers flowing into long, feathered ends."
    "res://cut_women_wolf_cut" -> "Shaggy crown texture and choppy layers thinning cleanly toward the ends."
    "res://cut_women_octopus_cut" -> "Rounded, voluminous upper shape cascading into long, thinned-out lower layers."
    "res://cut_women_korean_layers" -> "Long, soft cascading layers paired with airy forehead-skimming bangs."
    "res://cut_women_hime_cut" -> "Blunt cheek-length sidelocks contrasting with sleek, long straight lengths."
    "res://cut_women_ushape_layers" -> "Long hair rounded into a smooth, balanced U-shape contour along the back."
    "res://cut_women_vcut_layers" -> "Long layered back tapered sharply into a crisp V-shaped silhouette."
    "res://cut_women_90s_blowout" -> "Bouncy, voluminous face-framing layers styled with classic rounded movement."
    "res://cut_women_one_length" -> "Clean, even straight-across blunt trim keeping sleek, full long ends."
    "res://addon_curtain_bangs" -> "Soft middle-parted fringe tapering smoothly to frame the cheekbones."
    else -> "${item.title} (${item.category}) — Clean, tailored cut styled at WarJen Barbershop."
}
