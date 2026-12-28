package app.dinle.ui.now

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.dinle.R
import app.dinle.ui.common.ThinBar
import app.dinle.ui.common.screenMargin
import app.dinle.ui.theme.TABULAR_NUMS

/** Today's minutes against the goal, on one line with a bar. One button: a tap changes the goal. The streak is the Journal's. */
@Composable
fun GoalLine(goal: GoalState, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val description = pluralStringResource(R.plurals.cd_goal_ring, goal.goalMinutes, goal.todayMinutes, goal.goalMinutes)
    val met = stringResource(R.string.now_goal_met)
    Column(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = description
                if (goal.goalMet) stateDescription = met
            }
            .clickable(onClickLabel = stringResource(R.string.goal_edit), role = Role.Button, onClick = onEdit)
            .heightIn(min = 56.dp)
            .padding(horizontal = screenMargin(), vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Two lines when the words are too long for one, never a cut one.
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.now_today), style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (goal.goalMet) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = colors.primary, modifier = Modifier.padding(end = 4.dp).size(20.dp))
                }
                Text(
                    stringResource(R.string.now_goal_progress, goal.todayMinutes, goal.goalMinutes),
                    style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = TABULAR_NUMS),
                    color = colors.onSurfaceVariant,
                )
            }
        }
        ThinBar(goal.progress, 6.dp, colors.primary, colors.surfaceContainerHighest)
    }
}
