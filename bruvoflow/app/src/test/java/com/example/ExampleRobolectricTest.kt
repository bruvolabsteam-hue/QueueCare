package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.RoleMode
import com.example.repository.BruvoFlowRepositoryImpl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BruvoFlow", appName)
  }

  @Test
  fun `verify repository state and token advance`() {
    val repo = BruvoFlowRepositoryImpl()
    val initialState = repo.state.value
    assertEquals(14, initialState.userToken)
    assertEquals(11, initialState.currentServingToken)
    assertEquals(RoleMode.PATIENT, initialState.currentRole)

    repo.advanceToken()
    val nextState = repo.state.value
    assertEquals(12, nextState.currentServingToken)
    assertNotNull(nextState.currentServingPatient)
    assertTrue(nextState.notifications.isNotEmpty())
  }
}
