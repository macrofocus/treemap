import androidx.compose.runtime.Composable
import com.treemap.DefaultTreeMap

@Composable
actual fun TreeMapView(treeMap: DefaultTreeMap<Int, String>) {
    treeMap.view!!.component.nativeComponent()
}
