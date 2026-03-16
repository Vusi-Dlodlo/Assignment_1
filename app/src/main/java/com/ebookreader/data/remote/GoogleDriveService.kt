package com.ebookreader.data.remote

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.api.client.extensions.android.http.AndroidHttp
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import com.google.api.services.drive.model.FileList
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val FOLDER_NAME = "EBookReader"
        private const val MIME_TYPE_FOLDER = "application/vnd.google-apps.folder"
    }

    private var driveService: Drive? = null

    fun initializeDrive(account: GoogleSignInAccount): Result<Unit> {
        return try {
            val credential = GoogleAccountCredential.usingOAuth2(
                context,
                listOf(DriveScopes.DRIVE_FILE, DriveScopes.DRIVE_APPDATA)
            )
            credential.selectedAccount = account.account

            driveService = Drive.Builder(
                AndroidHttp.newCompatibleTransport(),
                GsonFactory.getDefaultInstance(),
                credential
            )
                .setApplicationName("EBook Reader")
                .build()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrCreateAppFolder(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))

            // Search for existing folder
            val result: FileList = drive.files().list()
                .setQ("name='$FOLDER_NAME' and mimeType='$MIME_TYPE_FOLDER' and trashed=false")
                .setSpaces("drive")
                .setFields("files(id, name)")
                .execute()

            if (result.files.isNotEmpty()) {
                return@withContext Result.success(result.files[0].id)
            }

            // Create new folder
            val folderMetadata = File().apply {
                name = FOLDER_NAME
                mimeType = MIME_TYPE_FOLDER
            }

            val folder = drive.files().create(folderMetadata)
                .setFields("id")
                .execute()

            Result.success(folder.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadFile(
        localFile: java.io.File,
        fileName: String,
        mimeType: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            val folderIdResult = getOrCreateAppFolder()
            val folderId = folderIdResult.getOrNull()
                ?: return@withContext Result.failure(folderIdResult.exceptionOrNull() ?: Exception("Failed to get folder"))

            val fileMetadata = File().apply {
                name = fileName
                parents = listOf(folderId)
            }

            val mediaContent = com.google.api.client.http.FileContent(mimeType, localFile)

            val file = drive.files().create(fileMetadata, mediaContent)
                .setFields("id, name")
                .execute()

            Result.success(file.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadFile(fileId: String, destinationFile: java.io.File): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))

                val outputStream = FileOutputStream(destinationFile)
                drive.files().get(fileId).executeMediaAndDownloadTo(outputStream)
                outputStream.close()

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteFile(fileId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            drive.files().delete(fileId).execute()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listFiles(): Result<List<File>> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            val folderIdResult = getOrCreateAppFolder()
            val folderId = folderIdResult.getOrNull()
                ?: return@withContext Result.failure(folderIdResult.exceptionOrNull() ?: Exception("Failed to get folder"))

            val result: FileList = drive.files().list()
                .setQ("'$folderId' in parents and trashed=false")
                .setSpaces("drive")
                .setFields("files(id, name, mimeType, size, modifiedTime)")
                .execute()

            Result.success(result.files ?: emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFileMetadata(fileId: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            val file = drive.files().get(fileId)
                .setFields("id, name, mimeType, size, modifiedTime")
                .execute()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncBook(bookId: String, localFile: java.io.File): Result<String> {
        return uploadFile(
            localFile,
            bookId,
            getMimeType(localFile.extension)
        )
    }

    private fun getMimeType(extension: String): String {
        return when (extension.lowercase()) {
            "epub" -> "application/epub+zip"
            "pdf" -> "application/pdf"
            "mobi" -> "application/x-mobipocket-ebook"
            "txt" -> "text/plain"
            else -> "application/octet-stream"
        }
    }

    fun getSignInOptions(): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(
                com.google.android.gms.common.api.Scope(DriveScopes.DRIVE_FILE),
                com.google.android.gms.common.api.Scope(DriveScopes.DRIVE_APPDATA)
            )
            .build()
    }
}
