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
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Identity(profile)
            Details(profile)
            TextButton(onClick = onSwitch, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.next_profile))
            }
        }
    }
}

@Composable
fun Identity(profile: Profile) {
    Text(profile.name)
}

@Composable
fun Details(profile: Profile) {
    Text(profile.bio)
}
