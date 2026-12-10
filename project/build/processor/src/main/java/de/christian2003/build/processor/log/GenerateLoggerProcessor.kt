package de.christian2003.build.processor.log

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.validate


/**
 * Symbol processor that generates "LogMetadata" objects for all classes annotated with
 * [GenerateLogger].
 *
 * @param codeGenerator Code generator.
 * @param options       Options.
 */
class GenerateLoggerProcessor(
    private val codeGenerator: CodeGenerator,
    private val options: Map<String, String>
): SymbolProcessor {

    /**
     * Set of qualified names that were already processed.
     */
    private val processed: MutableSet<String> = mutableSetOf()


    /**
     * Called by Kotlin Symbol Processing to run the processing task.
     *
     * @param resolver  Provides [SymbolProcessor] with access to compiler details such as Symbols.
     * @return          A list of deferred symbols that the processor can't process. Only symbols
     *                  that can't be processed at this round should be returned. Symbols in
     *                  compiled code (libraries) are always valid and are ignored if returned in
     *                  the deferral list.
     */
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val module: String? = options["module.name"]?.drop(1) //Drops the ':' at the start of a module name (e.g. turns ":core:security" to "core:security")
        if (module == null) {
            error("Missing KSP option: module.name")
        }

        val symbols: Sequence<KSAnnotated> = resolver.getSymbolsWithAnnotation(GenerateLogger::class.qualifiedName!!)

        val deferredSymbols: List<KSAnnotated> = symbols
            .filterNot { it.validate() }
            .toList()

        symbols
            .filter { it.validate() }
            .filterIsInstance<KSClassDeclaration>()
            .forEach { declaration ->
                val qualifiedName: String? = declaration.qualifiedName?.asString()
                if (qualifiedName == null || !processed.add(qualifiedName)) {
                    return@forEach
                }


                val packageName: String = declaration.packageName.asString()
                val className: String = declaration.simpleName.asString()

                val fileName = "${className}_LogMetadata"

                val generatedCode = """
                    package ${packageName}
                    
                    internal object ${fileName} {
                        const val MODULE = "${module.escapeKotlinString()}"
                        const val CLASS_NAME = "${className.escapeKotlinString()}"
                        const val TAG = "${ '$' }MODULE.${ '$' }CLASS_NAME"
                    }
                """.trimIndent()

                val containingFile: KSFile? = declaration.containingFile
                if (containingFile == null) {
                    return@forEach
                }

                codeGenerator.createNewFile(
                    dependencies = Dependencies(
                        aggregating = false,
                        containingFile
                    ),
                    packageName = packageName,
                    fileName = fileName
                ).bufferedWriter().use { write ->
                    write.write(generatedCode)
                }
            }

        return deferredSymbols
    }


    /**
     * Extension function escapes a kotlin string.
     */
    private fun String.escapeKotlinString(): String {
        return replace("\\", "\\\\").replace("\"", "\\\"")
    }

}
