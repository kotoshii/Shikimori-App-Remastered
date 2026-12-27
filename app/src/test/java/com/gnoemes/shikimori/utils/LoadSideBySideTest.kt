package com.gnoemes.shikimori.utils

import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.exceptions.CompositeException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.concurrent.TimeUnit

class LoadSideBySideTest {

    @Test
    fun `the answers keep the order of the items`() {
        val loaded = Observable.range(1, 4).loadSideBySide { Single.just(it * 10).delay(50L - it * 10, TimeUnit.MILLISECONDS) }
        assertEquals(listOf(10, 20, 30, 40), loaded.blockingGet())
    }

    @Test
    fun `an error comes as it is`() {
        val loaded = Observable.range(1, 2).loadSideBySide { if (it == 2) Single.error(IllegalStateException()) else Single.just(it) }
        assertThrows(IllegalStateException::class.java) { loaded.blockingGet() }
    }

    //what RxJava makes of two errors at the same moment, which a test cannot bring about each time
    @Test
    fun `of joined errors the first one comes`() {
        val loaded = Observable.just(1).loadSideBySide { Single.error<Int>(CompositeException(IllegalStateException(), IllegalArgumentException())) }
        assertThrows(IllegalStateException::class.java) { loaded.blockingGet() }
    }
}
