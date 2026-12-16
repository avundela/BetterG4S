package uk.anishvundela.betterg4s.core.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.google.crypto.tink.subtle.Base64
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class TokenStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val aead: Lazy<Aead>
) {
    private val key = stringPreferencesKey("refresh_token")
    private val ad = "refresh_token".toByteArray()

    suspend fun saveRefreshToken(token: String) = withContext(Dispatchers.IO) {
        val ct = aead.value.encrypt(token.toByteArray(), ad)
        dataStore.edit { it[key] = Base64.encodeToString(ct, Base64.NO_WRAP) }
    }

    suspend fun refreshToken(): String? = withContext(Dispatchers.IO) {
        val b64 = dataStore.data.first()[key] ?: return@withContext null
        runCatching {
            String(aead.value.decrypt(
                Base64.decode(b64, Base64.NO_WRAP), ad)
            )
        }.getOrNull()
    }

    suspend fun clear() = dataStore.edit { it.remove(key) }.let {  }
}

@Provides
@Singleton
fun aead(@ApplicationContext ctx: Context): Aead =
    AndroidKeysetManager.Builder()
        .withSharedPref(ctx, "tink_keyset", "tink_prefs")
        .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
        .withMasterKeyUri("android-keystore://tink_master_key")
        .build().keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)