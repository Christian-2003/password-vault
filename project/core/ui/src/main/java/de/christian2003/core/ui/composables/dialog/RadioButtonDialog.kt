package de.christian2003.core.ui.composables.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import de.christian2003.core.ui.R


/**
 * Displays a dialog in which an option can be selected through radio buttons.
 *
 * @param selectedOption    Index of the option currently selected.
 * @param options           List of options to display.
 * @param title             Title for the dialog.
 * @param onOptionSelected  Callback when an option is selected.
 * @param onDismiss         Callback to dismiss the dialog.
 * @param text              Option info text displayed below the title.
 */
@Composable
fun RadioButtonDialog(
    selectedOption: Int,
    options: List<String>,
    title: String,
    onOptionSelected: (option: Int) -> Unit,
    onDismiss: () -> Unit,
    text: String? = null
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        vertical = 24.dp
                    )
            ) {
                //Title:
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                //Text:
                if (text != null) {
                    Text(
                        text = text,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(
                            horizontal = 24.dp,
                            vertical = dimensionResource(R.dimen.padding_vertical)
                        )
                    )
                }

                //Radio buttons:
                options.forEachIndexed { index, option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onOptionSelected(index)
                            }
                            .padding(
                                start = 12.dp,
                                top = dimensionResource(R.dimen.padding_vertical) / 2,
                                end = 24.dp,
                                bottom = dimensionResource(R.dimen.padding_vertical) / 2
                            )
                    ) {
                        RadioButton(
                            selected = index == selectedOption,
                            onClick = {
                                onOptionSelected(index)
                            },
                            modifier = Modifier.padding(end = dimensionResource(R.dimen.padding_horizontal))
                        )
                        Text(
                            text = option,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                //Dismiss button:
                TextButton(
                    onClick = {
                        onDismiss()
                    },
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .align(Alignment.End)
                ) {
                    Text(stringResource(R.string.button_dismiss))
                }
            }
        }
    }
}
