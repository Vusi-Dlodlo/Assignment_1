package com.ebookapp.data.remote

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
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private var driveService: Drive? = null
    
    fun getSignInOptions(): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(com.google.android.gms.common.api.Scope(DriveScopes.DRIVE_FILE))
            .build()
    }
    
    fun initializeDriveService(account: GoogleSignInAccount) {
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(DriveScopes.DRIVE_FILE)
        )
        credential.selectedAccount = account.account
        
        driveService = Drive.Builder(
            AndroidHttp.newCompatibleTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("EbookApp")
            .build()
    }
    
    fun isSignedIn(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return account != null && driveService != null
    }
    
    suspend fun uploadFile(localFile: java.io.File, fileName: String, mimeType: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            
            val fileMetadata = File().apply {
                name = fileName
                parents = listOf(getOrCreateAppFolder())
            }
            
            val mediaContent = com.google.api.client.http.FileContent(mimeType, localFile)
            
            val file = drive.files().create(fileMetadata, mediaContent)
                .setFields("id, name, size, modifiedTime")
                .execute()
            
            Result.success(file.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun downloadFile(fileId: String, destinationFile: java.io.File): Result<java.io.File> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            
            FileOutputStream(destinationFile).use { outputStream ->
                drive.files().get(fileId).executeMediaAndDownloadTo(outputStream)
            }
            
            Result.success(destinationFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun listFiles(): Result<List<File>> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(Exception("Drive not initialized"))
            
            val folderId = getOrCreateAppFolder()
            val result = drive.files().list()
                .setQ("'$folderId' in parents and trashed=false")
                .setSpaces("drive")
                .setFields("files(id, name, size, modifiedTime, mimeType)")
                .execute()
            
            Result.success(result.files ?: emptyList())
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
    
    private fun getOrCreateAppFolder(): String {
        val drive = driveService ?: throw Exception("Drive not initialized")
        
        val query = "mimeType='application/vnd.google-apps.folder' and name='EbookApp' and trashed=false"
        val result = drive.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id, name)")
            .execute()
        
        return if (result.files.isNotEmpty()) {
            result.files[0].id
        } else {
            val folderMetadata = File().apply {
                name = "EbookApp"
                mimeType = "application/vnd.google-apps.folder"
            }
            val folder = drive.files().create(folderMetadata)
                .setFields("id")
                .execute()
            folder.id
        }
    }
}
