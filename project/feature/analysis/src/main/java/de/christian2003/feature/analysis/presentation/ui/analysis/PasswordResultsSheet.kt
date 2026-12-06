package de.christian2003.feature.analysis.presentation.ui.analysis

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import de.christian2003.core.ui.composables.Headline
import de.christian2003.core.ui.composables.HelpCard
import de.christian2003.core.ui.composables.ListItemContainer
import de.christian2003.core.ui.composables.NavigationBarProtection
import de.christian2003.core.ui.composables.Shape
import de.christian2003.core.ui.theme.isDarkTheme
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.feature.analysis.R
import de.christian2003.feature.analysis.domain.entities.PasswordResult
import de.christian2003.feature.analysis.domain.entities.PasswordStrength
import de.christian2003.feature.analysis.domain.entities.SecurityCriteria
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.collections.forEach
import kotlin.uuid.Uuid


/**
 * List row displays a single password security result.
 *
 * @param passwordResults           List of password results.
 * @param filter                    Filter. Only password results of this strength are displayed.
 * @param title                     Title for the sheet.
 * @param isHelpCardVisible         Whether the help card is visible.
 * @param helpMessage               Message for the help card.
 * @param onQueryAccountDescriptor  Callback to query an account descriptor.
 * @param onQueryAccountIcon        Callback to query an account icon.
 * @param onGeneratePositiveColor   Callback to generate a positive color.
 * @param onNavigateToAccount       Callback to navigate to an account.
 * @param onDismissHelpCard         Callback to dismiss the help card.
 * @param onDismiss                 Callback to dismiss the sheet.
 */
@Composable
internal fun PasswordResultsSheet(
    passwordResults: Map<PasswordStrength, List<PasswordResult>>,
    filter: Set<PasswordStrength>,
    title: String,
    isHelpCardVisible: Boolean,
    helpMessage: String,
    onQueryAccountDescriptor: suspend (Uuid) -> AccountDescriptor?,
    onQueryAccountIcon: suspend (AccountDescriptor) -> Drawable?,
    onGeneratePositiveColor: (Color, Boolean) -> Color,
    onNavigateToAccount: (Uuid) -> Unit,
    onDismissHelpCard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope: CoroutineScope = rememberCoroutineScope()
    val defaultInsets = BottomSheetDefaults.windowInsets

    val invokeOnDismiss: () -> Unit = {
        coroutineScope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = false,
        dragHandle = null,
        contentWindowInsets = {
            WindowInsets(
                left = defaultInsets.getLeft(LocalDensity.current, LocalLayoutDirection.current),
                top = defaultInsets.getTop(LocalDensity.current),
                right = defaultInsets.getRight(LocalDensity.current, LocalLayoutDirection.current)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Scaffold(
            topBar = {
                TopBar(
                    title = title,
                    onDismiss = invokeOnDismiss
                )
            }
        ) { innerPadding ->
            val bottomPadding: Dp = innerPadding.calculateBottomPadding()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                        top = innerPadding.calculateTopPadding(),
                        end = innerPadding.calculateEndPadding(LocalLayoutDirection.current)
                    )
            ) {
                item {
                    AnimatedVisibility(isHelpCardVisible) {
                        HelpCard(
                            text = helpMessage,
                            onDismiss = onDismissHelpCard,
                            modifier = Modifier.padding(horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal))
                        )
                    }
                }
                passwordResults.forEach { passwordStrength, passwordResults ->
                    if (passwordStrength in filter) {
                        item {
                            Headline(
                                title = when (passwordStrength) {
                                    PasswordStrength.Weak -> stringResource(R.string.analysis_strength_weak)
                                    PasswordStrength.Medium -> stringResource(R.string.analysis_strength_medium)
                                    PasswordStrength.Strong -> stringResource(R.string.analysis_strength_strong)
                                    PasswordStrength.VeryStrong -> stringResource(R.string.analysis_strength_veryStrong)
                                }
                            )
                        }
                        itemsIndexed(passwordResults) { index, passwordResult ->
                            PasswordResultListRow(
                                passwordResult = passwordResult,
                                isFirst = index == 0,
                                isLast = index == passwordResults.size - 1,
                                onQueryAccountDescriptor = onQueryAccountDescriptor,
                                onQueryAccountIcon = onQueryAccountIcon,
                                onGeneratePositiveColor = onGeneratePositiveColor,
                                onNavigateToAccount = onNavigateToAccount
                            )
                        }
                    }
                }
                item {
                    Box(modifier = Modifier.height(bottomPadding))
                }
            }

            NavigationBarProtection(bottomPadding)
        }
    }
}


/**
 * List row displays a single password security result.
 *
 * @param passwordResult            Password result to display.
 * @param isFirst                   Whether this is the first item in the list.
 * @param isLast                    Whether this is the last item in the list.
 * @param onQueryAccountDescriptor  Callback to query an account descriptor.
 * @param onQueryAccountIcon        Callback to query an account icon.
 * @param onGeneratePositiveColor   Callback to generate a positive color.
 * @param onNavigateToAccount       Callback to navigate to an account.
 */
@Composable
private fun PasswordResultListRow(
    passwordResult: PasswordResult,
    isFirst: Boolean,
    isLast: Boolean,
    onQueryAccountDescriptor: suspend (Uuid) -> AccountDescriptor?,
    onQueryAccountIcon: suspend (AccountDescriptor) -> Drawable?,
    onGeneratePositiveColor: (Color, Boolean) -> Color,
    onNavigateToAccount: (Uuid) -> Unit
) {
    val accountDescriptor: AccountDescriptor? by produceState(null) {
        value = onQueryAccountDescriptor(passwordResult.accountId)
    }
    var expanded: Boolean by remember { mutableStateOf(false) }

    ListItemContainer(
        isFirst = isFirst,
        isLast = isLast
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expanded = !expanded
                    }
                    .padding(
                        horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal),
                        vertical  = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                    )
            ) {
                //Icon:
                if (accountDescriptor != null) {
                    val icon: Drawable? by produceState(null) {
                        value = onQueryAccountIcon(accountDescriptor!!)
                    }
                    if (icon == null) {
                        val firstChar: Char? = accountDescriptor!!.name.firstOrNull { !it.isWhitespace() }
                        Shape(
                            shape = MaterialShapes.Clover8Leaf,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
                        ) {
                            Text(
                                text = firstChar?.toString() ?: "",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    else {
                        Image(
                            painter = rememberDrawablePainter(icon),
                            contentDescription = "",
                            modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
                        )
                    }
                }

                //Account:
                Column(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                        .weight(1f)
                ) {
                    Text(
                        text = accountDescriptor?.name ?: "",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if ((accountDescriptor?.description ?: "").isNotEmpty()) {
                        Text(
                            text = accountDescriptor?.description ?: "",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                //Expanded:
                val animatedArrowRotation by animateFloatAsState(
                    targetValue = if (expanded) { 180F } else { 0F },
                    animationSpec = spring()
                )
                Icon(
                    painter = painterResource(de.christian2003.core.ui.R.drawable.ic_expand),
                    contentDescription = "",
                    modifier = Modifier.rotate(animatedArrowRotation)
                )
            }

            AnimatedVisibility(expanded) {
                PasswordResultWeaknesses(
                    weaknesses = passwordResult.weaknesses,
                    onFixIssuesClick = {
                        onNavigateToAccount(passwordResult.accountId)
                    },
                    onGeneratePositiveColor = onGeneratePositiveColor
                )
            }
        }
    }
}


/**
 * Displays a list of weaknesses (i.e. security criteria) for a password.
 *
 * @param weaknesses                List of weaknesses (i.e. security criteria) to display.
 * @param onFixIssuesClick          Callback invoked once the user clicks "Fix issues".
 * @param onGeneratePositiveColor   Callback to generate a positive color.
 */
@Composable
private fun PasswordResultWeaknesses(
    weaknesses: List<SecurityCriteria>,
    onFixIssuesClick: () -> Unit,
    onGeneratePositiveColor: (Color, Boolean) -> Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (weaknesses.isEmpty()) {
            PasswordResultWeaknessesSecurityCriteria(
                securityCriteria = null,
                onGeneratePositiveColor = onGeneratePositiveColor
            )
        }
        else {
            weaknesses.forEach { weakness ->
                PasswordResultWeaknessesSecurityCriteria(
                    securityCriteria = weakness,
                    onGeneratePositiveColor = onGeneratePositiveColor
                )
            }
            TextButton(
                onClick = onFixIssuesClick
            ) {
                Text(stringResource(R.string.analysis_weakness_fixIssues))
            }
        }
    }
}


/**
 * Displays a single security criteria for a password.
 *
 * @param securityCriteria          Security criteria to display.
 * @param onGeneratePositiveColor   Callback to generate a positive color.
 */
@Composable
private fun PasswordResultWeaknessesSecurityCriteria(
    securityCriteria: SecurityCriteria?,
    onGeneratePositiveColor: (Color, Boolean) -> Color
) {
    val tintColor: Color = if (securityCriteria == null) {
        onGeneratePositiveColor(MaterialTheme.colorScheme.error, MaterialTheme.isDarkTheme())
    } else {
        MaterialTheme.colorScheme.error
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal) * 2 + dimensionResource(de.christian2003.core.ui.R.dimen.image_m),
                end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal),
                bottom = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
            )
    ) {
        Icon(
            painter = when (securityCriteria) {
                SecurityCriteria.Length -> painterResource(R.drawable.ic_length)
                SecurityCriteria.CharacterVariety -> painterResource(de.christian2003.core.ui.R.drawable.ic_text)
                SecurityCriteria.Entropy -> painterResource(R.drawable.ic_entropy)
                SecurityCriteria.PatternsAndSubstitutions -> painterResource(R.drawable.ic_patterns)
                SecurityCriteria.DictionaryWords -> painterResource(R.drawable.ic_dictionary)
                SecurityCriteria.CommonPassword -> painterResource(de.christian2003.core.ui.R.drawable.ic_copy)
                SecurityCriteria.Reuse -> painterResource(de.christian2003.core.ui.R.drawable.ic_reuse)
                null -> painterResource(R.drawable.ic_happy)
            },
            contentDescription = "",
            tint = tintColor,
            modifier = Modifier
                .padding(
                    end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal) / 2
                )
                .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_xs))
        )
        Text(
            text = when (securityCriteria) {
                SecurityCriteria.Length -> stringResource(R.string.analysis_weakness_length)
                SecurityCriteria.CharacterVariety -> stringResource(R.string.analysis_weakness_characterVariety)
                SecurityCriteria.Entropy -> stringResource(R.string.analysis_weakness_entropy)
                SecurityCriteria.PatternsAndSubstitutions -> stringResource(R.string.analysis_weakness_patterns)
                SecurityCriteria.DictionaryWords -> stringResource(R.string.analysis_weakness_dictionaryWords)
                SecurityCriteria.CommonPassword -> stringResource(R.string.analysis_weakness_commonPasswords)
                SecurityCriteria.Reuse -> stringResource(R.string.analysis_weakness_reuse)
                null -> stringResource(R.string.analysis_weakness_none)
            },
            style = MaterialTheme.typography.labelMedium,
            color = tintColor
        )
    }
}


/**
 * Top bar for the sheet.
 *
 * @param title     Title for the sheet.
 * @param onDismiss Callback to dismiss the sheet.
 */
@Composable
private fun TopBar(
    title: String,
    onDismiss: () -> Unit
) {
    TopAppBar(
        title = {
            Text(title)
        },
        navigationIcon = {
            IconButton(
                onClick = onDismiss
            ) {
                Icon(
                    painter = painterResource(de.christian2003.core.ui.R.drawable.ic_cancel),
                    contentDescription = ""
                )
            }
        }
    )
}
