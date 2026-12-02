package com.pointchange.samplevideo.player

import org.videolan.libvlc.LibVLC

interface PlayerCore {
    val core: LibVLC
}