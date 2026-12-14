package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Course
import com.example.ui.AppUiState
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePillBadge
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.AppleTextField
import com.example.ui.components.InlineMessageBanner
import com.example.ui.components.formatInr
import com.example.ui.theme.SuccessEmerald

@Composable
fun CheckoutScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onConfirmCheckout: () -> Unit,
    onSignInClick: () -> Unit,
    onEnrollmentSuccessOpenCourse: (Course) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val quote = state.checkoutQuote
    var couponCode by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.checkoutSuccessCourseId) {
        val enrolledCourseId = state.checkoutSuccessCourseId
        if (!enrolledCourseId.isNullOrBlank() && quote != null && quote.course.id == enrolledCourseId) {
            onEnrollmentSuccessOpenCourse(quote.course)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                    )
                }
                Text(
                    text = "Course Checkout",
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        }

        if (quote == null) {
            item {
                InlineMessageBanner(message = "Select a course from the catalog to begin checkout.")
            }
            return@LazyColumn
        }

        // Order Summary Card (mirrors app/checkout/page.tsx + Pay.tsx)
        item {
            AppleCard(modifier = Modifier.fillMaxWidth()) {
                if (!quote.course.levelTag.isNullOrBlank()) {
                    ApplePillBadge(text = quote.course.levelTag)
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = quote.course.title,
                    style = MaterialTheme.typography.headlineSmall,
                )
                if (!quote.course.description.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = quote.course.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Course price", style = MaterialTheme.typography.bodyMedium)
                    Text(formatInr(quote.course.price), style = MaterialTheme.typography.labelLarge)
                }

                if (quote.discountAmount > 0.0) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Coupon (${quote.appliedCoupon})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessEmerald,
                        )
                        Text(
                            text = "-${formatInr(quote.discountAmount)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SuccessEmerald,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Total payable", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatInr(quote.finalTotal),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Coupon Card
        item {
            AppleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Promo or Coupon Code",
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppleTextField(
                        value = couponCode,
                        onValueChange = { couponCode = it },
                        placeholder = "Coupon code",
                        leadingIcon = Icons.Rounded.ConfirmationNumber,
                        modifier = Modifier.weight(1f),
                        testTagName = "coupon_code_input",
                    )
                    AppleSecondaryButton(
                        text = "Apply",
                        onClick = { onApplyCoupon(couponCode) },
                        enabled = !state.isCheckoutBusy,
                        testTagName = "apply_coupon_button",
                    )
                }
            }
        }

        if (!state.checkoutMessage.isNullOrBlank()) {
            item {
                val isPositive = state.checkoutMessage.contains("applied", ignoreCase = true) ||
                    state.checkoutMessage.contains("confirmed", ignoreCase = true)
                InlineMessageBanner(message = state.checkoutMessage, isError = !isPositive)
            }
        }

        // Action CTA
        item {
            if (state.currentUser == null) {
                ApplePrimaryButton(
                    text = "Sign in to Enroll",
                    leadingIcon = Icons.Rounded.Lock,
                    onClick = onSignInClick,
                    useSecondaryInk = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "checkout_sign_in_button",
                )
            } else {
                ApplePrimaryButton(
                    text = if (quote.finalTotal <= 0.0) "Enroll Free Now" else "Pay ${formatInr(quote.finalTotal)}",
                    leadingIcon = Icons.Rounded.VerifiedUser,
                    loading = state.isCheckoutBusy,
                    onClick = onConfirmCheckout,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "checkout_pay_button",
                )
            }
        }
    }
}
