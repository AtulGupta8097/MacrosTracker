package app.macrivo.nutrition.presentation.usersetup.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.macrivo.nutrition.domain.model.ActivityLevel
import app.macrivo.nutrition.presentation.ui.theme.spacing
import app.macrivo.nutrition.presentation.usersetup.component.OptionButton

@Composable
fun ActivityLevelScreen(
    selectedActivityLevel: ActivityLevel?,
    onActivityLevelSelected: (ActivityLevel) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(MaterialTheme.spacing.md)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.md))

            Text(
                text = "How Active are you?",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Text(
                text = "Help us personalize your experience",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.padding(MaterialTheme.spacing.sm,
                    top = MaterialTheme.spacing.md, bottom = MaterialTheme.spacing.xxl)
            )


            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                OptionButton(
                    text = ActivityLevel.SEDENTARY.label,
                    description = ActivityLevel.SEDENTARY.description,
                    icon = Icons.Filled.Chair,
                    selected = selectedActivityLevel == ActivityLevel.SEDENTARY,
                    onClick = { onActivityLevelSelected(ActivityLevel.SEDENTARY) }
                )
                OptionButton(
                    text = ActivityLevel.LIGHT.label,
                    description = ActivityLevel.LIGHT.description,
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    selected = selectedActivityLevel == ActivityLevel.LIGHT,
                    onClick = { onActivityLevelSelected(ActivityLevel.LIGHT) }
                )
                OptionButton(
                    text = ActivityLevel.MODERATE.label,
                    description = ActivityLevel.MODERATE.description,
                    icon = Icons.Filled.FitnessCenter,
                    selected = selectedActivityLevel == ActivityLevel.MODERATE,
                    onClick = { onActivityLevelSelected(ActivityLevel.MODERATE) }
                )
                OptionButton(
                    text = ActivityLevel.ACTIVE.label,
                    description = ActivityLevel.ACTIVE.description,
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    selected = selectedActivityLevel == ActivityLevel.ACTIVE,
                    onClick = { onActivityLevelSelected(ActivityLevel.ACTIVE) }
                )
                OptionButton(
                    text = ActivityLevel.VERY_ACTIVE.label,
                    description = ActivityLevel.VERY_ACTIVE.description,
                    icon = Icons.Filled.Whatshot,
                    selected = selectedActivityLevel == ActivityLevel.VERY_ACTIVE,
                    onClick = { onActivityLevelSelected(ActivityLevel.VERY_ACTIVE) }
                )

            }
        }
    }
}