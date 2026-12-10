package de.christian2003.build.processor.log

/**
 * During the build process, metadata objects are automatically generated for all classes annotated
 * with '@GenerateLogger'. These metadata objects contain readable info required by logging, such as
 * the fully readable class name. Reflection- or type-based access to this information is not
 * possible, because R8 obfuscates such information during build.
 *
 * TLDR: All classes using the logging system need to be annotated with '@GenerateLogger'.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class GenerateLogger
