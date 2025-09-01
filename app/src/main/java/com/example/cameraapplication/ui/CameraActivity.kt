package com.example.cameraapplication.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.cameraapplication.R
import com.example.cameraapplication.databinding.ActivityCameraBinding
import com.example.cameraapplication.models.PhotoType
import com.example.cameraapplication.utils.ImageSaver
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCameraBinding
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private var currentPhotoType: PhotoType = PhotoType.ID_PHOTO
    private lateinit var imageSaver: ImageSaver
    
    companion object {
        private const val TAG = "CameraActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Camera"
        
        imageSaver = ImageSaver(this)
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        requestPermissions()
        setupUI()
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_camera, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_change_type -> {
                showPhotoTypeSelector()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.CAMERA
        )
        
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        
        Dexter.withContext(this)
            .withPermissions(permissions)
            .withListener(object : MultiplePermissionsListener {
                override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                    if (report.areAllPermissionsGranted()) {
                        startCamera()
                    } else {
                        Toast.makeText(
                            this@CameraActivity,
                            "Camera and storage permissions are required",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    }
                }
                
                override fun onPermissionRationaleShouldBeShown(
                    permissions: List<PermissionRequest>,
                    token: PermissionToken
                ) {
                    token.continuePermissionRequest()
                }
            })
            .check()
    }
    
    private fun setupUI() {
        binding.imageCaptureButton.setOnClickListener { takePhoto() }
        updatePhotoTypeUI()
    }
    
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        
        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }
            
            imageCapture = ImageCapture.Builder()
                .setTargetAspectRatio(getAspectRatio())
                .build()
            
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }
            
        }, ContextCompat.getMainExecutor(this))
    }
    
    private fun getAspectRatio(): Int {
        return when (currentPhotoType.aspectRatio.ratio) {
            in 1.3f..1.4f -> AspectRatio.RATIO_4_3
            in 1.7f..1.8f -> AspectRatio.RATIO_16_9
            else -> AspectRatio.RATIO_4_3
        }
    }
    
    private fun takePhoto() {
        val imageCapture = imageCapture ?: return
        
        val photoFile = imageSaver.createImageFile(currentPhotoType)
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                    Toast.makeText(
                        baseContext,
                        "Photo capture failed: ${exc.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val msg = "Photo capture succeeded: ${photoFile.absolutePath}"
                    Log.d(TAG, msg)
                    
                    // Show success dialog
                    showPhotoSuccessDialog(photoFile.absolutePath)
                }
            }
        )
        
        animateCaptureButton()
    }
    
    private fun animateCaptureButton() {
        binding.imageCaptureButton.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(100)
            .withEndAction {
                binding.imageCaptureButton.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }
    
    private fun showPhotoTypeSelector() {
        PhotoTypeSelectorDialog(currentPhotoType) { selectedType ->
            currentPhotoType = selectedType
            updatePhotoTypeUI()
            binding.overlayFrame.setPhotoType(selectedType)
            restartCamera()
        }.show(supportFragmentManager, "PhotoTypeSelector")
    }
    
    private fun updatePhotoTypeUI() {
        binding.photoTypeText.text = currentPhotoType.displayName
        binding.aspectRatioText.text = currentPhotoType.aspectRatio.displayText()
        binding.overlayFrame.setPhotoType(currentPhotoType)
        supportActionBar?.subtitle = "${currentPhotoType.displayName} - ${currentPhotoType.aspectRatio.displayText()}"
    }
    
    private fun restartCamera() {
        startCamera()
    }
    
    private fun showPhotoSuccessDialog(filePath: String) {
        PhotoSuccessDialog.newInstance(filePath, currentPhotoType.name)
            .show(supportFragmentManager, "PhotoSuccessDialog")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}