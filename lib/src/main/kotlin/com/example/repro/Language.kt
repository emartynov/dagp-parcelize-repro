package com.example.repro

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Language(val code: String, val name: String) : Parcelable
