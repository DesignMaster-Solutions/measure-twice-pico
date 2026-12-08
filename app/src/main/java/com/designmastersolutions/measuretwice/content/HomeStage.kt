package com.designmastersolutions.measuretwice.content

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

private val STONE = Color(0xFFE8E4DC)
private val LINE = Color(0xFF1F6FEB)
private val AMBER = Color(0xFFD97706)
private val OK = Color(0xFF15803D)
private val MARK = Color(0xFFFFF28C)

/** Slab top seen from above: the emulator fallback for the slab that scene understanding will find. */
@Composable
fun HomeStage() {
    val plan = SharedPlan.plan
    val sinkIndex = plan.sinkIndex
    val sink = plan.sink
    val pos = plan.pos
    val walk = plan.walk
    fun update(p: Plan) { SharedPlan.plan = p }
    val rails = railsFor(sink, pos.x, pos.z)
    val shopMin = SHOP_MIN_DEFAULT
    val context = LocalContext.current
    val positioning = walk.phase == Phase.POSITIONING
    fun nudge(dx: Double, dz: Double) { if (positioning) update(plan.copy(pos = clampPosition(sink, pos.x + dx, pos.z + dz))) }

    Column(
        Modifier.width(900.dp).background(Color(0xFF14161A), RoundedCornerShape(24.dp)).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Measure Twice · vanity top 122 x 56 cm", color = Color.White, fontSize = 26.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SINKS.forEachIndexed { i, s ->
                Column(
                    Modifier.background(if (i == sinkIndex) LINE else Color(0xFF2A2E35), RoundedCornerShape(12.dp))
                        .clickable(enabled = positioning) { update(plan.selectSink(i)) }.padding(14.dp),
                ) {
                    Text(s.name, color = Color.White, fontSize = 20.sp)
                    Text("${s.w.toInt()} x ${s.h.toInt()} cm · ${s.inches}", color = Color(0xFFC9D1D9), fontSize = 16.sp)
                }
            }
        }
        Box(Modifier.fillMaxWidth().aspectRatio((SLAB_W / SLAB_D).toFloat())) {
            Canvas(Modifier.fillMaxWidth().aspectRatio((SLAB_W / SLAB_D).toFloat())) {
                val k = size.width / SLAB_W.toFloat()
                fun px(x: Double) = ((x + SLAB_W / 2) * k).toFloat()
                fun pz(z: Double) = ((z + SLAB_D / 2) * k).toFloat()
                drawRect(STONE)
                val tl = Offset(px(pos.x - sink.w / 2), pz(pos.z - sink.h / 2))
                val sz = Size((sink.w * k).toFloat(), (sink.h * k).toFloat())
                if (sink.shape == SinkShape.OVAL) drawOval(LINE, tl, sz, style = Stroke(4f))
                else drawRoundRect(LINE, tl, sz, androidx.compose.ui.geometry.CornerRadius((sink.radius * k).toFloat()), Stroke(4f))
                drawCircle(LINE, (FAUCET_DIAMETER / 2 * k).toFloat(), Offset(px(pos.x), pz(pos.z - faucetOffset(sink))), style = Stroke(3f))
                markPoints(sink).forEachIndexed { i, m ->
                    val c = Offset(px(pos.x + m.x), pz(pos.z + m.z))
                    when (markState(walk, i)) {
                        MarkState.DONE -> drawCircle(OK, 9f, c)
                        MarkState.CURRENT -> { drawCircle(MARK, 18f, c); drawCircle(Color.Black, 18f, c, style = Stroke(3f)) }
                        MarkState.PENDING -> drawCircle(Color.Black, 5f, c)
                    }
                }
            }
        }
        Slab3D(sink, pos, walk)
        val railColor = { v: Double -> if (v < shopMin - 1e-6) AMBER else OK }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            listOf("Front" to rails.front, "Back" to rails.back, "Left" to rails.left, "Right" to rails.right).forEach { (n, v) ->
                Text("$n ${fmt(v)} cm", color = railColor(v), fontSize = 20.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Left 1 cm" to { nudge(-1.0, 0.0) }, "Right 1 cm" to { nudge(1.0, 0.0) },
                "Back 1 cm" to { nudge(0.0, -1.0) }, "Front 1 cm" to { nudge(0.0, 1.0) },
                "Center" to { update(plan.copy(pos = clampPosition(sink, 0.0, pos.z))) }).forEach { (label, act) ->
                Text(label, color = Color.White, fontSize = 18.sp,
                    modifier = Modifier.background(Color(0xFF2A2E35), RoundedCornerShape(10.dp)).clickable { act() }.padding(12.dp))
            }
        }
        val lockOk = canLock(rails, shopMin)
        val status = when (walk.phase) {
            Phase.POSITIONING -> if (lockOk) "Rails clear the ${fmt(shopMin)} cm shop minimum · " + summaryFor(rails, isCentered(rails, 0.5), 0)
                else "Front or back rail under the ${fmt(shopMin)} cm shop minimum: lock blocked"
            Phase.TRACING -> "Locked · mark ${walk.markIndex + 1} of 5: " + MARK_NAMES[if (sink.shape == SinkShape.OVAL) 1 else 0][walk.markIndex]
            Phase.DONE -> "Done · " + walk.summary()
        }
        Text(status, color = if (walk.phase != Phase.POSITIONING || lockOk) OK else AMBER, fontSize = 18.sp)
        val actions = when (walk.phase) {
            Phase.POSITIONING -> listOf("Lock" to { update(plan.copy(walk = walk.lock(rails, isCentered(rails, 0.5), shopMin))) })
            Phase.TRACING -> listOf("Marked" to { update(plan.copy(walk = walk.marked())) }, "Unlock" to { update(plan.copy(walk = walk.unlock())) })
            Phase.DONE -> listOf("New layout" to { update(plan.copy(walk = Walk(), pos = startPosition(sink))) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val stageLabel = if (SharedPlan.stageOpen) "Close 1:1" else "On the stone 1:1"
            (actions + (stageLabel to { toggleStage(context) })).forEach { (label, act) ->
                val enabled = label != "Lock" || lockOk
                Text(label, color = if (enabled) Color.White else Color(0xFF6E7681), fontSize = 20.sp,
                    modifier = Modifier.background(if (enabled) LINE else Color(0xFF2A2E35), RoundedCornerShape(10.dp))
                        .clickable(enabled = enabled) { act() }.padding(horizontal = 20.dp, vertical = 12.dp))
            }
        }
        if (SharedPlan.stageOpen) {
            val top = SharedPlan.top
            Text(if (top != null) "1:1 slab on the ${top.semantic.lowercase()} top found ${fmt(top.aboveFloor * 100.0)} cm above the floor, turned ${fmt(top.yawDeg.toDouble())}° to its long edge"
                else "1:1 slab on the 86 cm default spot: no counter-height surface found yet", color = Color(0xFF9DA7B3), fontSize = 16.sp)
        }
    }
}

// Order matches markPoints(): rect corners front-left, front-right, back-right, back-left; oval front, right, back, left.
private val MARK_NAMES = listOf(
    listOf("front-left corner", "front-right corner", "back-right corner", "back-left corner", "faucet hole"),
    listOf("front of the oval", "right of the oval", "back of the oval", "left of the oval", "faucet hole"),
)
