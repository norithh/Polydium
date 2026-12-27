package org.polyfrost.polydium.client

@Target(AnnotationTarget.FIELD)
annotation class Switch(val title: String, val description: String = "")

@Target(AnnotationTarget.FIELD)
annotation class Slider(val title: String, val description: String = "", val min: Float, val max: Float, val step: Float)
