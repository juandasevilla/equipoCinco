package com.univalle.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Application class: starts Hilt's dependency container for the whole app. */
@HiltAndroidApp
class DogApp : Application()
