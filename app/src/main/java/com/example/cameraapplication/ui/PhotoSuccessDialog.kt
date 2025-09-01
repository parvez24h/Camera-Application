package com.example.cameraapplication.ui

import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.TextView
import androidx.core.content.FileProvider
import androidx.fragment.app.DialogFragment
import com.example.cameraapplication.R
import com.google.android.material.button.MaterialButton
import java.io.File

class PhotoSuccessDialog : DialogFragment() {
    
    companion object {
        private const val ARG_FILE_PATH = "file_path"
        private const val ARG_PHOTO_TYPE = "photo_type"
        
        fun newInstance(filePath: String, photoType: String): PhotoSuccessDialog {
            return PhotoSuccessDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_FILE_PATH, filePath)
                    putString(ARG_PHOTO_TYPE, photoType)
                }
            }
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.requestFeature(Window.FEATURE_NO_TITLE)
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_photo_success, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val filePath = arguments?.getString(ARG_FILE_PATH) ?: ""
        val photoType = arguments?.getString(ARG_PHOTO_TYPE) ?: ""
        
        // Set up views
        val successTitle = view.findViewById<TextView>(R.id.successTitle)
        val successMessage = view.findViewById<TextView>(R.id.successMessage)
        val filePathText = view.findViewById<TextView>(R.id.filePathText)
        val viewButton = view.findViewById<MaterialButton>(R.id.viewButton)
        val okButton = view.findViewById<MaterialButton>(R.id.okButton)
        
        // Customize based on photo type
        when (photoType) {
            "ID_PHOTO" -> {
                successTitle.text = "ID Photo Captured!"
                successMessage.text = "Your ID photo has been saved successfully"
            }
            "MEMBER_PHOTO" -> {
                successTitle.text = "Member Photo Captured!"
                successMessage.text = "Your member photo has been saved successfully"
            }
            "COMBO_PHOTO" -> {
                successTitle.text = "Combo Photo Captured!"
                successMessage.text = "Your combo photo has been saved successfully"
            }
            else -> {
                successTitle.text = "Photo Captured!"
                successMessage.text = "Your photo has been saved successfully"
            }
        }
        
        // Show file path
        filePathText.text = filePath
        
        // Set up button click listeners
        viewButton.setOnClickListener {
            viewPhoto(filePath)
        }
        
        okButton.setOnClickListener {
            dismiss()
        }
    }
    
    private fun viewPhoto(filePath: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "image/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            if (intent.resolveActivity(requireContext().packageManager) != null) {
                startActivity(intent)
                dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun onStart() {
        super.onStart()
        // Set dialog width
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        
        // Set background transparent for rounded corners
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        // Set animations
        dialog?.window?.attributes?.windowAnimations = R.style.DialogAnimation
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, R.style.DialogTheme)
    }
}