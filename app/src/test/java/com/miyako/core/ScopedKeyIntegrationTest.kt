package com.miyako.core

import com.miyako.core.kcp.ScopedKey
import com.miyako.core.kcp.scopedKey
import org.junit.Assert.assertEquals
import org.junit.Test

private const val FUNCTION_KEY = "app_function_key"

class ScopedKeyIntegrationTest {
  @Test
  fun nestedLambdasResolveTheirKeys() {
    @ScopedKey(FUNCTION_KEY)
    fun readKeys(): List<String> {
      val readFunctionKey = { scopedKey }
      val readLambdaKey = @ScopedKey("app_nested_lambda_key") { scopedKey }
      return listOf(scopedKey, readFunctionKey(), readLambdaKey())
    }

    assertEquals(listOf(FUNCTION_KEY, FUNCTION_KEY, "app_nested_lambda_key"), readKeys())
  }

  @Test
  fun standaloneLambdaReadsItsKey() {
    val readKey = @ScopedKey("app_lambda_key") { scopedKey }

    assertEquals("app_lambda_key", readKey())
  }
}
