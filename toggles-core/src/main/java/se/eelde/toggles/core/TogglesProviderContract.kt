package se.eelde.toggles.core

import android.net.Uri

@Suppress("TooManyFunctions")
public object TogglesProviderContract {
    private const val TOGGLES_AUTHORITY = "se.eelde.toggles.configprovider"
    private const val TOGGLES_API_VERSION_QUERY_PARAM = "API_VERSION"
    private const val TOGGLES_API_VERSION = 1

    private val configurationUri: Uri = Uri.parse("content://$TOGGLES_AUTHORITY/configuration")

    private val configurationValueUri: Uri =
        Uri.parse("content://$TOGGLES_AUTHORITY/currentConfiguration")
    private val predefinedConfigurationvalueUri: Uri =
        Uri.parse("content://$TOGGLES_AUTHORITY/predefinedConfigurationValue")
    private val baseScopeUri: Uri =
        Uri.parse("content://$TOGGLES_AUTHORITY/scope")
    private val allConfigurationValuesUri: Uri =
        Uri.parse("content://$TOGGLES_AUTHORITY/configurationValues")

    @JvmStatic
    public fun toggleUri(id: Long): Uri = configurationValueUri
        .buildUpon()
        .appendPath(id.toString())
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun toggleUri(key: String): Uri = configurationValueUri
        .buildUpon()
        .appendPath(key)
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun toggleUri(): Uri = configurationValueUri
        .buildUpon()
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun toggleValueUri(): Uri = predefinedConfigurationvalueUri
        .buildUpon()
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun configurationUri(): Uri = configurationUri
        .buildUpon()
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun configurationUri(key: String): Uri = configurationUri
        .buildUpon()
        .appendPath(key)
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun configurationUri(id: Long): Uri = configurationUri
        .buildUpon()
        .appendPath(id.toString())
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun configurationValueUri(key: String): Uri = configurationUri
        .buildUpon()
        .appendPath(key)
        .appendPath("values")
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun configurationValueUri(id: Long): Uri = configurationUri
        .buildUpon()
        .appendPath(id.toString())
        .appendPath("values")
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun configurationValuesUri(): Uri = allConfigurationValuesUri
        .buildUpon()
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()

    @JvmStatic
    public fun scopeUri(): Uri = baseScopeUri
        .buildUpon()
        .appendQueryParameter(TOGGLES_API_VERSION_QUERY_PARAM, TOGGLES_API_VERSION.toString())
        .build()
}
