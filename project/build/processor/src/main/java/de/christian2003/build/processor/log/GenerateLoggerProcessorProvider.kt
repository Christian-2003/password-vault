package de.christian2003.build.processor.log

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider


/**
 * Provider for the [GenerateLoggerProcessor].
 */
class GenerateLoggerProcessorProvider(): SymbolProcessorProvider {

    /**
     * Creates the symbol processor [GenerateLoggerProcessor].
     *
     * @param environment   Environment.
     * @return              Generated symbol processor.
     */
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
        val processor: SymbolProcessor = GenerateLoggerProcessor(
            codeGenerator = environment.codeGenerator,
            options = environment.options
        )

        return processor
    }

}
