package com.soloprono.auratv.core.ai

/**
 * Optional Phase-5 BYOK (Bring Your Own Key) AI contract.
 *
 * Pricing & Architecture Policy:
 * - All core Aura TV Hub features (Launcher, Ambient Wall, Lo-Fi Lounge, Local Media Hub)
 *   are 100% free and ad-free forever and NEVER depend on AI or billing.
 * - Future optional AI add-ons (custom 4K wallpaper prompt, smart lounge preset tuning,
 *   local subtitle translation) start with BYOK (key paired via phone QR code and stored
 *   encrypted strictly on-device) with zero Google Play Billing code.
 */
enum class ByokProvider(val id: String, val displayName: String, val defaultEndpoint: String) {
    GEMINI("gemini", "Google Gemini", "https://generativelanguage.googleapis.com/"),
    OPENAI("openai", "OpenAI", "https://api.openai.com/v1/"),
    OPENROUTER("openrouter", "OpenRouter", "https://openrouter.ai/api/v1/")
}

enum class AiFeatureCapability {
    AMBIENT_WALLPAPER_PROMPT,
    LOUNGE_MOOD_MIX_PRESET,
    MEDIA_SUBTITLE_TRANSLATION
}

data class ByokConfiguration(
    val provider: ByokProvider,
    val isConfigured: Boolean,
    val modelId: String = ""
)

interface ByokKeyStore {
    fun saveApiKey(provider: ByokProvider, apiKey: String)
    fun readApiKey(provider: ByokProvider): String?
    fun clearApiKey(provider: ByokProvider)
    fun getConfiguration(provider: ByokProvider): ByokConfiguration
}

interface OptionalAiClient {
    val supportedCapabilities: Set<AiFeatureCapability>
    fun isReady(provider: ByokProvider): Boolean
}

/**
 * Default dormant implementation used while Aura TV ships 100% free without AI calls.
 */
object DisabledAiClient : OptionalAiClient {
    override val supportedCapabilities: Set<AiFeatureCapability> = emptySet()
    override fun isReady(provider: ByokProvider): Boolean = false
}
