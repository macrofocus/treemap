import androidx.compose.runtime.Composable
import com.treemap.DefaultTreeMap

/**
 * The view of the treemap. The composable of the view is a platform type (the user interface of each platform has
 * its own), so each platform shows it in its own source set (desktopMain, wasmJsMain, androidMain)
 */
@Composable
expect fun TreeMapView(treeMap: DefaultTreeMap<Int, String>)
