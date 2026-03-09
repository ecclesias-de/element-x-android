package io.element.android.features.login.impl.screens.emailselectaccountprovider

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.element.android.features.login.impl.R
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderEvents
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderState
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderView
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.aEmailSelectAccountProviderState
import io.element.android.libraries.ui.strings.CommonStrings
import io.element.android.tests.testutils.EnsureNeverCalled
import io.element.android.tests.testutils.EventsRecorder
import io.element.android.tests.testutils.clickOn
import io.element.android.tests.testutils.lambda.lambdaError
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class EmailSelectAccountProviderViewTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `changing email invokes the expected event`() {
        val eventsRecorder = EventsRecorder<EmailSelectAccountProviderEvents>()
        rule.setEmailSelectAccountProviderView(
            aEmailSelectAccountProviderState(
                eventSink = eventsRecorder
            ),
        )
        val emailHint = rule.activity.getString(R.string.common_email)
        rule.onNodeWithText(emailHint).performTextInput(AN_EMAIL)
        eventsRecorder.assertSingle(
            EmailSelectAccountProviderEvents.SetEmail(AN_EMAIL)
        )
    }

    @Test
    fun `changing email removes new lines the expected event`() {
        val eventsRecorder = EventsRecorder<EmailSelectAccountProviderEvents>()
        rule.setEmailSelectAccountProviderView(
            aEmailSelectAccountProviderState(
                eventSink = eventsRecorder
            ),
        )
        val emailHint = rule.activity.getString(R.string.common_email)
        rule.onNodeWithText(emailHint).performTextInput("a\nb")
        eventsRecorder.assertSingle(
            EmailSelectAccountProviderEvents.SetEmail("ab")
        )
    }

    @Test
    fun `clearing email invokes the expected event`() {
        val eventsRecorder = EventsRecorder<EmailSelectAccountProviderEvents>()
        rule.setEmailSelectAccountProviderView(
            aEmailSelectAccountProviderState(
                email = AN_EMAIL,
                eventSink = eventsRecorder
            ),
        )
        val a11yClear = rule.activity.getString(CommonStrings.action_clear)
        rule.onNodeWithContentDescription(a11yClear).performClick()
        eventsRecorder.assertSingle(
            EmailSelectAccountProviderEvents.SetEmail("")
        )
    }

    @Test
    fun `when email is empty, continue button is not enabled`() {
        val eventsRecorder = EventsRecorder<EmailSelectAccountProviderEvents>(expectEvents = false)
        rule.setEmailSelectAccountProviderView(
            aEmailSelectAccountProviderState(
                eventSink = eventsRecorder
            ),
        )
        val continueStr = rule.activity.getString(CommonStrings.action_continue)
        rule.onNodeWithText(continueStr).assertIsNotEnabled()
    }

    @Config(qualifiers = "h1024dp")
    @Test
    fun `clicking on Continue sends expected event`() {
        val eventsRecorder = EventsRecorder<EmailSelectAccountProviderEvents>()
        rule.setEmailSelectAccountProviderView(
            aEmailSelectAccountProviderState(
                email = AN_EMAIL,
                eventSink = eventsRecorder
            ),
        )
        val continueStr = rule.activity.getString(CommonStrings.action_continue)
        rule.onNodeWithText(continueStr).assertIsEnabled()
        rule.clickOn(CommonStrings.action_continue)
        eventsRecorder.assertSingle(
            EmailSelectAccountProviderEvents.Submit
        )
    }
}

private fun <R : TestRule> AndroidComposeTestRule<R, ComponentActivity>.setEmailSelectAccountProviderView(
    state: EmailSelectAccountProviderState,
) {
    setContent {
        EmailSelectAccountProviderView(
            state = state,
            onLearnMoreClick = EnsureNeverCalled(),
            onOidcDetails = { lambdaError() },
            onNeedLoginPassword = EnsureNeverCalled(),
            onCreateAccountContinue = { lambdaError() },
        )
    }
}
