package com.example.myapplication.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.acos
import kotlin.math.pow
import kotlin.math.sqrt

class FormCheckFragment : Fragment(R.layout.fragment_form_check) {

    private lateinit var previewView: PreviewView
    private lateinit var tvFeedback: TextView
    private lateinit var tvAngles: TextView

    private lateinit var cameraExecutor: ExecutorService

    private val poseDetector by lazy {
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()

        PoseDetection.getClient(options)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        previewView = view.findViewById(R.id.previewView)
        previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        tvFeedback = view.findViewById(R.id.tvFeedback)
        tvAngles = view.findViewById(R.id.tvAngles)

        cameraExecutor = Executors.newSingleThreadExecutor()

        if (hasCameraPermission()) {
            startCamera()
        } else {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 1001)
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1001 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            tvFeedback.text = getString(R.string.camera_permission_denied)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, PoseAnalyzer())
                }

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    viewLifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalyzer
                )
            } catch (e: Exception) {
                Log.e("FormCheckFragment", "Camera binding failed", e)
                tvFeedback.text = getString(R.string.camera_start_error)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    @ExperimentalGetImage
    inner class PoseAnalyzer : ImageAnalysis.Analyzer {
        override fun analyze(imageProxy: ImageProxy) {
            val mediaImage = imageProxy.image

            if (mediaImage != null) {
                val image = InputImage.fromMediaImage(
                    mediaImage,
                    imageProxy.imageInfo.rotationDegrees
                )

                poseDetector.process(image)
                    .addOnSuccessListener { pose ->
                        analyzeSquatPose(pose)
                    }
                    .addOnFailureListener { e ->
                        Log.e("PoseAnalyzer", "Pose detection failed", e)
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
                    }
            } else {
                imageProxy.close()
            }
        }
    }

    private fun analyzeSquatPose(pose: Pose) {
        val hip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
        val knee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
        val ankle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
        val shoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)

        if (hip == null || knee == null || ankle == null || shoulder == null) {
            requireActivity().runOnUiThread {
                tvFeedback.text = getString(R.string.enter_frame_fully)
                tvAngles.text = getString(R.string.knee_angle_empty)
            }
            return
        }

        val kneeAngle = calculateAngle(
            hip.position.x, hip.position.y,
            knee.position.x, knee.position.y,
            ankle.position.x, ankle.position.y
        )

        val backAngle = calculateAngle(
            shoulder.position.x, shoulder.position.y,
            hip.position.x, hip.position.y,
            knee.position.x, knee.position.y
        )

        val feedback = when {
            kneeAngle > 160 -> "Coboară mai jos"
            kneeAngle in 70.0..110.0 && backAngle > 150 -> "Execuție bună"
            backAngle < 140 -> "Ține spatele mai drept"
            else -> "Continuă"
        }

        requireActivity().runOnUiThread {
            tvFeedback.text = feedback
            tvAngles.text = getString(R.string.pose_angles_format, kneeAngle.toInt(), backAngle.toInt())
        }
    }

    private fun calculateAngle(
        ax: Float, ay: Float,
        bx: Float, by: Float,
        cx: Float, cy: Float
    ): Double {
        val abx = ax - bx
        val aby = ay - by
        val cbx = cx - bx
        val cby = cy - by

        val dot = (abx * cbx + aby * cby).toDouble()
        val magAB = sqrt(abx.toDouble().pow(2) + aby.toDouble().pow(2))
        val magCB = sqrt(cbx.toDouble().pow(2) + cby.toDouble().pow(2))

        if (magAB == 0.0 || magCB == 0.0) return 0.0

        val cosValue = (dot / (magAB * magCB)).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(cosValue))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        poseDetector.close()
        cameraExecutor.shutdown()
    }
}
