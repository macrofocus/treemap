import com.treemap.HorizontalAlignment
import com.treemap.VerticalAlignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import com.treemap.algorithm.AlgorithmFactory
import com.treemap.DefaultTreeMap
import com.treemap.rendering.RenderingFactory
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.mkui.palette.PaletteFactory
import org.molap.dataframe.DataFrame
import org.molap.json.readJson
import org.w3c.fetch.Response

/**
 * TreeMap for Compose for Web (Kotlin/Wasm): the 2000 largest public companies of the world (Forbes Global 2000, 2021),
 * grouped by sector and industry, sized by market value and colored by profits.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(document.body!!) {
        var treeMap by remember { mutableStateOf<DefaultTreeMap<Int, String>?>(null) }

        // Loads the data, served next to the page, and configures the treemap once
        LaunchedEffect(Unit) {
            treeMap = createTreeMap(loadData("Forbes Global 2000 - 2021.json"))
        }

        when (val loaded = treeMap) {
            null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> App(loaded)
        }
    }
}

/** The data of the treemap: one row per company, read from a JSON file */
suspend fun loadData(url: String): DataFrame<Int, String, Any?> {
    val response = window.fetch(url).await<Response>()
    val json = response.text().await<JsString>().toString()
    return DataFrame.readJson(json)
}

/** Creates the treemap of a data frame and sets how it groups, sizes, colors and labels its rows */
fun createTreeMap(dataFrame: DataFrame<Int, String, Any?>): DefaultTreeMap<Int, String> {
    // The licence of the library (an app key from the App keys section of the account on treemap.com); without one, the views are marked
    // com.macrofocus.licensing.MacrofocusLicensing.register("MFL1.eyJ...")
    val treeMap = DefaultTreeMap(dataFrame)
    val model = treeMap.model!!
    val settings = model.settings

    // General: how the cells are drawn and laid out
    settings.rendering = RenderingFactory.CUSHION
    settings.defaultColumnSettings.algorithm = AlgorithmFactory.SQUARIFIED

    // Group by: the hierarchy of the treemap
    settings.groupByColumns = listOf("Sector", "Industry")

    // Size: the area of each cell
    settings.sizeColumn = "Market Value"

    // Color: a diverging palette from red (losses) to green (profits)
    settings.colorColumn = "Profits"
    val colorMap = model.getColorMap("Profits")!!
    colorMap.palette = PaletteFactory.instance["negpos"]!!.getPalette()
    colorMap.interval!!.setValue(-63.93, 127.86)

    // Labels: the company names, shrunk to fit their cells
    val companySettings = settings.getColumnSettings("Company")
    companySettings.labelingMinimumCharactersToDisplay = 5
    companySettings.labelingResizeTextToFitShape = true
    companySettings.labelingVerticalAlignment = VerticalAlignment.Center
    companySettings.labelingHorizontalAlignment = HorizontalAlignment.Center

    return treeMap
}

/** The groupings offered in the "Group by" menu */
private val groupings = linkedMapOf(
    "Sector / Industry" to listOf("Sector", "Industry"),
    "Continent / Country" to listOf("Continent", "Country"),
    "Sector" to listOf("Sector"),
    "Country" to listOf("Country"),
)

/** The layout algorithms offered in the "Algorithm" menu */
private val algorithms = linkedMapOf(
    "Squarified" to AlgorithmFactory.SQUARIFIED,
    "Strip" to AlgorithmFactory.STRIP,
    "Slice and dice" to AlgorithmFactory.SLICE,
    "Circle packing" to AlgorithmFactory.CIRCLEPACKING,
    "Voronoi" to AlgorithmFactory.VORONOI,
)

/** The treemap next to the menus that change its settings */
@Composable
fun App(treeMap: DefaultTreeMap<Int, String>) {
    val model = treeMap.model!!
    val settings = model.settings

    MaterialTheme {
        Surface {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.width(240.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Choice("Group by", groupings.keys.toList(), "Sector / Industry") {
                        settings.groupByColumns = groupings.getValue(it)
                    }
                    Choice("Size", model.sizeColumns.filterNotNull(), settings.sizeColumn!!) {
                        settings.sizeColumn = it
                    }
                    Choice("Color", model.colorColumns.filterNotNull(), settings.colorColumn!!) {
                        settings.colorColumn = it
                    }
                    Choice("Algorithm", algorithms.keys.toList(), "Squarified") {
                        settings.defaultColumnSettings.algorithm = algorithms.getValue(it)
                    }
                }
                // The view of the treemap, as a composable
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    treeMap.view!!.component.nativeComponent()
                }
            }
        }
    }
}

/** A drop-down menu of options */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Choice(label: String, options: List<String>, initial: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(initial) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        selected = option
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}
