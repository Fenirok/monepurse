// Animated "mic" icon from Magic Glyphs for Jetpack Compose.
// Needs: implementation("com.airbnb.android:lottie-compose:6.6.0")
// Sound, optional: put mic.wav in res/raw as mic.wav and pass sound = true.
package magicglyphs

import android.media.MediaPlayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.*

private const val micJson = """{"v":"5.7.4","fr":60,"ip":0,"op":38,"w":24,"h":24,"nm":"mic","ddd":0,"assets":[],"layers":[{"ind":1,"ty":4,"nm":"stand","ks":{"o":{"a":0,"k":100},"r":{"a":0,"k":0},"p":{"a":0,"k":[12,12]},"a":{"a":0,"k":[12,12,0]},"s":{"a":0,"k":[100,100]}},"shapes":[{"ty":"gr","nm":"stand","it":[{"ty":"sh","ks":{"a":0,"k":{"c":false,"v":[[5.5,11.5],[12,18],[18.5,11.5]],"i":[[0,0],[-3.59,0],[0,3.59]],"o":[[0,3.59],[3.59,0],[0,0]]}}},{"ty":"sh","ks":{"a":0,"k":{"c":false,"v":[[12,18],[12,21]],"i":[[0,0],[0,0]],"o":[[0,0],[0,0]]}}},{"ty":"st","c":{"a":0,"k":[0.1451,0.3882,0.9216,1]},"o":{"a":0,"k":100},"w":{"a":0,"k":1.75},"lc":2,"lj":2},{"ty":"tr","p":{"a":0,"k":[0,0]},"a":{"a":0,"k":[0,0]},"s":{"a":0,"k":[100,100]},"r":{"a":0,"k":0},"o":{"a":0,"k":100},"sk":{"a":0,"k":0},"sa":{"a":0,"k":0}}]}],"ddd":0,"sr":1,"ao":0,"ip":0,"op":38,"st":0,"bm":0},{"ind":2,"ty":4,"nm":"cap","ks":{"o":{"a":0,"k":100},"r":{"a":0,"k":0},"p":{"a":0,"k":[12,8.5]},"a":{"a":0,"k":[12,8.5,0]},"s":{"a":1,"k":[{"t":0,"s":[100,100],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":1,"s":[100.915,100.915],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":2,"s":[102.997,102.997],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":6,"s":[114.717,114.717],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":8,"s":[118.188,118.188],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":9,"s":[117.679,117.679],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":10,"s":[115.459,115.459],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":11,"s":[112.072,112.072],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":14,"s":[100.274,100.274],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":15,"s":[97.208,97.208],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":16,"s":[94.996,94.996],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":17,"s":[93.706,93.706],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":19,"s":[93.65,93.65],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":24,"s":[100.191,100.191],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":27,"s":[102.375,102.375],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":29,"s":[102.268,102.268],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":36,"s":[99.227,99.227],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":37,"s":[100,100]}]}},"shapes":[{"ty":"gr","nm":"cap","it":[{"ty":"sh","ks":{"a":0,"k":{"c":true,"v":[[12,3],[12,3],[15,6],[15,11],[12,14],[12,14],[9,11],[9,6]],"i":[[-1.657,0],[0,0],[0,-1.657],[0,0],[1.657,0],[0,0],[0,1.657],[0,0]],"o":[[0,0],[1.657,0],[0,0],[0,1.657],[0,0],[-1.657,0],[0,0],[0,-1.657]]}}},{"ty":"st","c":{"a":0,"k":[0.1451,0.3882,0.9216,1]},"o":{"a":0,"k":100},"w":{"a":0,"k":1.75},"lc":2,"lj":2},{"ty":"fl","c":{"a":0,"k":[0.8588,0.9176,0.9961,1]},"o":{"a":0,"k":18},"r":1},{"ty":"tr","p":{"a":0,"k":[0,0]},"a":{"a":0,"k":[0,0]},"s":{"a":0,"k":[100,100]},"r":{"a":0,"k":0},"o":{"a":0,"k":100},"sk":{"a":0,"k":0},"sa":{"a":0,"k":0}}]}],"ddd":0,"sr":1,"ao":0,"ip":0,"op":38,"st":0,"bm":0}],"meta":{"g":"Magic Glyphs"}}"""

@Composable
fun MicGlyph(
    size: Dp = 24.dp,
    sound: Boolean = false,
    label: String? = null,
    modifier: Modifier = Modifier,
    playTrigger: Int = 0,
    clickable: Boolean = true,
    tintColor: Color? = null,
    fillColor: Color? = tintColor
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.JsonString(micJson))
    var plays by remember { mutableIntStateOf(0) }
    val totalPlays = plays + playTrigger
    val animatable = rememberLottieAnimatable()
    val context = LocalContext.current
    val soundId = remember { context.resources.getIdentifier("mic", "raw", context.packageName) }

    val currentTint by rememberUpdatedState(tintColor)
    val currentFill by rememberUpdatedState(fillColor)
    val dynamicProperties = if (tintColor != null) {
        rememberLottieDynamicProperties(
            rememberLottieDynamicProperty(LottieProperty.STROKE_COLOR, "**") {
                (currentTint ?: Color(0xFF2563EB)).toArgb()
            },
            rememberLottieDynamicProperty(LottieProperty.COLOR, "**") {
                (currentFill ?: currentTint ?: Color(0xFFDBEAFE)).toArgb()
            }
        )
    } else {
        null
    }

    LaunchedEffect(totalPlays) {
        if (totalPlays > 0) {
            if (sound && soundId != 0) {
                MediaPlayer.create(context, soundId)?.apply {
                    setOnCompletionListener { it.release() }
                    start()
                }
            }
            composition?.let {
                animatable.animate(
                    composition = it,
                    iteration = 1,
                    iterations = 1,
                    initialProgress = 0f
                )
            }
        }
    }

    LottieAnimation(
        composition = composition,
        progress = { if (totalPlays == 0) 0f else animatable.progress },
        dynamicProperties = dynamicProperties,
        modifier = modifier
            .size(size)
            .semantics { if (label != null) contentDescription = label }
            .then(
                if (clickable) {
                    Modifier.clickable { plays++ }
                } else {
                    Modifier
                }
            )
    )
}
