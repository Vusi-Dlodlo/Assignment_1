package com.ebook.reader.repository

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.FileContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveRepository @Inject constructor(
    private val context: Context
) {
    private var driveService: Drive? = null

    fun initializeDrive() {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        account?.let {
            val credential = GoogleAccountCredential.usingOAuth2(
                context,
                listOf(DriveScopes.DRIVE_FILE, DriveScopes.DRIVE_APPDATA)
            ).apply {
                selectedAccount = account.account
            }

            driveService = Drive.Builder(
                NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                credential
            )
                .setApplicationName("Ebook Reader")
                .build()
        }
    }

    suspend fun uploadFile(
        localFilePath: String,
        fileName: String,
        mimeType: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileMetadata = File().apply {
                name = fileName
                parents = listOf("appDataFolder")
            }

            val mediaContent = FileContent(mimeType, java.io.File(localFilePath))
            
            val file = driveService?.files()?.create(fileMetadata, mediaContent)
                ?.setFields("id")
                ?.execute()

            file?.id?.let { 
                Result.success(it) 
            } ?: Result.failure(Exception("Upload failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadFile(
        driveFileId: String,
        localFilePath: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val outputStream = ByteArrayOutputStream()
            driveService?.files()?.get(driveFileId)?.executeMediaAndDownloadTo(outputStream)

            FileOutputStream(localFilePath).use { fileOutputStream ->
                outputStream.writeTo(fileOutputStream)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFile(driveFileId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            driveService?.files()?.delete(driveFileId)?.execute()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listFiles(): Result<List<File>> = withContext(Dispatchers.IO) {
        try {
            val result = driveService?.files()?.list()
                ?.setSpaces("appDataFolder")
                ?.setFields("files(id, name, mimeType, modifiedTime, size)")
                ?.execute()

            Result.success(result?.files ?: emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncBookToDrive(
        bookId: String,
        localPath: String,
        fileName: String
    ): Result<String> {
        return uploadFile(localPath, fileName, "application/epub+zip")
    }

    suspend fun syncBookFromDrive(driveFileId: String, localPath: String): Result<Unit> {
        return downloadFile(driveFileId, localPath)
    }
}
