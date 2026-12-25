package com.k1at3s.dpimobile.util

import com.journeyapps.barcodescanner.CaptureActivity

/**
 * QR scanner activity locked to portrait. The library's default CaptureActivity follows the
 * sensor, which opened the camera preview sideways on some devices.
 */
class PortraitCaptureActivity : CaptureActivity()
