package io.element.android.features.login.impl.resolver

import io.element.android.appconfig.AuthenticationConfig
import io.element.android.libraries.core.coroutine.CoroutineDispatchers
import io.element.android.tests.testutils.simulateLongTask

class FakeEmailResolver(
    dispatchers: CoroutineDispatchers,
    val setResolveResult: (String) -> HomeserverData = { HomeserverData(AuthenticationConfig.MATRIX_ORG_URL) },
): EmailResolver(dispatchers) {
    override suspend fun resolve(email: String): HomeserverData = simulateLongTask {
        return setResolveResult(email)
    }
}
