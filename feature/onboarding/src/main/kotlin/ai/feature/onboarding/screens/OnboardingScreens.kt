package ai.feature.onboarding.screens

import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.SegmentedControl
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SliderRow
import ai.calistir.design.components.ToggleRow
import ai.calistir.design.themes.LocalCalistirTokens
import ai.feature.onboarding.BaseScreen
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import kotlin.math.roundToInt

@Immutable
private data class ProductSeed(val label: String, val aliases: List<String>)

private val PRODUCTS = listOf(
    ProductSeed("fetty", listOf("FET", "POW", "POWDER")),
    ProductSeed("pills", listOf("BLUES", "BERRIES", "PERKS")),
    ProductSeed("xans", listOf("FOOTBALLS", "BARS")),
    ProductSeed("coke", listOf("WHITE GIRL", "BLOW", "YAYO")),
    ProductSeed("meth", listOf("CLEAR", "WINDOWS", "DOPE")),
)

private val WELCOME_BULLETS = listOf(
    "THE DECK RANKS INTEREST ALONG THE CORRIDOR AND DRAFTS EVERY REPLY.",
    "ARRIVAL ALERTS FOLLOW YOUR URGENCY PROFILE AND THE CUSTOMER'S ACK.",
    "THE VAULT KEEPS PLAINTEXT OFF DISK; A LOCK REDACTES EVERY SURFACE.",
)

@Immutable
private data class OnboardingBrandState(val brand: String = "CALISTIR", val currency: Int = 0)

@Immutable
private data class OnboardingProductsState(
    val enabled: Set<String> = PRODUCTS.map { it.label }.toSet(),
)

@Immutable
private data class OnboardingPricesState(
    val floors: Map<String, String> = PRODUCTS.associate { it.label to DEFAULT_FLOORS.getValue(it.label) },
)

private val DEFAULT_FLOORS = mapOf(
    "fetty" to "120",
    "pills" to "15",
    "xans" to "8",
    "coke" to "150",
    "meth" to "100",
)

@Immutable
private data class OnboardingCapsState(val detour: Float = 0.375f, val arrivalCap: Int = 3)

@Composable
fun OnboardingWizardScreen(
    step: Int = 1,
    onBack: () -> Unit = {},
    onNext: () -> Unit = {},
    onDone: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    val safeStep = step.coerceIn(1, LAST_STEP)
    var brand by remember { mutableStateOf(OnboardingBrandState()) }
    var products by remember { mutableStateOf(OnboardingProductsState()) }
    var prices by remember { mutableStateOf(OnboardingPricesState()) }
    var caps by remember { mutableStateOf(OnboardingCapsState()) }
    BaseScreen(
        title = "ONBOARDING",
        status = "STEP $safeStep / $LAST_STEP",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                label = if (safeStep == LAST_STEP) "ENTER CONSOLE" else "CONTINUE",
                modifier = Modifier.semantics {
                    contentDescription = if (safeStep == LAST_STEP) "Enter console" else "Continue"
                },
                onClick = if (safeStep == LAST_STEP) onDone else onNext,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item { ProgressTrack(safeStep) }
            when (safeStep) {
                1 -> welcomeStep(tokens)
                2 -> brandStep(tokens, brand) { brand = it }
                3 -> productsStep(tokens, products) { label, on ->
                    products = products.copy(
                        enabled = if (on) products.enabled + label else products.enabled - label,
                    )
                }
                4 -> pricesStep(tokens, prices) { label, value ->
                    prices = prices.copy(floors = prices.floors + (label to value))
                }
                5 -> capsStep(tokens, caps) { next ->
                    caps = next
                }
                6 -> readyStep(tokens, caps, products.enabled.size)
            }
        }
    }
}

@Composable
private fun ProgressTrack(step: Int) {
    val tokens = LocalCalistirTokens.current
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(tokens.metrics.space8)
            .semantics {
                contentDescription = "Step $step of $LAST_STEP"
                progressBarRangeInfo = ProgressBarRangeInfo(step.toFloat(), 1f..LAST_STEP.toFloat())
            },
    ) {
        val gap = tokens.metrics.space4.toPx()
        val cell = (size.width - gap * (LAST_STEP - 1)) / LAST_STEP
        repeat(LAST_STEP) { index ->
            val left = index * (cell + gap)
            if (index < step) {
                drawRect(tokens.colors.action, Offset(left, 0f), Size(cell, size.height))
            } else {
                drawRect(
                    color = tokens.colors.bracket,
                    topLeft = Offset(left, 0f),
                    size = Size(cell, size.height),
                    style = Stroke(tokens.metrics.rule.toPx()),
                )
            }
        }
    }
}

private fun LazyListScope.welcomeStep(tokens: ai.calistir.design.tokens.CalistirTokens) {
    item {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            SectionRule("WELCOME")
            BodyText("This console runs the trip: interest, reply, arrival and ledger. You keep the mode dial.")
        }
    }
    WELCOME_BULLETS.forEachIndexed { index, line ->
        item(key = line) {
            Panel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    MicroLabel((index + 1).toString().padStart(2, '0'))
                    BodyText(line)
                }
            }
        }
    }
    item { NotePanel("SIX STEPS / NO ACCOUNT REQUIRED") }
}

private fun LazyListScope.brandStep(
    tokens: ai.calistir.design.tokens.CalistirTokens,
    state: OnboardingBrandState,
    onChange: (OnboardingBrandState) -> Unit,
) {
    item { SectionRule("BRAND") }
    item {
        FieldText(
            value = state.brand,
            placeholder = "brand",
            modifier = Modifier.semantics { contentDescription = "Brand name" },
            onValueChange = { onChange(state.copy(brand = it)) },
        )
    }
    item { SectionRule("CURRENCY") }
    item {
        SegmentedControl(
            options = listOf("EUR", "USD", "GBP"),
            selectedIndex = state.currency,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Currency" },
            onSelect = { onChange(state.copy(currency = it)) },
        )
    }
    item { NotePanel("CURRENCY SETS FLOOR DISPLAY / EDITABLE LATER") }
    item { SectionRule("PREVIEW") }
    item {
        Panel(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                MicroLabel("DECK HEADER")
                BodyText(state.brand.ifBlank { "BRAND" })
                KeyValueRow("SAMPLE", "€ 120")
            }
        }
    }
    item { NotePanel("THE NAME SITS ON EVERY DECK CARD") }
}

private fun LazyListScope.productsStep(
    tokens: ai.calistir.design.tokens.CalistirTokens,
    state: OnboardingProductsState,
    onToggle: (String, Boolean) -> Unit,
) {
    item { SectionRule("PRODUCT LINES") }
    PRODUCTS.forEach { product ->
        item(key = product.label) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                ToggleRow(
                    label = product.label.uppercase(),
                    checked = product.label in state.enabled,
                    modifier = Modifier.semantics { contentDescription = "${product.label} product line" },
                    onCheckedChange = { onToggle(product.label, it) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    product.aliases.forEach { alias ->
                        Chip(label = alias, selected = false)
                    }
                }
            }
        }
    }
    item { NotePanel("ALIASES RESOLVE RECOGNITION ONLY / NEVER PRICING") }
}

private fun LazyListScope.pricesStep(
    tokens: ai.calistir.design.tokens.CalistirTokens,
    state: OnboardingPricesState,
    onChange: (String, String) -> Unit,
) {
    item { SectionRule("FLOORS / EUR") }
    PRODUCTS.forEach { product ->
        item(key = product.label) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                MicroLabel(product.label)
                FieldText(
                    value = state.floors[product.label].orEmpty(),
                    placeholder = "floor",
                    modifier = Modifier.semantics { contentDescription = "${product.label} floor price" },
                    onValueChange = { onChange(product.label, it) },
                )
            }
        }
    }
    item { NotePanel("HAGGLING BELOW FLOOR ESCALATES TO THE DECK") }
}

private fun LazyListScope.capsStep(
    tokens: ai.calistir.design.tokens.CalistirTokens,
    state: OnboardingCapsState,
    onChange: (OnboardingCapsState) -> Unit,
) {
    item { SectionRule("DETOUR") }
    item {
        SliderRow(
            label = "DETOUR CAP",
            fraction = state.detour,
            modifier = Modifier.semantics { contentDescription = "Detour cap" },
            valueText = "${(state.detour * 40f).roundToInt()} MIN",
            onFraction = { onChange(state.copy(detour = it)) },
        )
    }
    item { SectionRule("ARRIVAL") }
    item {
        SegmentedControl(
            options = listOf("1", "2", "3"),
            selectedIndex = state.arrivalCap - 1,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Arrival cap" },
            onSelect = { onChange(state.copy(arrivalCap = it + 1)) },
        )
    }
    item { NotePanel("CAPS BOUND THE BRIEF / NEVER THE CORRIDOR") }
    item {
        Panel(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                KeyValueRow("A LIST DETOUR", "${(state.detour * 40f).roundToInt()} MIN")
                KeyValueRow("UNKNOWN DETOUR", "5 MIN")
                KeyValueRow("ARRIVAL CAP", state.arrivalCap.toString())
            }
        }
    }
}

private fun LazyListScope.readyStep(
    tokens: ai.calistir.design.tokens.CalistirTokens,
    state: OnboardingCapsState,
    enabledProducts: Int,
) {
    item {
        Panel(Modifier.fillMaxWidth()) {
            DisplayValue("5", "FIRST SALE IN 5 MINUTES")
        }
    }
    item { SectionRule("SUMMARY") }
    item {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            KeyValueRow("PRODUCTS", enabledProducts.toString())
            KeyValueRow("ALIASES", ALIAS_COUNT.toString())
            KeyValueRow("CURRENCY", "EUR")
            KeyValueRow("DETOUR CAP", "${(state.detour * 40f).roundToInt()} MIN")
            KeyValueRow("ARRIVAL CAP", state.arrivalCap.toString())
        }
    }
    item { NotePanel("MODE STARTS IN DARK / NOTHING PROMISED UNTIL YOU DIAL") }
}

@Composable
private fun NotePanel(text: String) {
    Panel(Modifier.fillMaxWidth()) {
        BodyText(text, state = ControlState.Disabled)
    }
}

private const val LAST_STEP = 6
private const val ALIAS_COUNT = 14
