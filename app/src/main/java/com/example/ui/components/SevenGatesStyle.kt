package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppLanguage
import com.example.data.model.Place
import com.example.ui.theme.HeritageBrass
import com.example.ui.theme.ZelligeCobalt
import com.example.ui.theme.ZelligeEmerald
import com.example.ui.theme.ZelligeOchre
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Architectural pointed horseshoe arch shape echoing the Seven Historic Gates of Tetouan.
 */
class MoorishArchShape(
    private val archHeightFraction: Float = 0.42f,
    private val bottomCornerRadius: Dp = 14.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val r = with(density) { bottomCornerRadius.toPx() }.coerceAtMost(minOf(w, h) * 0.35f)
        val springY = (h * archHeightFraction).coerceIn(w * 0.25f, h * 0.65f)

        val path = Path().apply {
            moveTo(0f, h - r)
            quadraticTo(0f, h, r, h)
            lineTo(w - r, h)
            quadraticTo(w, h, w, h - r)
            lineTo(w, springY)
            // Pointed Moroccan horseshoe curve curving slightly inward before meeting at the apex
            cubicTo(
                w * 1.03f, springY * 0.38f,
                w * 0.76f, h * 0.05f,
                w * 0.5f, 0f
            )
            cubicTo(
                w * 0.24f, h * 0.05f,
                -w * 0.03f, springY * 0.38f,
                0f, springY
            )
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Subtle geometric Andalusian zellige band inspired by the tiled frames around Tetouan's gates.
 */
@Composable
fun ZelligeDivider(
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val tileW = size.height * 1.6f
        val count = (size.width / tileW).toInt() + 1
        val midY = size.height / 2f
        val diamondH = size.height * 0.42f
        val colors = listOf(ZelligeCobalt, ZelligeEmerald, ZelligeOchre)

        drawLine(
            color = ZelligeOchre.copy(alpha = 0.45f),
            start = Offset(0f, 1f),
            end = Offset(size.width, 1f),
            strokeWidth = 1.5f
        )
        drawLine(
            color = ZelligeOchre.copy(alpha = 0.45f),
            start = Offset(0f, size.height - 1f),
            end = Offset(size.width, size.height - 1f),
            strokeWidth = 1.5f
        )

        for (i in 0..count) {
            val cx = i * tileW + tileW / 2f
            val path = Path().apply {
                moveTo(cx, midY - diamondH)
                lineTo(cx + tileW * 0.34f, midY)
                lineTo(cx, midY + diamondH)
                lineTo(cx - tileW * 0.34f, midY)
                close()
            }
            drawPath(path = path, color = colors[i % colors.size].copy(alpha = 0.85f))
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = size.height * 0.12f,
                center = Offset(cx, midY)
            )
            // Connecting hairline star tick
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.55f),
                style = Stroke(width = 0.8f)
            )
        }
    }
}

/**
 * Small octagonal/8-point Moroccan star ornament for headers.
 */
@Composable
fun ZelligeStarMark(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = HeritageBrass
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = minOf(cx, cy)
        val innerR = outerR * 0.52f
        val points = 8
        val path = Path()
        for (i in 0 until points * 2) {
            val angle = (i * PI / points) - PI / 2.0
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = tint)
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = innerR * 0.36f, center = Offset(cx, cy))
    }
}

fun sevenGatesTitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.AR -> "أبواب تطوان السبعة"
    AppLanguage.FR -> "Les 7 Portes de Tétouan"
    AppLanguage.ES -> "Las 7 Puertas de Tetuán"
    AppLanguage.DE -> "Die 7 Tore von Tétouan"
    AppLanguage.IT -> "Le 7 Porte di Tétouan"
    AppLanguage.EN -> "The Seven Gates of Tetouan"
}

fun sevenGatesSubtitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.AR -> "ادخل إلى المدينة القديمة عبر بواباتها التاريخية"
    AppLanguage.FR -> "Traversez les portes historiques de la médina"
    AppLanguage.ES -> "Explora la medina por sus puertas históricas"
    AppLanguage.DE -> "Entdecke die Medina durch ihre historischen Tore"
    AppLanguage.IT -> "Entra nella medina attraverso le porte storiche"
    AppLanguage.EN -> "Step inside the Old Medina through its historic gates"
}

private data class GateDescriptor(
    val id: String,
    val number: Int,
    val topColor: Color,
    val bottomColor: Color,
    val names: Map<AppLanguage, String>
)

private val orderedSevenGates = listOf(
    GateDescriptor(
        id = "bab_el_oqla", number = 1,
        topColor = Color(0xFF1F639B), bottomColor = Color(0xFF0A3256),
        names = mapOf(
            AppLanguage.AR to "باب العقلة", AppLanguage.FR to "Bab El Oqla",
            AppLanguage.EN to "Bab El Oqla", AppLanguage.ES to "Bab El Oqla",
            AppLanguage.DE to "Bab El Oqla", AppLanguage.IT to "Bab El Oqla"
        )
    ),
    GateDescriptor(
        id = "bab_saida", number = 2,
        topColor = Color(0xFF2B8A72), bottomColor = Color(0xFF124E41),
        names = mapOf(
            AppLanguage.AR to "باب السعيدة", AppLanguage.FR to "Bab Saïda",
            AppLanguage.EN to "Bab Saida", AppLanguage.ES to "Bab Saida",
            AppLanguage.DE to "Bab Saida", AppLanguage.IT to "Bab Saida"
        )
    ),
    GateDescriptor(
        id = "bab_tout", number = 3,
        topColor = Color(0xFF3E63A6), bottomColor = Color(0xFF1E325D),
        names = mapOf(
            AppLanguage.AR to "باب التوت", AppLanguage.FR to "Bab Tout",
            AppLanguage.EN to "Bab Tout", AppLanguage.ES to "Bab Tout",
            AppLanguage.DE to "Bab Tout", AppLanguage.IT to "Bab Tout"
        )
    ),
    GateDescriptor(
        id = "bab_remouz", number = 4,
        topColor = Color(0xFFC48A2D), bottomColor = Color(0xFF7A4D0D),
        names = mapOf(
            AppLanguage.AR to "باب الرموز", AppLanguage.FR to "Bab Remouz",
            AppLanguage.EN to "Bab Remouz", AppLanguage.ES to "Bab Remouz",
            AppLanguage.DE to "Bab Remouz", AppLanguage.IT to "Bab Remouz"
        )
    ),
    GateDescriptor(
        id = "bab_nouader", number = 5,
        topColor = Color(0xFF2F8396), bottomColor = Color(0xFF134857),
        names = mapOf(
            AppLanguage.AR to "باب النوادر", AppLanguage.FR to "Bab Nouader",
            AppLanguage.EN to "Bab Nouader", AppLanguage.ES to "Bab Nouader",
            AppLanguage.DE to "Bab Nouader", AppLanguage.IT to "Bab Nouader"
        )
    ),
    GateDescriptor(
        id = "bab_jiaf", number = 6,
        topColor = Color(0xFF537599), bottomColor = Color(0xFF253B54),
        names = mapOf(
            AppLanguage.AR to "باب الجياف", AppLanguage.FR to "Bab Jiaf",
            AppLanguage.EN to "Bab Jiaf", AppLanguage.ES to "Bab Jiaf",
            AppLanguage.DE to "Bab Jiaf", AppLanguage.IT to "Bab Jiaf"
        )
    ),
    GateDescriptor(
        id = "bab_maqabir", number = 7,
        topColor = Color(0xFF3A7B63), bottomColor = Color(0xFF1B4536),
        names = mapOf(
            AppLanguage.AR to "باب المقابر", AppLanguage.FR to "Bab Maqabir",
            AppLanguage.EN to "Bab Maqabir", AppLanguage.ES to "Bab Maqabir",
            AppLanguage.DE to "Bab Maqabir", AppLanguage.IT to "Bab Maqabir"
        )
    )
)

/**
 * Interactive horizontal ribbon showcasing all Seven Historic Gates of Tetouan inside
 * authentic pointed horseshoe arch portals with brass medallion numbering.
 */
@Composable
fun SevenGatesRibbon(
    places: List<Place>,
    lang: AppLanguage,
    onOpenGate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val placesById = remember(places) { places.associateBy { it.id } }
    val archShape = remember { MoorishArchShape(archHeightFraction = 0.48f, bottomCornerRadius = 10.dp) }
    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_tetouan_gate_1798320381143)
    } else null

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HeritageBrass.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("seven_gates_ribbon")
    ) {
        Column {
            ZelligeDivider(height = 8.dp)
            Column(modifier = Modifier.padding(top = 12.dp, bottom = 14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    ZelligeStarMark(size = 18.dp, tint = HeritageBrass)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sevenGatesTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = sevenGatesSubtitle(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HeritageBrass.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, HeritageBrass.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "7",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = HeritageBrass,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(orderedSevenGates, key = { _, g -> g.id }) { _, gate ->
                        val availablePlace = placesById[gate.id]
                        val gateLabel = gate.names[lang] ?: gate.names[AppLanguage.EN].orEmpty()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(78.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onOpenGate(availablePlace?.id ?: "bab_el_oqla")
                                }
                                .padding(vertical = 4.dp)
                                .testTag("gate_portal_${gate.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(width = 66.dp, height = 78.dp)
                            ) {
                                // Whitewashed lime stone arch frame
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .shadow(
                                            elevation = 4.dp,
                                            shape = archShape,
                                            ambientColor = Color.Black.copy(alpha = 0.2f)
                                        )
                                        .clip(archShape)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(gate.topColor, gate.bottomColor)
                                            )
                                        )
                                        .border(2.dp, HeritageBrass.copy(alpha = 0.72f), archShape)
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_tetouan_gate_1798320381143,
                                        contentDescription = gateLabel,
                                        placeholder = heroPreview,
                                        error = heroPreview,
                                        contentScale = ContentScale.Crop,
                                        alpha = 0.28f,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        gate.topColor.copy(alpha = 0.45f),
                                                        gate.bottomColor.copy(alpha = 0.88f)
                                                    )
                                                )
                                            )
                                    )
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(top = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalance,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.92f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                // Brass medallion number crowning the arch threshold
                                Surface(
                                    shape = CircleShape,
                                    color = HeritageBrass,
                                    border = BorderStroke(1.5.dp, Color.White),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .align(Alignment.BottomCenter)
                                        .offset(y = 6.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = gate.number.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = gateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
