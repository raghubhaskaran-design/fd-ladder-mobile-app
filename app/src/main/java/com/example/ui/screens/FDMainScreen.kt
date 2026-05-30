package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BankDetails
import com.example.data.FDGrowthResult
import com.example.data.LadderProjectedYear
import com.example.ui.AIAnalysisState
import com.example.ui.FDViewModel
import com.example.ui.components.GrowthLineChart
import com.example.ui.components.LadderFlowVisualizer
import com.example.ui.components.RateComparisonChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FDMainScreen(
    viewModel: FDViewModel,
    modifier: Modifier = Modifier
) {
    val amount by viewModel.amount.collectAsState()
    val isSenior by viewModel.isSenior.collectAsState()
    val withTds by viewModel.withTds.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedBankId by viewModel.selectedBankId.collectAsState()
    val banks by viewModel.banks.collectAsState()
    val projections by viewModel.projections.collectAsState()
    val ladderSimulation by viewModel.ladderSimulation.collectAsState()
    val aiState by viewModel.aiState.collectAsState()

    val currentBank = remember(banks, selectedBankId) {
        banks.firstOrNull { it.id == selectedBankId } ?: banks.first()
    }

    val focusManager = LocalFocusManager.current
    var inputAmountText by remember { mutableStateOf(String.format("%.0f", amount)) }

    // Synchronize local input state if amount updates from suggesters
    LaunchedEffect(amount) {
        val parsedLocal = inputAmountText.toDoubleOrNull() ?: 0.0
        if (Math.abs(parsedLocal - amount) > 0.01) {
            inputAmountText = String.format("%.0f", amount)
        }
    }

    val avgRate = currentBank.regularRates.average() + (if (isSenior) currentBank.seniorCitizenBonus else 0.0)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "FD",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Column {
                            Text(
                                text = "FD Optimizer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )
                            Text(
                                text = "Smart Analysis & Laddering",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 11.sp,
                                lineHeight = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 16.sp)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Persistent core variables Input Panel
            InputCardPanel(
                amountText = inputAmountText,
                onAmountChange = { text ->
                    val filtered = text.filter { it.isDigit() || it == '.' }
                    inputAmountText = filtered
                    val newVal = filtered.toDoubleOrNull() ?: 0.0
                    viewModel.setAmount(newVal)
                },
                isSenior = isSenior,
                onSeniorChange = { viewModel.setIsSenior(it) },
                withTds = withTds,
                onTdsChange = { viewModel.setWithTds(it) },
                onAmountPresetSelected = { presetValue ->
                    viewModel.setAmount(presetValue)
                },
                avgRate = avgRate
            )

            // Dynamic view selector tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    text = { Text("Rates & Growth", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    text = { Text("Ladder simulator", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Menu, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    text = { Text("AI Advisory", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            // Dynamic Content
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    slideInHorizontally { width -> if (targetState > initialState) width else -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> if (targetState > initialState) -width else width } + fadeOut()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { targetTab ->
                when (targetTab) {
                    0 -> RatesAndProjectionsTab(
                        banks = banks,
                        selectedBankId = selectedBankId,
                        currentBank = currentBank,
                        projections = projections,
                        amount = amount,
                        isSenior = isSenior,
                        onBankSelected = { viewModel.setSelectedBankId(it) },
                        onRateEdited = { yearsIndex, newRate -> 
                            viewModel.updateBankRate(currentBank.id, yearsIndex, newRate)
                        }
                    )
                    1 -> LadderSimulatorTab(
                        ladderSimulation = ladderSimulation,
                        currentBank = currentBank,
                        amount = amount,
                        isSenior = isSenior,
                        withTds = withTds
                    )
                    2 -> AIAdvisoryTab(
                        aiState = aiState,
                        onAnalyzeTriggered = { viewModel.triggerAIAnalysis() },
                        amount = amount,
                        isSenior = isSenior,
                        withTds = withTds,
                        banks = banks
                    )
                }
            }
        }
    }
}



@Composable
fun InputCardPanel(
    amountText: String,
    onAmountChange: (String) -> Unit,
    isSenior: Boolean,
    onSeniorChange: (Boolean) -> Unit,
    withTds: Boolean,
    onTdsChange: (Boolean) -> Unit,
    onAmountPresetSelected: (Double) -> Unit,
    avgRate: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: title and "Senior Citizen" quick toggle or label
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INVESTMENT DETAILS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.sp
                )
                // Small compact status badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSenior) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                        .clickable { onSeniorChange(!isSenior) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isSenior) "Senior Citizen: On" else "Senior Citizen: Off",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSenior) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // High Density custom Text Field for ₹ and input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(end = 6.dp)
                )
                
                BasicTextField(
                    value = amountText,
                    onValueChange = onAmountChange,
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = MaterialTheme.colorScheme.outline,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                
                if (amountText.isNotEmpty()) {
                    IconButton(onClick = { onAmountChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear input",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Preset fast chip selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf(
                    "₹1 L" to 100000.0,
                    "₹5 L" to 500000.0,
                    "₹10 L" to 1000000.0,
                    "₹25 L" to 2500000.0
                )
                presets.forEach { (label, value) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                            .clickable { onAmountPresetSelected(value) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // High density metrics banner & toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Avg Rate metric
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Avg Rate",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = String.format("%.2f%%", avgRate),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                // Simulate TDS / Tax Slab status metric
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable { onTdsChange(!withTds) }
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tax Slab",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                        // A small indicator bullet
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (withTds) Color(0xFF4CAF50) else Color.Gray)
                        )
                    }
                    Text(
                        text = if (withTds) "10% TDS" else "No TDS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun RatesAndProjectionsTab(
    banks: List<BankDetails>,
    selectedBankId: String,
    currentBank: BankDetails,
    projections: List<FDGrowthResult>,
    amount: Double,
    isSenior: Boolean,
    onBankSelected: (String) -> Unit,
    onRateEdited: (Int, Double) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        // Horizontal bank selection chips
        Text(
            text = "Select Bank Rate Catalog",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            banks.forEach { bank ->
                val selected = bank.id == selectedBankId
                val containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                val contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                val border = if (selected) null else FilterChipDefaults.filterChipBorder(enabled = true, selected = false)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(containerColor)
                        .clickable { onBankSelected(bank.id) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = bank.logoText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                        Text(
                            text = "${bank.regularRates.last()}%",
                            fontSize = 10.sp,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Visual Charts Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                RateComparisonChart(
                    regularRates = currentBank.regularRates,
                    seniorBonus = currentBank.seniorCitizenBonus
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)

                GrowthLineChart(
                    projections = projections,
                    initialAmount = amount
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Table List Title
        Text(
            text = "Compounding growth projection table (5 years)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Tabular grid data presentation
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Table header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("YEAR", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                    Text("RATE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    Text("INTEREST", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), textAlign = TextAlign.End)
                    Text("TDS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
                    Text("BAL.", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f), textAlign = TextAlign.End)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // Projected Rows
                projections.forEach { result ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Year ${result.year}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(0.8f)
                        )
                        Text(
                            text = String.format("%.2f%%", result.interestRatePercent),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = String.format("₹%,.0f", result.interestAccrued),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1.5f),
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (result.tdsDeducted > 0) String.format("₹%,.0f", result.tdsDeducted) else "₹0",
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1.2f),
                            textAlign = TextAlign.End,
                            color = if (result.tdsDeducted > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format("₹%,.0f", result.closingBalance),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(2f),
                            textAlign = TextAlign.End
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Dynamic Interest Rate Editor Card
        RateEditorCard(
            bank = currentBank,
            onRateEdited = onRateEdited
        )
    }
}

@Composable
fun RateEditorCard(
    bank: BankDetails,
    onRateEdited: (Int, Double) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Customize Interest Rates for ${bank.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (expanded) "Collapse ▲" else "Expand ▼",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (expanded) {
                Spacer(Modifier.height(14.dp))
                bank.regularRates.forEachIndexed { idx, rate ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Year ${idx + 1} rate", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Slider(
                                value = rate.toFloat(),
                                onValueChange = { newVal -> onRateEdited(idx, newVal.toDouble()) },
                                valueRange = 1.0f..15.0f,
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                            )
                            Text(
                                text = String.format("%.2f%%", rate),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(55.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LadderSimulatorTab(
    ladderSimulation: List<LadderProjectedYear>,
    currentBank: BankDetails,
    amount: Double,
    isSenior: Boolean,
    withTds: Boolean
) {
    val scrollState = rememberScrollState()
    var displayYearStep by remember { mutableStateOf(1) } // 1..5 step navigation
    val selectedSimYear = ladderSimulation.firstOrNull { it.year == displayYearStep }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        // Conceptual Explainer Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "What is an FD Laddering Strategy?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Instead of locking ₹${String.format("%,.0f", amount)} into a single 5-Year FD, we split it into 5 tranches (₹${String.format("%,.0f", amount/5.0)} each) invested for 1, 2, 3, 4, and 5 years respectively.\n\nEvery year, the oldest FD matures. We reinvest those proceeds into a fresh 5-Year FD. Within 5 years, you establish a loop with high 5-year yields on 100% of the funds combined with annual liquidity!",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Laddering interactive timeline stepper
        Text(
            text = "FD Ladder Reinvestment Step Simulation",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { yr ->
                val active = displayYearStep == yr
                Button(
                    onClick = { displayYearStep = yr },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Year $yr", fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Flow Graph Card
        if (selectedSimYear != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    LadderFlowVisualizer(
                        maturingAmount = selectedSimYear.maturingAmount,
                        reinvestedAmount = selectedSimYear.reinvestedAmount,
                        totalPortfolioValue = selectedSimYear.totalPortfolioValue,
                        year = displayYearStep
                    )

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = selectedSimYear.explanation,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Total portfolio ladder value progress table
        Text(
            text = "5-Year Portfolio Growth Under Ladder",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Table header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("YEAR", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("MATURING (₹)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), textAlign = TextAlign.End)
                    Text("REINVESTING 5Y (₹)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f), textAlign = TextAlign.End)
                    Text("PORTFOLIO VAL. (₹)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f), textAlign = TextAlign.End)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                ladderSimulation.forEach { simulationYear ->
                    val highlight = simulationYear.year == displayYearStep
                    val rowBg = if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else Color.Transparent
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg, RoundedCornerShape(4.dp))
                            .clickable { displayYearStep = simulationYear.year }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "End of Yr ${simulationYear.year}",
                            fontSize = 12.sp,
                            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = String.format("₹%,.0f", simulationYear.maturingAmount),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1.5f),
                            textAlign = TextAlign.End,
                            color = if (simulationYear.maturingAmount > 0) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format("₹%,.0f", simulationYear.reinvestedAmount),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1.8f),
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = String.format("₹%,.0f", simulationYear.totalPortfolioValue),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(2f),
                            textAlign = TextAlign.End
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
fun AIAdvisoryTab(
    aiState: AIAnalysisState,
    onAnalyzeTriggered: () -> Unit,
    amount: Double,
    isSenior: Boolean,
    withTds: Boolean,
    banks: List<BankDetails>
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = "AI Portfolio Planning Advisory",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Get a customized portfolio allocation, tax reduction strategies, and laddering schedules structured by the Gemini AI system based on your inputs.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onAnalyzeTriggered,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Custom Strategy Report", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Dynamic State UI
        when (aiState) {
            is AIAnalysisState.Idle -> {
                // Friendly Call-To-Action display
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Simulations run entirely offline first. Click 'Generate' above to generate personalized suggestions.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is AIAnalysisState.Loading -> {
                Card(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Analyzing dynamic rates and portfolios...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is AIAnalysisState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Done, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Gemini Analysis Report Result",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                            IconButton(onClick = onAnalyzeTriggered) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh report", modifier = Modifier.size(16.dp))
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                        // Render beautiful Rich Styled Text
                        Text(
                            text = parseMarkdown(aiState.report),
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Start,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            is AIAnalysisState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = aiState.message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Super lightweight markdown visual styling block.
 * Renders nested headers, clean bold styling, block quotes, and bullet items compiled safely into compose.
 */
fun parseMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = text.split("\n")
        lines.forEach { line ->
            when {
                line.startsWith("### ") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF673AB7))) {
                        append(line.substring(4) + "\n\n")
                    }
                }
                line.startsWith("#### ") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF009688))) {
                        append(line.substring(5) + "\n\n")
                    }
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF673AB7))) {
                        append(" • ")
                    }
                    val body = if (line.startsWith("- ")) line.substring(2) else line.substring(2)
                    parseInlineBold(body, this)
                    append("\n")
                }
                line.startsWith("---") -> {
                    withStyle(SpanStyle(color = Color.LightGray)) {
                        append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n")
                    }
                }
                else -> {
                    parseInlineBold(line, this)
                    append("\n")
                }
            }
        }
    }
}

/**
 * Parses double asterisks inline to produce real styled bold substrings.
 */
fun parseInlineBold(line: String, builder: AnnotatedString.Builder) {
    val parts = line.split("**")
    parts.forEachIndexed { index, part ->
        if (index % 2 == 1) {
            // Bold part
            builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                builder.append(part)
            }
        } else {
            // Normal part
            builder.append(part)
        }
    }
}
