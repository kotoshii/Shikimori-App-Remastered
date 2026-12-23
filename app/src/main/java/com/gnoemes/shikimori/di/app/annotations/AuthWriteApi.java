package com.gnoemes.shikimori.di.app.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import javax.inject.Qualifier;

/** The signed-in client for writes that must never be sent twice without the user's tap. */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthWriteApi {
}
