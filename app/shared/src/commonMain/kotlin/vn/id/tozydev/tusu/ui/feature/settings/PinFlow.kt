package vn.id.tozydev.tusu.ui.feature.settings

import vn.id.tozydev.tusu.ui.component.pin.PinEntry

/** The PIN dialog of the privacy page: what it is for and what has been typed. */
data class PinFlow(val purpose: PinPurpose, val entry: PinEntry)
