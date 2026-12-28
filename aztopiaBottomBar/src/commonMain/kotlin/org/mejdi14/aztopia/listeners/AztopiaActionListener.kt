package org.mejdi14.aztopia.listeners

import org.mejdi14.aztopia.data.AztopiaItem
import org.mejdi14.core.bottombar.listener.BottomBarClickListener

/** Navigation callbacks follow the individual item's click and use its zero-based list index. */
interface AztopiaActionListener : BottomBarClickListener<AztopiaItem> {
    /** Reports the first, second or third expanded action as 1, 2 or 3, including in RTL. */
    fun onAnimatedCircularItemClickListener(index: Int)
}
