package com.playerstream.app.ui.screens

import com.playerstream.app.ui.components.LocalCompact
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.playerstream.app.MainViewModel
import com.playerstream.app.R
import com.playerstream.app.UiState
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.settings.LanguageManager
import com.playerstream.app.ui.components.AppIcon
import com.playerstream.app.ui.theme.PsColors

@Composable
fun SettingsScreen(
    state: UiState,
    onLanguage: (String) -> Unit,
    onSplitLeft: (StreamApp) -> Unit,
    onSplitRight: (StreamApp) -> Unit,
    onSpeed: (Int) -> Unit,
    onHomeAddress: (String) -> Unit = {},
    onWorkAddress: (String) -> Unit = {},
) {
    val compact = LocalCompact.current
    ScreenFrame(state, leading = { ScreenTitle(R.string.nav_settings) }) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 16.dp)) {
            SettingCard(stringResource(R.string.settings_language)) {
                Segmented(
                    options = listOf(LanguageManager.EN to stringResource(R.string.lang_en), LanguageManager.MS to stringResource(R.string.lang_ms)),
                    selected = state.language,
                    onSelect = onLanguage,
                )
            }
            SettingCard(stringResource(R.string.settings_split_default)) {
                if (compact) {
                    // Phone: one line per side so all six icons fit.
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SidePicker(stringResource(R.string.split_left), state.splitLeft, onSplitLeft)
                        SidePicker(stringResource(R.string.split_right), state.splitRight, onSplitRight)
                    }
                    return@SettingCard
                }
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
                ) {
                    Text(stringResource(R.string.split_left), style = MaterialTheme.typography.bodyMedium, color = PsColors.Muted)
                    IconPicker(state.splitLeft, onSplitLeft)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.split_right), style = MaterialTheme.typography.bodyMedium, color = PsColors.Muted)
                    IconPicker(state.splitRight, onSplitRight)
                }
            }
            SettingCard(stringResource(R.string.settings_speed)) {
                Segmented(
                    options = MainViewModel.SPEED_OPTIONS.map { it to stringResource(R.string.speed_value, it) },
                    selected = state.speedThresholdKmh,
                    onSelect = onSpeed,
                )
            }
            SettingCard(stringResource(R.string.settings_car_home)) {
                AddressField(state.homeAddress, stringResource(R.string.settings_car_home_hint), onHomeAddress)
            }
            SettingCard(stringResource(R.string.settings_car_work)) {
                AddressField(state.workAddress, stringResource(R.string.settings_car_work_hint), onWorkAddress)
            }
        }
    }
}

@Composable
private fun SidePicker(label: String, selected: StreamApp, onPick: (StreamApp) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PsColors.Muted, maxLines = 1, modifier = Modifier.width(72.dp))
        IconPicker(selected, onPick)
    }
}

@Composable
private fun SettingCard(title: String, control: @Composable () -> Unit) {
    val shape = RoundedCornerShape(if (LocalCompact.current) 18.dp else 22.dp)
    if (LocalCompact.current) {
        // Phone: title above the control, so the control gets the full card width.
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(PsColors.Panel)
                .border(1.dp, PsColors.Line, shape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            control()
        }
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(shape)
            .background(PsColors.Panel)
            .border(1.dp, PsColors.Line, shape)
            .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        control()
    }
}

@Composable
private fun AddressField(value: String, hint: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(hint, color = PsColors.Muted) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.White,
            unfocusedBorderColor = PsColors.Line,
            cursorColor = Color.White,
            focusedTextColor = PsColors.Text,
            unfocusedTextColor = PsColors.Text,
            focusedContainerColor = PsColors.Panel2,
            unfocusedContainerColor = PsColors.Panel2,
        ),
        modifier = if (LocalCompact.current) Modifier.fillMaxWidth() else Modifier.width(560.dp),
    )
}

@Composable
private fun <T> Segmented(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    val compact = LocalCompact.current
    val outer = RoundedCornerShape(if (compact) 14.dp else 18.dp)
    Row(
        Modifier.clip(outer).background(PsColors.Panel2).border(1.dp, PsColors.Line, outer).padding(if (compact) 3.dp else 5.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val on = value == selected
            Box(
                Modifier
                    .height(if (compact) 38.dp else 52.dp)
                    .clip(RoundedCornerShape(if (compact) 11.dp else 14.dp))
                    .then(if (on) Modifier.background(Color.White) else Modifier)
                    .clickable(role = Role.RadioButton) { onSelect(value) }
                    .semantics { this.selected = on }
                    .padding(horizontal = if (compact) 14.dp else 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    maxLines = 1,
                    style = (if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge).copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (on) PsColors.Bg else PsColors.Muted,
                )
            }
        }
    }
}

@Composable
private fun IconPicker(selected: StreamApp, onPick: (StreamApp) -> Unit) {
    val compact = LocalCompact.current
    Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
        StreamApp.entries.forEach { app ->
            val shape = RoundedCornerShape(if (compact) 11.dp else 14.dp)
            val name = stringResource(app.label)
            Box(
                Modifier
                    .size(if (compact) 42.dp else 56.dp)
                    .clip(shape)
                    .then(if (app == selected) Modifier.border(2.dp, Color.White, shape) else Modifier)
                    .clickable(role = Role.RadioButton) { onPick(app) }
                    .semantics { this.selected = app == selected; contentDescription = name },
                contentAlignment = Alignment.Center,
            ) { AppIcon(app, size = if (compact) 32.dp else 42.dp) }
        }
    }
}
