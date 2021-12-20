/**
 * Copyright (C) 2019 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes

/**
 * Extensions
 *
 * @author Daniel Randall on 4/5/2019
 */
fun ViewGroup.inflate(@LayoutRes layoutRes: Int, attachToRoot: Boolean = false): View {
    return LayoutInflater.from(context).inflate(layoutRes, this, attachToRoot)
}

/**
 * Unwraps the [Activity] backing this [Context] if available. This is typically useful for
 * [View] instances, as they typically return an instance of [ContextWrapper] from [View.getContext]
 *
 * This property will return null for [Service] and [Application] backed [ContextWrapper]
 * instances as you would expect.
 */
val Context.unwrapActivity: Activity?
    get() {
        var wrapped = this
        while (wrapped is ContextWrapper)
            if (wrapped is Activity) return wrapped
            else wrapped = wrapped.baseContext
        return null
    }

inline fun <reified T : Context> Context.findBaseContext(): T? {
    var ctx: Context? = this
    do {
        if (ctx is T) {
            return ctx
        }
        if (ctx is ContextWrapper) {
            ctx = ctx.baseContext
        }
    } while (ctx != null)

    // If we reach here, there's not an Context of type T in our Context hierarchy
    return null
}
