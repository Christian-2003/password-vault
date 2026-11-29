package de.christian2003.feature.analysis.infrastructure.securityresult

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.feature.analysis.domain.entities.SecurityResultOverview
import de.christian2003.feature.analysis.domain.repositories.SecurityResultRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Repository for security results.
 * This implementation uses "data" shared preferences to store the latest overview results.
 *
 * @param context   Application context.
 */
@Singleton
internal class SharedPreferencesSecurityResultRepository @Inject constructor(
    @ApplicationContext context: Context
): SecurityResultRepository {

    /**
     * Shared preferences used to store the security result overview.
     */
    private val preferences = context.getSharedPreferences("data", Context.MODE_PRIVATE)

    /**
     * Max number of latest results to keep remembered.
     */
    private val maxNumberOfResults: Int = 64

    /**
     * Flow emitting the latest security result overview. The value may be null if no result is available.
     */
    private val latestOverviewCache: MutableStateFlow<SecurityResultOverview?> = MutableStateFlow<SecurityResultOverview?>(null)
    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)



    /**
     * Adds the specified security result overview to the repository.
     *
     * @param overview  Overview to add.
     */
    override fun addSecurityResultOverview(overview: SecurityResultOverview) {
        val minResult: Int = preferences.getInt("sr_min", -1)
        val maxResult: Int = preferences.getInt("sr_max", -1)
        val resultAsString: String = securityResultOverviewToString(overview)

        if (minResult == -1 || maxResult == -1) {
            //No results available so far:
            preferences.edit {
                putString("sr_result_0", resultAsString)
                putInt("sr_min", 0)
                putInt("sr_max", 0)
            }
        }
        else {
            //Results available:
            val newMax: Int = maxResult + 1

            if (maxResult - minResult < maxNumberOfResults) {
                //Max number of results not reached yet:
                preferences.edit {
                    putString("sr_result_$newMax", resultAsString)
                    putInt("sr_max", newMax)
                }
            }
            else {
                //Max number of results reached:
                val newMin: Int = minResult + 1
                preferences.edit {
                    putString("sr_result_$newMax", resultAsString)
                    putInt("sr_max", newMax)
                    putInt("sr_min", newMin)
                    remove("sr_result_$minResult")
                }
            }
            latestOverviewCache.value = overview
        }
    }


    /**
     * Gets the latest security result overview. May be null if no overview is available.
     *
     * @return  Latest security result overview or null if unavailable.
     */
    override fun getLatestSecurityResultOverview(): Flow<SecurityResultOverview?> {
        val maxResult: Int = preferences.getInt("sr_max", -1)

        coroutineScope.launch {
            //Try to use cache to determine result:
            val currentValueInFlow: SecurityResultOverview? = latestOverviewCache.value

            //No item in flow:
            if (maxResult != -1 && currentValueInFlow == null) {
                val resultString: String? = preferences.getString("sr_result_$maxResult", null)
                if (resultString != null) {
                    val parts: List<String> = resultString.split(',')
                    if (parts.isNotEmpty()) {
                        val timestampString: String? = parts.getOrNull(0)
                        val weakPasswordCountString: String? = parts.getOrNull(1)
                        val reusedPasswordCountString: String? = parts.getOrNull(2)
                        val analyzedAccountsCountString: String? = parts.getOrNull(3)

                        val timestampEpochSecond: Long = timestampString?.toLongOrNull() ?: 0

                        val timestamp: LocalDateTime = LocalDateTime.ofEpochSecond(timestampEpochSecond, 0, ZoneOffset.UTC)
                        val weakPasswordCount = weakPasswordCountString?.toIntOrNull() ?: -1
                        val reusedPasswordCount = reusedPasswordCountString?.toIntOrNull() ?: -1
                        val analyzedAccountsCount = analyzedAccountsCountString?.toIntOrNull() ?: -1

                        val overview = SecurityResultOverview(
                            timestamp = timestamp,
                            weakPasswordCount = weakPasswordCount,
                            reusedPasswordCount = reusedPasswordCount,
                            analyzedAccountsCount = analyzedAccountsCount
                        )

                        latestOverviewCache.value = overview
                        Log.d("Plugin", "Emit first value")
                    }
                }
            }
        }

        return latestOverviewCache.asStateFlow()
    }


    /**
     * Clears the stored security result overviews.
     */
    override fun clear() {
        val minResult: Int = preferences.getInt("sr_min", -1)
        val maxResult: Int = preferences.getInt("sr_max", -1)

        if (minResult != -1 && maxResult != -1) {
            latestOverviewCache.value = null
            preferences.edit {
                remove("sr_min")
                remove("sr_max")
                for (i: Int in minResult..maxResult) {
                    remove("sr_result_$i")
                }
            }
        }
    }


    /**
     * Converts the provided overview to a string that can be stored.
     *
     * @param overview  Overview to convert.
     * @return          Converted overview.
     */
    private fun securityResultOverviewToString(overview: SecurityResultOverview): String {
        val epochSeconds: Long = overview.timestamp.toEpochSecond(ZoneOffset.UTC)

        val builder = StringBuilder()
        builder.append(epochSeconds)
        builder.append(',')
        builder.append(overview.weakPasswordCount)
        builder.append(',')
        builder.append(overview.reusedPasswordCount)
        builder.append(',')
        builder.append(overview.analyzedAccountsCount)

        return builder.toString()
    }

}
