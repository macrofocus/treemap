import com.treemap.HorizontalAlignment
import com.treemap.VerticalAlignment
import com.treemap.algorithm.AlgorithmFactory
import com.treemap.DefaultTreeMapModel
import com.treemap.rendering.RenderingFactory
import com.treemap.TreeMapComponent
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.await
import kotlinx.coroutines.launch
import org.mkui.palette.PaletteFactory
import org.molap.dataframe.DataFrame
import org.molap.json.readJson
import react.FC
import react.Props
import react.create
import react.dom.client.createRoot
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.header
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.option
import react.dom.html.ReactHTML.select
import react.useEffectOnce
import react.useState
import web.cssom.ClassName
import web.dom.ElementId
import web.dom.document

/** The data of the treemap: one row per company of the Forbes Global 2000 (2021), served next to the page */
suspend fun loadData(url: String): DataFrame<Int, String, Any?> {
    val json = window.fetch(url).await().text().await()
    return DataFrame.readJson(json)
}

/** Creates the model of the treemap and sets how it groups, sizes, colors and labels the rows */
fun createModel(dataFrame: DataFrame<Int, String, Any?>): DefaultTreeMapModel<Int, String> {
    // The licence of the library (an app key from the App keys section of the account on treemap.com); without one, the views are marked
    // com.macrofocus.licensing.MacrofocusLicensing.register("MFL1.eyJ...")
    val model = DefaultTreeMapModel(dataFrame)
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

    return model
}

private val groupings = linkedMapOf(
    "Sector / Industry" to listOf("Sector", "Industry"),
    "Continent / Country" to listOf("Continent", "Country"),
    "Sector" to listOf("Sector"),
    "Country" to listOf("Country"),
)
private val sizes = listOf("Market Value", "Revenue", "Profits", "Assets")
private val colors = listOf("Profits", "Market Value", "Revenue", "Assets", "Sector", "Continent")
private val algorithms = linkedMapOf(
    "Squarified" to AlgorithmFactory.SQUARIFIED,
    "Strip" to AlgorithmFactory.STRIP,
    "Slice and dice" to AlgorithmFactory.SLICE,
    "Circle packing" to AlgorithmFactory.CIRCLEPACKING,
    "Voronoi" to AlgorithmFactory.VORONOI,
)

private external interface MenuProps : Props {
    var label: String
    var options: List<String>
    var onChange: (String) -> Unit
}

/** A drop-down menu of options */
private val Menu = FC<MenuProps> { props ->
    label {
        +"${props.label} "
        select {
            onChange = { event -> props.onChange(event.target.value) }
            props.options.forEach { option { +it } }
        }
    }
}

/** The treemap under the menus that change its settings */
private val Demo = FC<Props> {
    val (model, setModel) = useState<DefaultTreeMapModel<Int, String>?>(null)

    useEffectOnce {
        MainScope().launch {
            setModel(createModel(loadData("Forbes Global 2000 - 2021.json")))
        }
    }

    if (model == null) {
        +"Loading…"
        return@FC
    }
    val settings = model.settings

    div {
        className = ClassName("demo")
        header {
            Menu { label = "Group by"; options = groupings.keys.toList(); onChange = { settings.groupByColumns = groupings.getValue(it) } }
            Menu { label = "Size"; options = sizes; onChange = { settings.sizeColumn = it } }
            Menu { label = "Color"; options = colors; onChange = { settings.colorColumn = it } }
            Menu { label = "Algorithm"; options = algorithms.keys.toList(); onChange = { settings.defaultColumnSettings.algorithm = algorithms.getValue(it) } }
        }
        // The treemap fills the element it is rendered into
        div {
            className = ClassName("treemap")
            TreeMapComponent {
                this.model = model
            }
        }
    }
}

fun main() {
    createRoot(document.getElementById(ElementId("root"))!!).render(Demo.create())
}
