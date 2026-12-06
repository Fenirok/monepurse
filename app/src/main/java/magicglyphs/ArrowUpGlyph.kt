// Animated "arrow-up" icon from Magic Glyphs for Jetpack Compose.
// Needs: implementation("com.airbnb.android:lottie-compose:6.6.0")
// Sound, optional: put arrow-up.wav in res/raw as arrow_up.wav and pass sound = true.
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

private const val arrowUpJson = """{"v":"5.7.4","fr":60,"ip":0,"op":100,"w":24,"h":24,"nm":"arrow-up","ddd":0,"assets":[],"layers":[{"ind":1,"ty":4,"nm":"a","ks":{"o":{"a":0,"k":100},"r":{"a":0,"k":0},"p":{"a":1,"k":[{"t":0,"s":[12,12],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":1,"s":[12,11.751],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":2,"s":[12,11.166],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":3,"s":[12,10.338],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":6,"s":[12,7.366],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":7,"s":[12,6.496],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":8,"s":[12,5.789],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":9,"s":[12,5.277],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":10,"s":[12,4.972],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":11,"s":[12,5.118],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":12,"s":[12,5.782],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":13,"s":[12,6.838],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":14,"s":[12,8.148],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":16,"s":[12,10.988],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":17,"s":[12,12.28],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":18,"s":[12,13.367],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":19,"s":[12,14.193],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":20,"s":[12,14.731],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":21,"s":[12,14.978],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":22,"s":[12,14.958],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":23,"s":[12,14.708],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":24,"s":[12,14.283],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":25,"s":[12,13.739],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":27,"s":[12,12.53],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":28,"s":[12,11.968],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":29,"s":[12,11.488],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":30,"s":[12,11.117],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":31,"s":[12,10.867],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":32,"s":[12,10.741],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":33,"s":[12,10.732],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":34,"s":[12,10.823],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":35,"s":[12,10.993],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":36,"s":[12,11.218],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":39,"s":[12,11.975],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":40,"s":[12,12.187],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":41,"s":[12,12.353],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":42,"s":[12,12.468],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":43,"s":[12,12.531],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":44,"s":[12,12.543],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":46,"s":[12,12.443],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":51,"s":[12,11.934],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":53,"s":[12,11.807],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":54,"s":[12,11.777],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":57,"s":[12,11.806],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":63,"s":[12,12.055],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":66,"s":[12,12.099],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":76,"s":[12,11.961],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":87,"s":[12,12.016],"i":{"x":0.833,"y":0.833},"o":{"x":0.167,"y":0.167}},{"t":99,"s":[12,12]}]},"a":{"a":0,"k":[12,12,0]},"s":{"a":0,"k":[100,100]}},"shapes":[{"ty":"gr","nm":"a","it":[{"ty":"sh","ks":{"a":0,"k":{"c":false,"v":[[12,20],[12,5]],"i":[[0,0],[0,0]],"o":[[0,0],[0,0]]}}},{"ty":"sh","ks":{"a":0,"k":{"c":false,"v":[[6.5,10.5],[12,5],[17.5,10.5]],"i":[[0,0],[0,0],[0,0]],"o":[[0,0],[0,0],[0,0]]}}},{"ty":"st","c":{"a":0,"k":[0.1451,0.3882,0.9216,1]},"o":{"a":0,"k":100},"w":{"a":0,"k":1.75},"lc":2,"lj":2},{"ty":"tr","p":{"a":0,"k":[0,0]},"a":{"a":0,"k":[0,0]},"s":{"a":0,"k":[100,100]},"r":{"a":0,"k":0},"o":{"a":0,"k":100},"sk":{"a":0,"k":0},"sa":{"a":0,"k":0}}]}],"ddd":0,"sr":1,"ao":0,"ip":0,"op":100,"st":0,"bm":0}],"meta":{"g":"Magic Glyphs"}}"""

@Composable
fun ArrowUpGlyph(size: Dp = 24.dp, sound: Boolean = false, label: String? = null, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.JsonString(arrowUpJson))
    var plays by remember { mutableIntStateOf(0) }
    val progress by animateLottieCompositionAsState(composition, isPlaying = plays > 0, restartOnPlay = true, iterations = 1)
    val context = LocalContext.current
    val soundId = remember { context.resources.getIdentifier("arrow_up", "raw", context.packageName) }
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
