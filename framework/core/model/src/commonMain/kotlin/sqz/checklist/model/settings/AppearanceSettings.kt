package sqz.checklist.model.settings

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/** Theme order matches the stable settings button indices. */
@Serializable(with = AppThemeSerializer::class)
enum class AppTheme {
    Light,
    Dark,
    FollowSystem,
    Reverse,
}

/** Settings that control application appearance. */
@Serializable
data class AppearanceSettings(
    val theme: AppTheme = AppTheme.FollowSystem,
    /** True only after a user explicitly selects a mode, including the current default. */
    val themeExplicitlySet: Boolean = false,
)

/** Old palette names did not express a light/dark preference. */
internal object AppThemeSerializer : KSerializer<AppTheme> {
    override val descriptor = PrimitiveSerialDescriptor("AppTheme", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: AppTheme) = encoder.encodeString(value.name)

    override fun deserialize(decoder: Decoder): AppTheme = when (val value = decoder.decodeString()) {
        "Pastel", "Colorful" -> AppTheme.FollowSystem
        else -> AppTheme.entries.firstOrNull { it.name == value }
            ?: throw SerializationException("Unknown app theme: $value")
    }
}
