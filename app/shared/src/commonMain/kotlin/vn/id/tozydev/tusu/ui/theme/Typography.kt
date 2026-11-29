package vn.id.tozydev.tusu.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.be_vietnam_pro_bold
import vn.id.tozydev.tusu.generated.resources.be_vietnam_pro_extrabold
import vn.id.tozydev.tusu.generated.resources.be_vietnam_pro_medium
import vn.id.tozydev.tusu.generated.resources.be_vietnam_pro_regular
import vn.id.tozydev.tusu.generated.resources.be_vietnam_pro_semibold

private fun TextStyle.styled(family: FontFamily, weight: FontWeight? = fontWeight) =
    copy(fontFamily = family, fontWeight = weight)

/** Be Vietnam Pro, the design's typeface; it covers every Vietnamese diacritic at each weight. */
@Composable
fun beVietnamPro(): FontFamily =
    FontFamily(
        Font(Res.font.be_vietnam_pro_regular, FontWeight.Normal),
        Font(Res.font.be_vietnam_pro_medium, FontWeight.Medium),
        Font(Res.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
        Font(Res.font.be_vietnam_pro_bold, FontWeight.Bold),
        Font(Res.font.be_vietnam_pro_extrabold, FontWeight.ExtraBold),
    )

/** Material 3 sizes in Be Vietnam Pro, with the heavier title and label weights of the design. */
@Composable
fun appTypography(): Typography {
    val family = beVietnamPro()
    return remember(family) {
        Typography().run {
            copy(
                displayLarge = displayLarge.styled(family, FontWeight.ExtraBold),
                displayMedium = displayMedium.styled(family, FontWeight.ExtraBold),
                displaySmall = displaySmall.styled(family, FontWeight.ExtraBold),
                headlineLarge = headlineLarge.styled(family, FontWeight.ExtraBold),
                headlineMedium = headlineMedium.styled(family, FontWeight.ExtraBold),
                headlineSmall = headlineSmall.styled(family, FontWeight.Bold),
                titleLarge = titleLarge.styled(family, FontWeight.Bold),
                titleMedium = titleMedium.styled(family, FontWeight.Bold),
                titleSmall = titleSmall.styled(family, FontWeight.Bold),
                bodyLarge = bodyLarge.styled(family),
                bodyMedium = bodyMedium.styled(family),
                bodySmall = bodySmall.styled(family),
                labelLarge = labelLarge.styled(family, FontWeight.Bold),
                labelMedium = labelMedium.styled(family, FontWeight.Bold),
                labelSmall = labelSmall.styled(family, FontWeight.Bold),
            )
        }
    }
}
