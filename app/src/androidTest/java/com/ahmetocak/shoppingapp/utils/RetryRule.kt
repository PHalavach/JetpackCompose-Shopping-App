package com.ahmetocak.shoppingapp.utils

import android.util.Log
import org.junit.AssumptionViolatedException
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class RetryRule(private val maxAttempts: Int = 2) : TestRule {

    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            var lastError: Throwable? = null
            for (attempt in 1..maxAttempts) {
                try {
                    base.evaluate()
                    if (attempt > 1) {
                        Log.w(TAG, "FLAKY: ${description.displayName} passed on attempt $attempt/$maxAttempts")
                    }
                    return
                } catch (e: AssumptionViolatedException) {
                    throw e
                } catch (e: Throwable) {
                    lastError = e
                    Log.e(TAG, "${description.displayName} failed on attempt $attempt/$maxAttempts", e)
                }
            }
            throw lastError!!
        }
    }

    private companion object {
        const val TAG = "RetryRule"
    }
}
