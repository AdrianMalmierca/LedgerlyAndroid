package adrian.malmierca.ledgerlyandroid.presentation.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.dimensionResource
import adrian.malmierca.ledgerlyandroid.R

fun Modifier.ledgerlyCard(): Modifier = composed {
    this
        .shadow(
            elevation = dimensionResource(R.dimen.padding_small),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium))
        )
        .border(
            width = dimensionResource(R.dimen.border_width),
            color = MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium))
        )
}