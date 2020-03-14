/**
 * Copyright (C) 2018 Digital Tectonics
 *
 * This application is the private property of Digital Tectonics
 * Any distribution of this software is unlawful and prohibited.
 */
package com.digital_tectonics.eveminingtimer.manager

/**
 * AdManager
 *
 * @author Daniel Randall on 11/3/18.
 */
class AdManager private constructor() {

    private val mCache: MutableMap<String, String> = mutableMapOf()

    init {
        /*
        *  every time init is called increment instance count
        *  just in case somehow we break singleton rule, this will be
        *  called more than once and myInstancesCount > 1 == true
        */
        ++myInstancesCount
    }


    companion object {
        //Debuggable field to check instance count
        var myInstancesCount = 0;
        private val mInstance: AdManager = AdManager()

        @Synchronized
        fun getInstance(): AdManager {
            return mInstance
        }
    }

    /*
     * Put a key and corresponding value in a map of String, String
     */
    fun put(key: String, value: String) {
        when {
            !key.isEmpty() -> mCache.put(key, value)
            else -> throw IllegalArgumentException("Key cannot be empty")
        }
    }

    /*
     * retrieves a string value for a corresponding key
     * if this key is previously not inserted using put(..., ...) above
     * it will return null
     */
    fun get(key: String): String? {
        when {
            mCache.containsKey(key) -> return mCache.get(key)
            else -> return null
        }
    }
}