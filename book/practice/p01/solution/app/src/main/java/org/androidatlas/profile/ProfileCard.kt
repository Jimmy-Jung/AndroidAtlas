// JunyoungJung · 2026-12-17
package org.androidatlas.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ProfileCard(profile: Profile, onSwitch: () -> Unit) {
    Surface(
        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Identity(profile)
            Details(profile)
            CheerButton(profile.name)
            TextButton(onClick = onSwitch, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.next_profile))
            }
        }
    }
}

@Composable
fun Identity(profile: Profile) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.landscape),
            contentDescription = null,
            modifier = Modifier.size(64.dp).clip(CircleShape)
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = profile.name,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(profile.role, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun Details(profile: Profile) {
    Text(profile.bio, style = MaterialTheme.typography.bodyLarge)
    profile.email?.let { email ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.contact),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge
            )
            Text(email, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun CheerButton(name: String) {
    var count by rememberSaveable(name) { mutableIntStateOf(0) }
    Button(
        onClick = { count++ },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) {
        Text(stringResource(R.string.cheer, count))
    }
}
