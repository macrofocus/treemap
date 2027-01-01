import com.treemap.HorizontalAlignment
import com.treemap.VerticalAlignment
import com.treemap.algorithm.AlgorithmFactory
import com.treemap.DefaultTreeMapModel
import com.treemap.rendering.RenderingFactory
import com.treemap.TreeMapComponent
import js.objects.unsafeJso
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.await
import kotlinx.coroutines.launch
import mui.material.AppBar
import mui.material.AppBarPosition
import mui.material.Box
import mui.material.CircularProgress
import mui.material.CssBaseline
import mui.material.FormControl
import mui.material.InputLabel
import mui.material.MenuItem
import mui.material.Select
import mui.material.Toolbar
import mui.material.Typography
import mui.material.styles.ThemeProvider
import mui.material.styles.TypographyVariant
import mui.material.styles.createTheme
import org.mkui.palette.PaletteFactory
import org.molap.dataframe.DataFrame
import org.molap.json.readJson
import react.FC
import react.Props
import react.ReactNode
import react.create
import react.dom.client.createRoot
import react.useEffectOnce
import react.useState
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.Position
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.dom.ElementId
import web.dom.document
import web.cssom.column
import web.cssom.flex
import web.cssom.relative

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

private external interface ChoiceProps : Props {
    var label: String
    var options: List<String>
    var onChange: (String) -> Unit
}

/** A Material UI drop-down menu of options */
private val Choice = FC<ChoiceProps> { props ->
    var selected by useState(props.options.first())
    FormControl {
        fullWidth = true
        InputLabel { +props.label }
        Select {
            label = ReactNode(props.label)
            // The Kotlin wrappers type the value of a Select as Nothing?: its options are strings here
            value = selected.unsafeCast<Nothing?>()
            onChange = { event, _ ->
                val value = event.target.asDynamic().value as String
                selected = value
                props.onChange(value)
            }
            props.options.forEach { option ->
                MenuItem {
                    this.value = option
                    +option
                }
            }
        }
    }
}

/** The application: a bar, the menus that change the settings of the treemap, and the treemap */
private val App = FC<Props> {
    val (model, setModel) = useState<DefaultTreeMapModel<Int, String>?>(null)

    useEffectOnce {
        MainScope().launch {
            setModel(createModel(loadData("Forbes Global 2000 - 2021.json")))
        }
    }

    Box {
        sx = unsafeJso { height = 100.pct; display = Display.flex; flexDirection = FlexDirection.column }

        AppBar {
            position = AppBarPosition.static
            Toolbar {
                Typography {
                    variant = TypographyVariant.h6
                    +"TreeMap for Material UI"
                }
            }
        }

        Box {
            sx = unsafeJso { flexGrow = number(1.0); minHeight = 0.px; display = Display.flex }

            if (model == null) {
                CircularProgress { sx = unsafeJso { margin = 24.px } }
            } else {
                val settings = model.settings
                // The menus change the settings of the model, which the treemap follows
                Box {
                    sx = unsafeJso { width = 240.px; padding = 16.px; display = Display.flex; flexDirection = FlexDirection.column; gap = 16.px }
                    Choice { label = "Group by"; options = groupings.keys.toList(); onChange = { settings.groupByColumns = groupings.getValue(it) } }
                    Choice { label = "Size"; options = sizes; onChange = { settings.sizeColumn = it } }
                    Choice { label = "Color"; options = colors; onChange = { settings.colorColumn = it } }
                    Choice { label = "Algorithm"; options = algorithms.keys.toList(); onChange = { settings.defaultColumnSettings.algorithm = algorithms.getValue(it) } }
                }
                // The treemap fills the element it is rendered into
                Box {
                    sx = unsafeJso { flexGrow = number(1.0); position = Position.relative }
                    TreeMapComponent {
                        this.model = model
                    }
                }
            }
        }
    }
}

fun main() {
    createRoot(document.getElementById(ElementId("root"))!!).render(
        ThemeProvider.create {
            theme = createTheme()
            CssBaseline()
            App()
        }
    )
}
