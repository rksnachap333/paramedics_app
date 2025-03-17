package com.cloud.paramedics.iotdevices.weightscale

interface IWeightScaleListener {

    fun loader(isLoading:Boolean)
    fun weightValue(weight:String)
}