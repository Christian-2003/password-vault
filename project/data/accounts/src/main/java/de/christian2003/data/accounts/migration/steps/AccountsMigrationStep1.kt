package de.christian2003.data.accounts.migration.steps

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.abstraction.MigrationStep
import de.christian2003.core.common.domain.exceptions.MigrationException
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.data.accounts.domain.entities.Account
import de.christian2003.data.accounts.domain.entities.Detail
import de.christian2003.data.accounts.domain.entities.DetailType
import de.christian2003.data.accounts.domain.entities.Tag
import de.christian2003.data.accounts.domain.repositories.AccountRepository
import de.christian2003.data.accounts.domain.repositories.TagRepository
import de.christian2003.data.accounts.migration.dto.AccountsMigrationStep1DetailDto
import de.christian2003.data.accounts.migration.dto.AccountsMigrationStep1EntryDto
import de.christian2003.data.accounts.migration.mapper.AccountsMigrationStep1DetailMapper
import de.christian2003.data.accounts.migration.mapper.AccountsMigrationStep1EntryMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import org.apache.commons.csv.CSVRecord
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.StringReader
import java.security.Key
import java.security.KeyStore
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import kotlin.uuid.Uuid
import kotlin.uuid.toKotlinUuid


/**
 * Migration code to migrate account data to version 1.
 *
 * @param context           Application context.
 * @param tagRepository     Repository to access tags.
 * @param accountRepository Repository to access accounts.
 * @param detailMapper      Mapper for details.
 * @param entryMapper       Mapper for entries / accounts.
 * @param loggerFactory     Factory to create a logger.
 */
@GenerateLogger
internal class AccountsMigrationStep1 @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val tagRepository: TagRepository,
    private val accountRepository: AccountRepository,
    private val detailMapper: AccountsMigrationStep1DetailMapper,
    private val entryMapper: AccountsMigrationStep1EntryMapper,
    loggerFactory: LoggerFactory
): MigrationStep {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(AccountsMigrationStep1_LogMetadata.TAG)


    /**
     * Custom CSV format which matches the CSV (de)serialization algorithm used in Password Vault
     * prior to v3.8.0.
     *
     * Quotes were escaped with a backslash (i.e. '\"'). According to official CSV
     * specification, quotes are escaped with embedded double quotes (i.,e. '""'). However, prior to
     * v3.8.0, backslashes were used to escape quotes. Therefore, we need to use them here as well.
     */
    val csvFormat: CSVFormat = CSVFormat.DEFAULT.builder()
        .setEscape('\\')
        .get()


    /**
     * Migrates data from a version to a newer version.
     * Whatever this function does must be IDEMPOTENT! If migration fails, this function may be
     * called multiple times.
     *
     * @throws MigrationException   The migration failed.
     */
    override suspend fun migrate() = withContext(Dispatchers.IO) {
        val key: Key? = getEncryptionKey()
        if (key == null) {
            //Key is NOT part of the key store. This indicates that there is no data to migrate:
            logger.info("Do not migrate :data:accounts to 1 because there is no data.")
            return@withContext
        }

        val oldPreferences: SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

        //Migrate tags:
        val tagsMigratedSuccessfully: Boolean = migrateTags(oldPreferences)

        //Migrate accounts:
        val accountsMigratedSuccessfully: Boolean = migrateAccounts(key)

        //Delete old secret key that was used prior to v3.8.0:
        var cleanupSuccessful = true
        if (tagsMigratedSuccessfully && accountsMigratedSuccessfully) {
            try {
                val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore")
                keyStore.load(null)
                keyStore.deleteEntry("secret_key")
            }
            catch (e: Exception) {
                logger.warning("Cannot delete deprecated SECRET KEY: ${e.message ?: "Unknown exception"}")
                cleanupSuccessful = false
            }
        }

        if (!tagsMigratedSuccessfully || !accountsMigratedSuccessfully || !cleanupSuccessful) {
            throw MigrationException("Migration of tags and accounts failed.")
        }
    }


    /**
     * Reads the tags CSV from 'settings' [SharedPreferences], parses the CSV and adds the generated
     * tags to the [TagRepository]. The tag IDs and names will stay. However, tag metadata will be
     * set to default values.
     * Returns `true` if all tags were migrated successfully (or if no migration was required for
     * tags). Returns `false` if some tags were migrated and others could not be migrated.
     * Throws [MigrationException] if tags CSV cannot be parsed at all.
     *
     * If `true` is returned, the entry in [SharedPreferences] which stored the tags will be removed
     * after completion of the method.
     *
     * @param oldPreferences        Old [SharedPreferences] from which to read the tags.
     * @return                      Whether all tags were migrated successfully.
     * @throws MigrationException   Tags cannot be parsed at all.
     */
    private suspend fun migrateTags(oldPreferences: SharedPreferences): Boolean = withContext(Dispatchers.IO) {
        var tagsMigratedSuccessfully = true

        val tagsCsv: String? = oldPreferences.getString("entry_tags", null)
        if (tagsCsv != null) {
            try {
                val csv: CSVParser = CSVParser.parse(tagsCsv, csvFormat)

                for (record: CSVRecord in csv.records) {
                    try {
                        if (record.size() < 2) {
                            continue //Tags may contain empty line at the end
                        }
                        val tagIdString: String? = record.get(0)
                        val tagName: String? = record.get(1)

                        if (!tagIdString.isNullOrBlank() && !tagName.isNullOrBlank()) {
                            val tagId: Uuid = UUID.fromString(tagIdString).toKotlinUuid()

                            val tag = Tag(
                                id = tagId,
                                name = tagName
                            )
                            tagRepository.createTag(tag)
                        }
                    }
                    catch (e: Exception) {
                        logger.warning("Cannot migrate tag: ${e.message ?: "Unknown exception"}")
                        tagsMigratedSuccessfully = false
                    }
                }
            }
            catch (e: Exception) {
                throw MigrationException(e.message ?: "Cannot parse tags CSV.")
            }

            if (tagsMigratedSuccessfully) {
                oldPreferences.edit {
                    remove("entry_tags")
                }
            }
        }

        return@withContext tagsMigratedSuccessfully
    }


    /**
     * Reads all entries from 'files/entries.csv' and parses them. Then, for each entry, the
     * corresponding entry file 'files/entries/entry_<id>.csv' is read and parsed. If successful,
     * the entry (entry + details + tags + targets) is added to [AccountRepository].
     * Returns `true` if all entries were migrated successfully (or if no migration was required for
     * entries). Returns `false` if some entries and details were migrated and other entries or
     * details could not be migrated.
     * Throws [MigrationException] if something went terribly wrong that prevents from continuing.
     *
     * If `true` is returned, the files 'files/entries.csv' and 'files/entries/entry_<id>.csv'
     * no longer exists after method completion. If `false` is returned or an exception was thrown,
     * 'files/entries.csv' will still exist and some 'files/entries/entry_<id>.csv' files may still
     * exist as well. The files that are still existing are related to the entries that could not be
     * migrated.
     *
     * @param key                   Key used for decryption.
     * @return                      Whether all entries were migrated successfully.
     * @throws MigrationException   Entries cannot be migrated.
     */
    private suspend fun migrateAccounts(key: Key): Boolean = withContext(Dispatchers.IO) {
        try {
            var allEntriesMigratedSuccessfully = true
            val entriesMigratedSuccessfully: MutableSet<Uuid> = mutableSetOf()

            val allTags: List<Tag> = tagRepository.getAllTags().first()

            //Read abbreviated entries:
            val entriesResult: Pair<Boolean, Set<AccountsMigrationStep1EntryDto>> = readAllEntries(key)
            val allEntriesReadSuccessfully: Boolean = entriesResult.first
            val entryDtos: Set<AccountsMigrationStep1EntryDto> = entriesResult.second

            //Migrate entries:
            entryDtos.forEach { entry ->
                try {
                    val detailsResult: Pair<Boolean, Set<AccountsMigrationStep1DetailDto>> = readAllDetailsForEntry(entry.id, key)
                    val allDetailsReadSuccessfully: Boolean = detailsResult.first
                    val detailDtos: Set<AccountsMigrationStep1DetailDto> = detailsResult.second

                    val details: List<Detail> = detailDtos.map { detailDto ->
                        detailMapper.toDomain(detailDto)
                    }

                    val account: Account = entryMapper.toDomain(
                        dto = entry,
                        details = details,
                        allTags = allTags
                    )

                    accountRepository.createAccount(account)

                    if (allDetailsReadSuccessfully) {
                        entriesMigratedSuccessfully.add(entry.id)
                    }
                }
                catch (e: Exception) {
                    logger.warning("Cannot migrate account: ${e.message ?: "Unknown exception"}")
                    allEntriesMigratedSuccessfully = false
                }
            }

            var cleanupSuccessful = true

            //Delete entry files of all entries that were migrated successfully:
            val entriesDir = File(context.filesDir, "entries")
            entriesMigratedSuccessfully.forEach { entryId ->
                val entryFile = File(entriesDir, "entry_${entryId.toString().lowercase()}.csv")
                try {
                    entryFile.delete()
                }
                catch (e: Exception) {
                    logger.warning("Cannot delete entry file '${entryFile.name}': ${e.message ?: "Unknown exception"}")
                    cleanupSuccessful = false
                }
            }

            if (allEntriesReadSuccessfully) {
                val entriesFile = File(context.filesDir, "entries.csv")
                try {
                    entriesFile.delete()
                }
                catch (e: Exception) {
                    logger.warning("Cannot delete entry file '${entriesFile.name}': ${e.message ?: "Unknown exception"}")
                    cleanupSuccessful = false
                }
            }

            return@withContext allEntriesMigratedSuccessfully
                    && allEntriesReadSuccessfully
                    && cleanupSuccessful
        }
        catch (e: Exception) {
            throw MigrationException(e.message ?: "Cannot migrate entries")
        }
    }


    /**
     * Reads all entries from 'files/entries.csv' and returns them in a [Set].
     *
     * @param key   Key used for decryption.
     * @return      Pair containing the folliwing info:
     *                  KEY:    Whether all entries were read successfully.
     *                  VALUE:  Set of all entries that were read.
     */
    private suspend fun readAllEntries(key: Key): Pair<Boolean, Set<AccountsMigrationStep1EntryDto>> = withContext(Dispatchers.IO) {
        val result: MutableSet<AccountsMigrationStep1EntryDto> = mutableSetOf()
        var allEntriesReadSuccessfully = true

        val encryptedFileContent: String? = readFileContent(null, "entries_list.csv")
        if (encryptedFileContent != null) {
            val decryptedFileContent: String = decrypt(encryptedFileContent, key)

            val parser: CSVParser = CSVParser.parse(decryptedFileContent, csvFormat)

            for (record: CSVRecord in parser.records) {
                try {
                    //Read columns from CSV:
                    val idAsString: String? = record.get(0)
                    val nameAsString: String? = record.get(1)
                    val descriptionAsString: String? = record.get(2)
                    val createdAtAsString: String? = record.get(3)
                    val editedAtAsString: String? = record.get(4)
                    val isVisibleAsString: String? = record.get(5)
                    val tagsAsString: String? = record.get(6)
                    val packagesAsString: String? = record.get(7)
                    val isAddedAutomaticallyAsString: String? = record.get(8)

                    //Parse and validate columns:
                    val id: Uuid = UUID.fromString(idAsString).toKotlinUuid()

                    val name: String = if (!nameAsString.isNullOrBlank()) {
                        nameAsString
                    } else {
                        throw MigrationException("Entry name is empty")
                    }

                    val description: String = descriptionAsString ?: ""

                    val createdAtMillis: Long = createdAtAsString?.toLong() ?: System.currentTimeMillis()
                    val createdAtInstant: Instant = Instant.ofEpochMilli(createdAtMillis)
                    val createdAt: LocalDateTime = LocalDateTime.ofInstant(createdAtInstant, ZoneOffset.UTC)

                    val editedAtMillis: Long = editedAtAsString?.toLong() ?: System.currentTimeMillis()
                    val editedAtInstant: Instant = Instant.ofEpochMilli(editedAtMillis)
                    val editedAt: LocalDateTime = LocalDateTime.ofInstant(editedAtInstant, ZoneOffset.UTC)

                    val isVisible: Boolean = isVisibleAsString?.toBoolean() ?: false

                    val tagIds: Set<Uuid> = tagsAsString
                        ?.split(',')
                        ?.mapNotNull { tagId ->
                            try {
                                UUID.fromString(tagId).toKotlinUuid()
                            } catch (_: Exception) {
                                null
                            }
                        }
                        ?.toSet()
                        ?: emptySet()

                    val packageNames: Set<String> = packagesAsString
                        ?.split(',')
                        ?.filter { packageName ->
                            packageName.isNotBlank()
                        }
                        ?.toSet()
                        ?: emptySet()

                    val isAddedAutomatically: Boolean = isAddedAutomaticallyAsString?.toBoolean() ?: false

                    //Generate final result:
                    val entryDto = AccountsMigrationStep1EntryDto(
                        id = id,
                        name = name,
                        description = description,
                        createdAt = createdAt,
                        editedAt = editedAt,
                        isVisible = isVisible,
                        tagIds = tagIds,
                        packageNames = packageNames,
                        isAddedAutomatically = isAddedAutomatically
                    )

                    result.add(entryDto)
                }
                catch (e: Exception) {
                    logger.warning("Cannot read entry: ${e.message ?: "Unknown exception"}")
                    allEntriesReadSuccessfully = false
                }
            }
        }

        return@withContext Pair(allEntriesReadSuccessfully, result)
    }


    /**
     * Reads all details from 'files/entries/entry_<id>.csv' and returns them in a [Set].
     *
     * @param entryId   ID of the entry whose details to return.
     * @param key       Key used for decryption.
     * @return          Pair containing the folliwing info:
     *                      KEY:    Whether all details were read successfully.
     *                      VALUE:  Set of all details that were read.
     */
    private suspend fun readAllDetailsForEntry(entryId: Uuid, key: Key): Pair<Boolean, Set<AccountsMigrationStep1DetailDto>> = withContext(Dispatchers.IO) {
        val result: MutableSet<AccountsMigrationStep1DetailDto> = mutableSetOf()
        var allDetailsReadSuccessfully = true

        val encryptedFileContent: String? = readFileContent("entries", "entry_${entryId.toString().lowercase()}.csv")
        if (encryptedFileContent != null) {
            val decryptedFileContent: String = decrypt(encryptedFileContent, key)

            //Details for each entry are stored in a single file. The file begins with some irrelevant
            //content until a line "######" is encountered. Afterwards, the details begin. Example:
            //
            //========== BEGIN EXAMPLE ==========
            //First irrelevant content
            //Second irrelevant content
            //######
            //1,Email,my.mail@example.com,...
            //2,Username,MyUsername,...
            //========== END EXAMPLE ==========
            BufferedReader(StringReader(decryptedFileContent)).use { reader ->
                //Skip all info until "######":
                var line: String = reader.readLine()
                while (line != "######") {
                    line = reader.readLine()
                }


                val parser: CSVParser = CSVParser.parse(reader, csvFormat)

                for (record: CSVRecord in parser.records) {
                    try {
                        //Read columns from CSV:
                        val idAsString: String? = record.get(0)
                        val nameAsString: String? = record.get(1)
                        val contentAsString: String? = record.get(2)
                        val createdAtAsString: String? = record.get(3)
                        val editedAtAsString: String? = record.get(4)
                        val typeIdAsString: String? = record.get(5)
                        val isVisibleAsString: String? = record.get(6)
                        val isObfuscatedAsString: String? = record.get(7)
                        val isUsernameAsString: String? = record.get(8)
                        val isPasswordAsString: String? = record.get(9)

                        //Parse and validate columns:
                        val id: Uuid = UUID.fromString(idAsString).toKotlinUuid()

                        val name: String = if (!nameAsString.isNullOrBlank()) {
                            nameAsString
                        } else {
                            throw IllegalArgumentException("Detail name cannot be blank")
                        }

                        val content: String = if (!contentAsString.isNullOrBlank()) {
                            contentAsString
                        } else {
                            throw IllegalArgumentException("Detail content cannot be blank")
                        }

                        val createdAtMillis: Long = createdAtAsString?.toLong() ?: System.currentTimeMillis()
                        val createdAtInstant: Instant = Instant.ofEpochMilli(createdAtMillis)
                        val createdAt: LocalDateTime = LocalDateTime.ofInstant(createdAtInstant, ZoneOffset.UTC)

                        val editedAtMillis: Long = editedAtAsString?.toLong() ?: System.currentTimeMillis()
                        val editedAtInstant: Instant = Instant.ofEpochMilli(editedAtMillis)
                        val editedAt: LocalDateTime = LocalDateTime.ofInstant(editedAtInstant, ZoneOffset.UTC)

                        val typeId: Int = typeIdAsString?.toInt() ?: 0
                        var type: DetailType = when(typeId) {
                            0 -> DetailType.Text
                            1 -> DetailType.Number
                            2 -> DetailType.SecurityQuestion
                            3 -> DetailType.Address
                            4 -> DetailType.Date
                            5 -> DetailType.Email
                            6 -> DetailType.Password
                            7 -> DetailType.Url
                            8 -> DetailType.Pin
                            else -> DetailType.Text
                        }

                        val isVisible: Boolean = isVisibleAsString?.toBoolean() ?: true

                        val isObfuscated: Boolean = isObfuscatedAsString?.toBoolean() ?: false

                        val isUsername: Boolean = isUsernameAsString?.toBoolean() ?: false
                        if (isUsername && type == DetailType.Text) {
                            type = DetailType.Username
                        }

                        val isPassword: Boolean = isPasswordAsString?.toBoolean() ?: false
                        if (isPassword && (type == DetailType.Text || type == DetailType.Number)) {
                            type = DetailType.Password
                        }

                        //Generate final result:
                        val detailDto = AccountsMigrationStep1DetailDto(
                            id = id,
                            name = name,
                            content = content,
                            type = type,
                            createdAt = createdAt,
                            editedAt = editedAt,
                            isVisible = isVisible,
                            isObfuscated = isObfuscated
                        )

                        result.add(detailDto)
                    }
                    catch (e: Exception) {
                        logger.warning("Cannot read detail: ${e.message ?: "Unknown exception"}")
                        allDetailsReadSuccessfully = false
                    }
                }
            }
        }

        return@withContext Pair(allDetailsReadSuccessfully, result)
    }


    /**
     * Reads the contents of the specified file.
     * This method mirrors the `EncryptedFileReader.read()` method from Password Vault prior to
     * v3.8.0, but it skips the decryption. Decryption therefore needs to be done by the caller.
     *
     * @param parent                Parent dir of the file to read.
     * @param filename              File to read.
     * @return                      File content.
     * @throws MigrationException   Cannot read file.
     */
    private suspend fun readFileContent(parent: String?, filename: String): String? = withContext(Dispatchers.IO) {
        val file: File = if (!parent.isNullOrBlank()) {
            val parentDir = File(context.filesDir, parent)
            File(parentDir, filename)
        } else {
            File(context.filesDir, filename)
        }

        logger.debug("Read file '${file.path}'")

        if (!file.exists() || !file.isFile) {
            return@withContext null
        }

        try {
            var result: String? = null

            file.bufferedReader().use { reader ->
                val content = StringBuilder()
                var line: String? = reader.readLine()

                while (line != null) {
                    content.append(line)
                    line = reader.readLine()
                }

                result = content.toString()
            }

            return@withContext result
        }
        catch (e: Exception) {
            throw MigrationException(e.message ?: "Cannot read file '$filename'.")
        }
    }


    /**
     * Decrypts the provided string with the specified key.
     * This method mirrors the AES decryption code from Password Vault prior to v3.8.0.
     *
     * @param s                     String to decrypt.
     * @param key                   Key to use for decryption.
     * @return                      Decrypted text.
     * @throws MigrationException   Decryption failed.
     */
    private suspend fun decrypt(s: String, key: Key): String = withContext(Dispatchers.Default) {
        try {
            //Prepare encrypted text that should be decrypted:
            val encryptedBytes: ByteArray = Base64.getDecoder().decode(s)
            val iv = ByteArray(12)
            encryptedBytes.copyInto(iv, 0, 0, iv.size)

            //Create / init cipher:
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))

            //Decrypt:
            val decryptedBytes: ByteArray = cipher.doFinal(encryptedBytes, iv.size, encryptedBytes.size - iv.size)
            val decrypted: String = decryptedBytes.toString(Charsets.UTF_8)

            //Cleanup:
            encryptedBytes.fill(0)
            iv.fill(0)
            decryptedBytes.fill(0)

            return@withContext decrypted
        }
        catch (e: Exception) {
            throw MigrationException(e.message ?: "Decryption failed unexpectedly.")
        }

    }


    /**
     * Retrieves the encryption key used previously to encrypt data.
     *
     * @return  Key used to encrypt data.
     */
    private suspend fun getEncryptionKey(): Key? = withContext(Dispatchers.IO) {
        try {
            val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore").apply {
                load(null)
            }
            val key: Key = keyStore.getKey("secret_key", null)
            return@withContext key
        }
        catch (e: Exception) {
            //This may happen if key is not in key store:
            logger.warning("Cannot retrieve secret key: ${e.message ?: "Unknown exception"}")
            return@withContext null
        }
    }

}
