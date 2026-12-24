package com.example.worlo.cep_mvp.ui.compose

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel
import com.google.android.play.core.review.ReviewManagerFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewPromptDialog(
    viewModel: CepViewModel,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val showReviewPrompt by viewModel.showReviewPrompt.collectAsState()

    // Use LaunchedEffect to trigger the flow when 'showReviewPrompt' becomes true
    LaunchedEffect(showReviewPrompt) {
        if (showReviewPrompt && activity != null) {
            val manager = ReviewManagerFactory.create(context)

            // Step 1: Request the ReviewInfo object
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result

                    // Step 2: Launch the review flow
                    val flow = manager.launchReviewFlow(activity, reviewInfo)
                    flow.addOnCompleteListener {
                        viewModel.onReviewAccepted()
                        Toast.makeText(
                            context,
                            "Thanks for the feedback!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    flow.addOnFailureListener { completed ->
                        viewModel.onReviewDismissedOrDeclined()
                        Toast.makeText(context, "${completed.message}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    viewModel.onReviewDismissedOrDeclined()

                    // Handle failure or fallback (redirect to Play Store)
                    val packageName = context.packageName
                    val marketIntent = Intent(
                        Intent.ACTION_VIEW,
                        "market://details?id=$packageName".toUri()
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }

                    try {
                        context.startActivity(marketIntent)
                    } catch (_: ActivityNotFoundException) {
                        val webIntent = Intent(
                            Intent.ACTION_VIEW,
                            "https://play.google.com/store/apps/details?id=$packageName".toUri()
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(webIntent)
                    }
                }
            }
        }
    }
}

//    LaunchedEffect(context) {
//        prepareInAppReview(context)
//    }
//
//    if (!showReviewPrompt || reviewInfo == null || activity == null) return
//
//    viewModel.onReviewAccepted()
//    launchInAppReview2(context, activity)
//}
//
//private var reviewInfo: ReviewInfo? = null
//private var isPreparingReviewInfo = false
//private var hasPreparedReviewInfo = false
//private lateinit var reviewManager: ReviewManager
//
//private fun prepareInAppReview(context: Context) {
//    if (hasPreparedReviewInfo || isPreparingReviewInfo) return
//
//    isPreparingReviewInfo = true
//    runCatching {
//        reviewManager = ReviewManagerFactory.create(context)
//        val request = reviewManager.requestReviewFlow()
//        request.addOnCompleteListener { task ->
//            reviewInfo = if (task.isSuccessful) {
//                task.result
//            } else {
//                null
//            }
//            hasPreparedReviewInfo = true
//            isPreparingReviewInfo = false
//        }
//        request.addOnFailureListener {
//            isPreparingReviewInfo = false
//        }
//    }.onFailure {
//        isPreparingReviewInfo = false
//    }
//}
//
//fun launchInAppReview2(context: Context, activity: Activity) {
//    reviewInfo?.let {
//        val flow = reviewManager.launchReviewFlow(activity, it)
//        flow.addOnCompleteListener {
//            Toast.makeText(
//                context,
//                "Thanks for the feedback!",
//                Toast.LENGTH_LONG
//            ).show()
//        }
//        flow.addOnFailureListener { completed ->
//            Toast.makeText(context, "${completed.message}", Toast.LENGTH_LONG).show()
//        }
//    }
//}


