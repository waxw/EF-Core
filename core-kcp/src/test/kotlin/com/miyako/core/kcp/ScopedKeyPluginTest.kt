package com.miyako.core.kcp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val TIPS_KEY = "pref_should_show_tips"

private class Preferences {
  val values = mutableMapOf<String, Boolean>()
}

private class Profile {

  val map = mutableMapOf<String, Any>()

  @ScopedKey("profile_is_user")
  var isUser: Boolean
    get() {
      val s = 1 + 2
      return map[scopedKey] == true
    }
    set(value) {
      map.set(scopedKey, value)
    }


  fun change() {

  }
}

@ScopedKey("pref_should_show_creation_guide")
private var Preferences.shouldShowTxt2ImgGuide: Boolean
  get() = values[scopedKey] ?: false
  set(value) {
    values[scopedKey] = value
  }

@ScopedKey(TIPS_KEY)
private var Preferences.shouldShowTips: Boolean
  get() = values[scopedKey] ?: false
  set(value) {
    values[scopedKey] = value
  }

@ScopedKey("function_key")
private fun readFunctionKeys(): Pair<String, String> {
  val readLambdaKey = @ScopedKey("nested_lambda_key") { scopedKey }
  return run { scopedKey } to readLambdaKey()
}

class ScopedKeyPluginTest {
  @Test
  fun eachAccessorUsesItsAnnotatedKey() {
    val preferences = Preferences()
    val guideKey = "pref_should_show_creation_guide"

    assertFalse(preferences.shouldShowTxt2ImgGuide)
    assertFalse(preferences.shouldShowTips)

    preferences.values[guideKey] = true
    assertTrue(preferences.shouldShowTxt2ImgGuide)
    assertFalse(preferences.shouldShowTips)

    preferences.values[guideKey] = false
    preferences.values[TIPS_KEY] = true
    assertFalse(preferences.shouldShowTxt2ImgGuide)
    assertTrue(preferences.shouldShowTips)

    preferences.shouldShowTxt2ImgGuide = true
    preferences.shouldShowTips = false

    assertEquals(mapOf(guideKey to true, TIPS_KEY to false), preferences.values)
  }

  @Test
  fun functionAndLambdaUseTheirAnnotatedKeys() {
    val readLambdaKey = @ScopedKey("lambda_key") { scopedKey }

    assertEquals("function_key" to "nested_lambda_key", readFunctionKeys())
    assertEquals("lambda_key", readLambdaKey())
  }
}
