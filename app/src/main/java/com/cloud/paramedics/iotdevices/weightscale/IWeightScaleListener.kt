package com.cloud.paramedics.iotdevices.weightscale

/**
 * Listener interface for receiving weight scale measurement events.
 *
 * @method loader Invoked to show or hide progress while measuring.
 * @method weightValue Callback with the measured weight value as a String.
 */
interface IWeightScaleListener {

    fun loader(isLoading:Boolean)
    fun weightValue(weight:String)
}