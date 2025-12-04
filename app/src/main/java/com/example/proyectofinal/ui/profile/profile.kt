package com.example.proyectofinal.ui.profile

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.proyectofinal.R
import com.example.proyectofinal.data.models.User
import com.example.proyectofinal.data.network.ApiClient
import com.example.proyectofinal.data.network.ChangeAvatar.ChangeAvatarRequest
import com.example.proyectofinal.data.network.Profile.ChangePassRequest
import com.example.proyectofinal.databinding.ActivityProfileBinding
import com.example.proyectofinal.ui.login.Login
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var currentUser: User? = null

    // Pide permisos
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) openCamera()
        else Toast.makeText(this, "Permiso requerido", Toast.LENGTH_SHORT).show()
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            bitmap?.let { uploadAvatar(it) }
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = contentResolver.openInputStream(it)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            bitmap?.let { bmp -> uploadAvatar(bmp) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // USO DE DATABINDING (Como lo tenías al inicio)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_profile)
        binding.lifecycleOwner = this

        currentUser = intent.getParcelableExtra("user_data")

        if (currentUser != null) {
            binding.user = currentUser

            // muestra la foto inicial
            if (!currentUser!!.photoUrl.isNullOrEmpty()) {
                try {
                    val decodedBytes = Base64.decode(currentUser!!.photoUrl, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                    binding.imgAvatar.setImageBitmap(bitmap)
                } catch (e: Exception) {
                    binding.imgAvatar.setImageResource(R.drawable.ic_launcher_background)
                }
            } else {
                binding.imgAvatar.setImageResource(R.drawable.ic_launcher_background)
            }

            binding.imgAvatar.setOnClickListener { showImagePickerDialog() }
        }

        // cambiar contraseña
        binding.btnChangePass.setOnClickListener {
            val newPass = binding.etNewPass.text.toString().trim()
            if (newPass.isNotEmpty()) {
                cambiarContrasena(newPass)
            } else {
                Toast.makeText(this, "Ingresa una contraseña", Toast.LENGTH_SHORT).show()
            }
        }

        // Envia cambios al dashboard
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val resultIntent = Intent()
                resultIntent.putExtra("updatedUser", currentUser)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        })
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Tomar foto", "Galería")
        AlertDialog.Builder(this)
            .setTitle("Cambiar Avatar")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(intent)
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun uploadAvatar(bitmap: Bitmap) {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
        val imageBytes = outputStream.toByteArray()
        val base64String = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

        lifecycleScope.launch {
            try {
                val request = ChangeAvatarRequest(currentUser!!.id, base64String)
                val response = ApiClient.service.changeAvatar(request)

                if (response.isSuccessful) {
                    Toast.makeText(this@ProfileActivity, "Foto actualizada", Toast.LENGTH_SHORT).show()
                    binding.imgAvatar.setImageBitmap(bitmap)
                    currentUser!!.photoUrl = base64String // Actualizamos el objeto local
                } else {
                    Toast.makeText(this@ProfileActivity, "Error al subir", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cambiarContrasena(newPass: String) {
        lifecycleScope.launch {
            try {
                val request = ChangePassRequest(currentUser!!.id, newPass)
                val response = ApiClient.service.changePassword(request)

                if (response.isSuccessful) {
                    Toast.makeText(this@ProfileActivity, "Contraseña cambiada. Inicia sesión.", Toast.LENGTH_LONG).show()
                    // Logout forzado
                    val intent = Intent(this@ProfileActivity, Login::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@ProfileActivity, "Error al cambiar pass", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }
}