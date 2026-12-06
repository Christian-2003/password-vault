package de.christian2003.core.common.infrastructure.log

import de.christian2003.core.common.domain.entities.LogEntry
import de.christian2003.core.common.domain.services.LogWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ChannelResult
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Dispatcher for log entries.
 *
 * @param writers   List of writers used for logging.
 * @param scope     Coroutine scope (application scoped) used to perform asynchronous logging.
 */
@Singleton
internal class LogDispatcher @Inject constructor(
    private val writers: Set<@JvmSuppressWildcards LogWriter>,
    scope: CoroutineScope
) {

    /**
     * Queued log entries that should be written to the log.
     */
    private val queue: Channel<LogEntry> = Channel(256)


    /**
     * Initializes the dispatcher.
     */
    init {
        scope.launch(Dispatchers.IO) {
            for (entry: LogEntry in queue) {
                writers.forEach { writer ->
                    try {
                        writer.write(entry)
                    }
                    catch (_: Exception) {
                        //Since there is an issue with the logging, there is not much we can do.
                        //Let's just hope this never happens :)
                    }
                }
            }
        }
    }


    /**
     * Dispatches a new entry to log.
     *
     * @param entry Log entry to dispatch.
     */
    fun dispatch(entry: LogEntry) {
        val result: ChannelResult<Unit> = queue.trySend(entry)
        //TODO: Implement a strategy in case the queue is full...
    }

}
