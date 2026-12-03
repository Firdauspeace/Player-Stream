package com.playerstream.app.apps

import com.playerstream.app.apps.StreamApp.MAPS
import com.playerstream.app.apps.StreamApp.NETFLIX
import com.playerstream.app.apps.StreamApp.YOUTUBE
import org.junit.Assert.assertEquals
import org.junit.Test

class SplitPairTest {
    @Test fun pickingOtherSideSwaps() = assertEquals(SplitPair(YOUTUBE, MAPS), SplitPair(MAPS, YOUTUBE).withLeft(YOUTUBE))
    @Test fun pickingOtherSideSwapsRight() = assertEquals(SplitPair(YOUTUBE, MAPS), SplitPair(MAPS, YOUTUBE).withRight(MAPS))
    @Test fun pickingNewAppReplaces() = assertEquals(SplitPair(MAPS, NETFLIX), SplitPair(MAPS, YOUTUBE).withRight(NETFLIX))
    @Test fun pickingSameSideIsNoOp() = assertEquals(SplitPair(MAPS, YOUTUBE), SplitPair(MAPS, YOUTUBE).withLeft(MAPS))
}
