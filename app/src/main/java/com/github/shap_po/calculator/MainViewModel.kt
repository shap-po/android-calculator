package com.github.shap_po.calculator

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    val resultLiveData = MutableLiveData("0")
}