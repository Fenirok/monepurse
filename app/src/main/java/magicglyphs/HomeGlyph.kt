// Animated "home" icon from Magic Glyphs for Jetpack Compose.
// Needs: implementation("com.airbnb.android:lottie-compose:6.6.0")
// Sound, optional: put home.wav in res/raw as home.wav and pass sound = true.
package magicglyphs

import android.media.MediaPlayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.*

private const val homeJson = """{"v":"5.7.4","fr":60,"ip":0,"op":45,"w":24,"h":24,"nm":"home","ddd":0,"assets":[],"layers":[{"ind":1,"ty":4,"nm":"h","ks":{"o":{"a":0,"k":100},"r":{"a":0,"k":0},"p":{"a":0,"k":[12,20]},"a":{"a":0,"k":[12,20,0]},"s":{"a":1,"k":[{"t":0,"s":[100,100],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":1,"s":[100,99.085],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":2,"s":[100,97.003],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":6,"s":[100,85.283],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":7,"s":[100,83.586],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":8,"s":[100,84.469],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":9,"s":[100,87.491],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":10,"s":[100,91.944],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":13,"s":[100,107.053],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":14,"s":[100,110.44],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":15,"s":[100,112.133],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":16,"s":[100,112.272],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":17,"s":[100,111.132],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":18,"s":[100,109.066],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":22,"s":[100,98.773],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":23,"s":[100,97.059],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":25,"s":[100,95.484],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":27,"s":[100,96.065],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":32,"s":[100,100.619],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":34,"s":[100,101.544],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":37,"s":[100,101.382],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":43,"s":[100,99.523],"i":{"x":[0.833,0.833],"y":[0.833,0.833]},"o":{"x":[0.167,0.167],"y":[0.167,0.167]}},{"t":44,"s":[100,100]}]}},"shapes":[{"ty":"gr","nm":"h","it":[{"ty":"sh","ks":{"a":0,"k":{"c":true,"v":[[4,11],[12,4],[20,11],[20,20],[14.5,20],[14.5,15],[9.5,15],[9.5,20],[4,20]],"i":[[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0]],"o":[[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0],[0,0]]}}},{"ty":"st","c":{"a":0,"k":[0.1451,0.3882,0.9216,1]},"o":{"a":0,"k":100},"w":{"a":0,"k":1.75},"lc":2,"lj":2},{"ty":"fl","c":{"a":0,"k":[0.8588,0.9176,0.9961,1]},"o":{"a":0,"k":18},"r":1},{"ty":"tr","p":{"a":0,"k":[0,0]},"a":{"a":0,"k":[0,0]},"s":{"a":0,"k":[100,100]},"r":{"a":0,"k":0},"o":{"a":0,"k":100},"sk":{"a":0,"k":0},"sa":{"a":0,"k":0}}]}],"ddd":0,"sr":1,"ao":0,"ip":0,"op":45,"st":0,"bm":0}],"meta":{"g":"Magic Glyphs"}}"""

@Composable
fun HomeGlyph(size: Dp = 24.dp, sound: Boolean = false, label: String? = null, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.JsonString(homeJson))
    var plays by remember { mutableIntStateOf(0) }
    val progress by animateLottieCompositionAsState(composition, isPlaying = plays > 0, restartOnPlay = true, iterations = 1)
    val context = LocalContext.current
    val soundId = remember { context.resources.getIdentifier("home", "raw", context.packageName) }
    LottieAnimation(
        composition = composition,
        progress = { if (plays == 0) 0f else progress },
        modifier = modifier.size(size)
            .semantics { if (label != null) contentDescription = label }
            .clickable {
                plays++
                if (sound && soundId != 0) MediaPlayer.create(context, soundId)?.apply { setOnCompletionListener { it.release() }; start() }
            }
    )
}
