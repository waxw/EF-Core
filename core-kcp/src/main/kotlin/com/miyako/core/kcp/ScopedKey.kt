package com.miyako.core.kcp

@Target(AnnotationTarget.PROPERTY, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
annotation class ScopedKey(val key: String)

/** The key provided by [ScopedKey] on the enclosing function, lambda, or property. */
val scopedKey: String
  get() = error("scopedKey requires the EF-Core compiler plugin and an enclosing @ScopedKey declaration")
