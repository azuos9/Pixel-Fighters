package com.pixelfighters.game

import android.app.Activity
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import kotlin.math.max

class MainActivity : Activity() {
    private var selectedCharacter = "CAPITÃO AMÉRICA"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 5894 or 1024 or 512
        setContentView(LoadingView(this))
        Handler(Looper.getMainLooper()).postDelayed({ showLobby() }, 1800)
    }

    private fun showLobby() {
        setContentView(LobbyView(this) { choice ->
            when (choice) {
                "play" -> setContentView(ModeView(this) { mode ->
                    if (mode == "ONLINE 1V1") {
                        setContentView(OnlineView(this) { showLobby() })
                    } else if (mode == "CONTRA IA") {
                        setContentView(DifficultyView(this, { difficulty ->
                            setContentView(FightView(this, "CONTRA IA|$difficulty", selectedCharacter) { showLobby() })
                        }, { setContentView(ModeView(this) { next ->
                            setContentView(FightView(this, next) { showLobby() })
                        }) }))
                    } else setContentView(FightView(this, mode, selectedCharacter) { showLobby() })
                })
                "character" -> setContentView(CharacterSelectView(this, selectedCharacter, { chosen ->
                    selectedCharacter = chosen
                    showLobby()
                }, { showLobby() }))
                "settings" -> setContentView(InfoView(this, "CONFIGURAÇÃO", "ÁUDIO: LIGADO\nCONTROLES: TOQUE", ::showLobby))
            }
        })
    }
}


private class LoadingView(context: android.content.Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private var progress = 0f
    private val animation = object : Runnable {
        override fun run() {
            progress = (progress + 0.035f).coerceAtMost(1f)
            invalidate()
            if (progress < 1f) handler.postDelayed(this, 45)
        }
    }
    init { handler.post(animation) }
    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawColor(Color.rgb(7, 11, 25))
        paint.color = Color.rgb(25, 39, 68)
        canvas.drawCircle(w*.5f, h*.42f, h*.28f, paint)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        paint.color = Color.rgb(255, 207, 65)
        paint.textSize = h*.095f
        canvas.drawText("UNIVERSO", w*.5f, h*.39f, paint)
        paint.color = Color.WHITE
        paint.textSize = h*.105f
        canvas.drawText("INFINITO", w*.5f, h*.51f, paint)
        paint.color = Color.LTGRAY
        paint.textSize = h*.027f
        canvas.drawText("PREPARANDO A ARENA...", w*.5f, h*.72f, paint)
        val left=w*.28f; val right=w*.72f; val top=h*.77f; val bottom=h*.805f
        paint.color=Color.rgb(35,45,65)
        canvas.drawRoundRect(RectF(left,top,right,bottom),18f,18f,paint)
        paint.color=Color.rgb(255,190,55)
        canvas.drawRoundRect(RectF(left,top,left+(right-left)*progress,bottom),18f,18f,paint)
        paint.color=Color.WHITE
        paint.textSize=h*.022f
        canvas.drawText((progress*100).toInt().toString()+"%",w*.5f,h*.86f,paint)
    }
    override fun onDetachedFromWindow() {
        handler.removeCallbacks(animation)
        super.onDetachedFromWindow()
    }
}

private class LobbyView(context: android.content.Context, val onChoice: (String) -> Unit) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private fun label(c:Canvas,s:String,x:Float,y:Float,size:Float,color:Int=Color.WHITE) {
        p.color=color; p.textSize=size; p.typeface=Typeface.create("sans-serif-black",Typeface.BOLD); p.textAlign=Paint.Align.CENTER
        c.drawText(s,x,y,p)
    }
    private fun panel(c:Canvas,l:Float,t:Float,r:Float,b:Float,color:Int) {
        p.color=color; c.drawRoundRect(RectF(l,t,r,b),24f,24f,p)
    }
    override fun onDraw(c:Canvas) {
        val w=width.toFloat(); val h=height.toFloat()
        c.drawColor(Color.rgb(9,13,27))
        p.color=Color.rgb(20,30,53); c.drawCircle(w*.5f,h*.34f,w*.42f,p)
        label(c,"VERSÃO 0.001.2",w*.5f,h*.075f,h*.027f,Color.LTGRAY)
        p.color=Color.rgb(55,68,96); c.drawCircle(w*.91f,h*.075f,h*.045f,p)
        label(c,"⚙",w*.91f,h*.091f,h*.055f)
        label(c,"UNIVERSO",w*.5f,h*.25f,h*.105f,Color.rgb(255,207,65))
        label(c,"INFINITO",w*.5f,h*.36f,h*.085f)
        label(c,"ESCOLHA UMA OPÇÃO",w*.5f,h*.51f,h*.033f,Color.LTGRAY)
        panel(c,w*.12f,h*.57f,w*.88f,h*.72f,Color.rgb(35,112,205))
        label(c,"PLAY GAME",w*.5f,h*.665f,h*.06f)
        panel(c,w*.12f,h*.76f,w*.88f,h*.91f,Color.rgb(108,65,166))
        label(c,"PERSONAGEM",w*.5f,h*.855f,h*.052f)
        label(c,"LUTE. EVOLUA. VENÇA.",w*.5f,h*.96f,h*.026f,Color.rgb(130,145,170))
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        if(e.action==MotionEvent.ACTION_DOWN) {
            val nx=e.x/width; val ny=e.y/height
            if(nx>.82f && ny<.14f) onChoice("settings")
            else if(nx in .10f.. .90f && ny in .55f.. .73f) onChoice("play")
            else if(nx in .10f.. .90f && ny in .74f.. .93f) onChoice("character")
        }
        return true
    }
}

private class CharacterSelectView(context: android.content.Context, private val selected: String, private val onSelect: (String) -> Unit, private val onBack: () -> Unit) : View(context) {
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    private var choice=selected
    private var downX=0f
    private var downY=0f
    private fun txt(c:Canvas,s:String,x:Float,y:Float,size:Float,color:Int=Color.WHITE) {
        p.color=color; p.textSize=size; p.typeface=Typeface.create("sans-serif-black",Typeface.BOLD); p.textAlign=Paint.Align.CENTER
        c.drawText(s,x,y,p)
    }
    override fun onDraw(c:Canvas) {
        val w=width.toFloat(); val h=height.toFloat()
        c.drawColor(Color.rgb(9,13,27))
        txt(c,"SELEÇÃO DE PERSONAGEM",w/2,h*.13f,h*.055f,Color.rgb(255,207,65))
        p.color=Color.rgb(25,37,64); c.drawRoundRect(RectF(w*.10f,h*.22f,w*.90f,h*.70f),24f,24f,p)
        p.color=Color.rgb(35,83,160); c.drawRoundRect(RectF(w*.39f,h*.40f,w*.61f,h*.61f),18f,18f,p)
        p.color=Color.rgb(205,45,52); c.drawRoundRect(RectF(w*.405f,h*.54f,w*.595f,h*.63f),8f,8f,p)
        p.color=Color.rgb(238,193,155); c.drawCircle(w*.50f,h*.34f,h*.055f,p)
        p.color=Color.rgb(25,57,112); c.drawArc(RectF(w*.445f,h*.285f,w*.555f,h*.36f),180f,180f,true,p)
        p.color=Color.WHITE; c.drawCircle(w*.50f,h*.34f,h*.012f,p)
        p.color=Color.rgb(205,45,52); c.drawCircle(w*.66f,h*.49f,h*.09f,p)
        p.color=Color.WHITE; c.drawCircle(w*.66f,h*.49f,h*.067f,p)
        p.color=Color.rgb(35,83,160); c.drawCircle(w*.66f,h*.49f,h*.045f,p)
        p.color=Color.WHITE; c.drawCircle(w*.66f,h*.49f,h*.019f,p)
        txt(c,choice,w*.5f,h*.76f,h*.05f)
        txt(c,"TOQUE NAS SETAS PARA TROCAR",w*.5f,h*.82f,h*.026f,Color.rgb(90,220,145))
        txt(c,"◀                         ▶",w*.5f,h*.86f,h*.04f,Color.rgb(255,207,65))
        p.color=Color.rgb(75,85,110); c.drawRoundRect(RectF(w*.20f,h*.87f,w*.80f,h*.95f),18f,18f,p)
        txt(c,"CONFIRMAR",w*.5f,h*.925f,h*.034f)
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        if(e.action==MotionEvent.ACTION_DOWN) {
            downX=e.x; downY=e.y
            return true
        }
        if(e.action==MotionEvent.ACTION_UP) {
            if(kotlin.math.abs(e.x-downX)>24f || kotlin.math.abs(e.y-downY)>24f) return true
            val nx=e.x/width; val ny=e.y/height
            if(ny in .80f.. .89f) {
                choice=when(choice) {
                    "CAPITÃO AMÉRICA" -> if(nx<.5f) "BATMAN" else "HOMEM DE FERRO"
                    "HOMEM DE FERRO" -> if(nx<.5f) "CAPITÃO AMÉRICA" else "BATMAN"
                    else -> if(nx<.5f) "HOMEM DE FERRO" else "CAPITÃO AMÉRICA"
                }
                invalidate()
            } else if(ny>=.89f && ny<.97f) onSelect(choice)
            else if(ny>=.97f) onBack()
        }
        return true
    }
}

private class ModeView(context: android.content.Context, val onMode: (String) -> Unit) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val w=width.toFloat(); val h=height.toFloat()
        c.drawColor(Color.rgb(13,17,34))
        p.color=Color.rgb(255,207,65); p.textSize=h*.075f; p.typeface=Typeface.DEFAULT_BOLD; p.textAlign=Paint.Align.CENTER
        c.drawText("MODO DE JOGO",w/2,h*.22f,p)
        p.color=Color.rgb(40,135,230); c.drawRoundRect(RectF(w*.15f,h*.38f,w*.85f,h*.55f),22f,22f,p)
        p.color=Color.WHITE; p.textSize=h*.05f; c.drawText("CONTRA IA",w/2,h*.485f,p)
        p.color=Color.rgb(115,75,175); c.drawRoundRect(RectF(w*.15f,h*.55f,w*.85f,h*.70f),22f,22f,p)
        p.color=Color.WHITE; c.drawText("TOURNAMENT",w/2,h*.645f,p)
        p.color=Color.rgb(35,155,125); c.drawRoundRect(RectF(w*.15f,h*.75f,w*.85f,h*.90f),22f,22f,p)
        p.color=Color.WHITE; c.drawText("ONLINE 1V1",w/2,h*.845f,p)
        p.color=Color.GRAY; p.textSize=h*.028f; c.drawText("ESCOLHA O MODO DE JOGO",w/2,h*.96f,p)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if(e.action==MotionEvent.ACTION_DOWN) {
            val y=e.y/height
            if(y in .35f.. .52f) onMode("CONTRA IA")
            else if(y in .54f.. .72f) onMode("TOURNAMENT")
            else if(y in .74f.. .92f) onMode("ONLINE 1V1")
        }
        return true
    }
}

private class OnlineView(context: android.content.Context, private val onBack: () -> Unit) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var notice = "SERVIDOR ONLINE AINDA NÃO CONECTADO"
    private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float, color: Int = Color.WHITE) {
        p.color = color
        p.textSize = size
        p.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        c.drawText(value, x, y, p)
    }
    private fun panel(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int) {
        p.color = color
        c.drawRoundRect(RectF(l,t,r,b),20f,20f,p)
    }
    override fun onDraw(c: Canvas) {
        val w=width.toFloat(); val h=height.toFloat()
        c.drawColor(Color.rgb(13,17,34))
        text(c,"ONLINE 1V1",w/2,h*.15f,h*.075f,Color.rgb(255,207,65))
        text(c,"JOGUE CONTRA OUTRA PESSOA",w/2,h*.23f,h*.032f,Color.LTGRAY)
        panel(c,w*.12f,h*.34f,w*.88f,h*.49f,Color.rgb(35,155,125))
        text(c,"CRIAR SALA",w/2,h*.425f,h*.05f)
        panel(c,w*.12f,h*.54f,w*.88f,h*.69f,Color.rgb(40,115,195))
        text(c,"ENTRAR COM CÓDIGO",w/2,h*.625f,h*.043f)
        text(c,notice,w/2,h*.77f,h*.027f,Color.rgb(255,190,90))
        text(c,"A conexão real será ativada após configurar",w/2,h*.82f,h*.025f,Color.LTGRAY)
        text(c,"o servidor de partidas.",w/2,h*.86f,h*.025f,Color.LTGRAY)
        panel(c,w*.28f,h*.91f,w*.72f,h*.98f,Color.rgb(75,85,110))
        text(c,"VOLTAR",w/2,h*.97f,h*.032f)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if(e.action==MotionEvent.ACTION_DOWN) {
            val y=e.y/height
            if(y>.89f) onBack()
            else if(y in .32f.. .71f) {
                notice = "MODO ONLINE EM PREPARAÇÃO"
                invalidate()
            }
        }
        return true
    }
}

private class DifficultyView(context: android.content.Context, val onDifficulty: (String) -> Unit, val onBack: () -> Unit) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val levels = listOf("Easy", "Normal", "Hard", "Impossible", "Grandmaster")
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        c.drawColor(Color.rgb(13, 17, 34))
        p.color = Color.rgb(255, 207, 65)
        p.textSize = h * .065f
        p.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        c.drawText("CHOOSE DIFFICULTY", w / 2, h * .17f, p)
        val colors = listOf(Color.rgb(55,155,95), Color.rgb(45,125,205), Color.rgb(190,135,45), Color.rgb(190,75,65), Color.rgb(125,65,175))
        levels.forEachIndexed { i, level ->
            val top = h * (.25f + i * .125f)
            p.color = colors[i]
            c.drawRoundRect(RectF(w*.16f, top, w*.84f, top+h*.095f), 20f, 20f, p)
            p.color = Color.WHITE
            p.textSize = h * .042f
            c.drawText(level, w/2, top+h*.062f, p)
        }
        p.color = Color.rgb(75,85,110)
        c.drawRoundRect(RectF(w*.25f,h*.91f,w*.75f,h*.985f),16f,16f,p)
        p.color = Color.WHITE
        p.textSize = h*.032f
        c.drawText("BACK",w/2,h*.96f,p)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN) {
            val y = e.y / height
            levels.forEachIndexed { i, level ->
                val top = .25f + i * .125f
                if (y >= top && y <= top + .095f && e.x/width in .14f.. .86f) {
                    onDifficulty(level)
                    return true
                }
            }
            if (y >= .90f) onBack()
        }
        return true
    }
}

private class InfoView(
    context: android.content.Context,
    private val heading: String,
    private val details: String,
    private val goBack: () -> Unit
) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        c.drawColor(Color.rgb(13, 17, 34))
        p.color = Color.rgb(255, 207, 65)
        p.textSize = h*.075f
        p.typeface = Typeface.DEFAULT_BOLD
        p.textAlign = Paint.Align.CENTER
        c.drawText(heading, w/2, h*.25f, p)
        p.color = Color.WHITE
        p.textSize = h*.045f
        val lines = details.split("\n")
        lines.forEachIndexed { i, line -> c.drawText(line, w/2, h*(.45f+i*.08f), p) }
        p.color = Color.rgb(40, 135, 230)
        c.drawRoundRect(RectF(w*.3f,h*.78f,w*.7f,h*.91f),18f,18f,p)
        p.color = Color.WHITE
        p.textSize = h*.045f
        c.drawText("VOLTAR", w/2, h*.865f, p)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN && e.y/height > .75f) goBack()
        return true
    }
}

private class FightView(context: android.content.Context, private val mode: String, private val playerCharacter: String = "CAPITÃO AMÉRICA", private val onExit: () -> Unit) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private val difficulty = mode.substringAfter("|", "Normal")
    private val attackInterval = when (difficulty) { "Easy" -> 150; "Normal" -> 110; "Hard" -> 80; "Impossible" -> 55; "Grandmaster" -> 35; else -> 110 }
    private val attackDamage = when (difficulty) { "Easy" -> 2f; "Normal" -> 4f; "Hard" -> 6f; "Impossible" -> 8f; "Grandmaster" -> 11f; else -> 4f }
    private var hp1 = 100f
    private var hp2 = 100f
    private var message = ""
    private var playerX = 0.25f
    private var enemyX = 0.75f
    private var jump = 0f
    private var jumpFrames = 0
    private var playerAttackFrames = 0
    private var enemyAttackFrames = 0
    private var enemyStun = 0
    private var blocking = false
    private var crouching = false
    private var stamina = 100f
    private var rechargeCooldown = 0
    private var rechargeFlash = 0
    private var powerFrames = 0
    private var lastMoveTap = 0L
    private var sprinting = false
    private val pressedControls = linkedMapOf<Int, String>()
    private var moveDirection = 0
    private var animationFrame = 0
    private var tick = 0
    private var paused = false
    private var round = 1
    private var wins = 0
    private var lastPlayerAttack = 0
    private val loop = object : Runnable {
        override fun run() {
            if (!paused) {
                tick++
                animationFrame++
                if (rechargeCooldown > 0) rechargeCooldown--
                if (rechargeFlash > 0) rechargeFlash--
                if (powerFrames > 0) powerFrames--
                if (stamina < 100f) stamina = (stamina + 0.16f).coerceAtMost(100f)
                // Movimento contínuo: permanece andando enquanto o dedo segura a direção.
                if (moveDirection != 0 && hp1 > 0f && hp2 > 0f) {
                    val speed = if (sprinting) 0.017f else 0.0095f
                    playerX = (playerX + moveDirection * speed).coerceIn(.04f, .96f)
                }
                if (jumpFrames > 0) {
                    jumpFrames--
                    val t = 1f - (jumpFrames / 36f)
                    jump = 112f * 4f * t * (1f - t)
                    if (jumpFrames == 0) jump = 0f
                }
                if (playerAttackFrames > 0) playerAttackFrames--
                if (enemyAttackFrames > 0) enemyAttackFrames--
                if (enemyStun > 0) enemyStun--
                val distance = kotlin.math.abs(enemyX - playerX)
                if (hp1 > 0 && hp2 > 0 && enemyStun == 0 && tick % 3 == 0) {
                    if (distance > .105f) {
                        enemyX += if (playerX > enemyX) .006f else -.006f
                        enemyX = enemyX.coerceIn(.07f, .93f)
                    } else if (tick % attackInterval == 0) {
                        enemyAttackFrames = 9
                        if (blocking) message = "DEFESA! BLOQUEIOU O ATAQUE"
                        else {
                            hp1 = max(0f, hp1 - attackDamage)
                            message = "A IA ($difficulty) ATACOU!"
                        }
                    }
                }
                if (hp2 <= 0 && mode == "TOURNAMENT" && wins < 2) {
                    wins++; round++; hp1 = 100f; hp2 = 100f; tick = 0
                    playerX = .25f; enemyX = .75f; message = "PRÓXIMA RODADA!"
                }
            }
            invalidate()
            handler.postDelayed(this, 33)
        }
    }
    init { handler.post(loop) }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int = Color.WHITE) {
        p.color = color; p.textSize = size; p.typeface = Typeface.create("sans-serif-black", Typeface.BOLD); p.textAlign = Paint.Align.CENTER
        c.drawText(s, x, y, p)
    }
    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int, radius: Float = 12f) {
        p.color = color; c.drawRoundRect(RectF(l,t,r,b),radius,radius,p)
    }
    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        p.shader = null; c.drawColor(Color.rgb(20,24,42))
        rect(c,0f,h*.68f,w,h,Color.rgb(48,54,72),0f)
        for (i in 0..8) { p.color=Color.rgb(67,75,96); c.drawLine(i*w/8,h*.68f,i*w/8,h,p) }
        text(c,"UNIVERSO INFINITO",w/2,h*.12f,h*.065f,Color.rgb(255,210,75))
        text(c,if(mode=="TOURNAMENT") "TORNEIO - RODADA $round/3" else "CONTRA IA - $difficulty",w*.5f,h*.31f,h*.032f,Color.LTGRAY)
        button(c,"II",w*.86f,h*.035f,w*.97f,h*.13f,Color.rgb(90,95,120))
        // Retratos nos cantos; HP em cima e stamina logo abaixo.
        portrait(c,w*.075f,h*.205f,h*.105f,playerCharacter,Color.rgb(55,145,255))
        portrait(c,w*.925f,h*.205f,h*.105f,"OPONENTE",Color.rgb(230,75,75))
        text(c,playerCharacter,w*.30f,h*.155f,h*.023f)
        text(c,"OPONENTE",w*.70f,h*.155f,h*.023f)
        val barL=w*.15f; val barR=w*.46f; val barW=barR-barL
        rect(c,barL,h*.18f,barR,h*.225f,Color.rgb(35,39,53),5f)
        rect(c,barL,h*.18f,barL+barW*hp1/100f,h*.225f,Color.rgb(55,220,105),5f)
        rect(c,barL,h*.235f,barR,h*.268f,Color.rgb(35,39,53),5f)
        rect(c,barL,h*.235f,barL+barW*stamina/100f,h*.268f,Color.rgb(45,175,245),5f)
        val enemyL=w*.54f; val enemyR=w*.85f; val enemyW=enemyR-enemyL
        rect(c,enemyL,h*.18f,enemyR,h*.225f,Color.rgb(35,39,53),5f)
        rect(c,enemyL,h*.18f,enemyL+enemyW*hp2/100f,h*.225f,Color.rgb(235,65,65),5f)
        rect(c,enemyL,h*.235f,enemyR,h*.268f,Color.rgb(35,39,53),5f)
        rect(c,enemyL,h*.235f,enemyL+enemyW*70f/100f,h*.268f,Color.rgb(45,175,245),5f)
        fighter(c,w*playerX,h*.66f,if(playerCharacter=="HOMEM DE FERRO") Color.rgb(190,55,45) else if(playerCharacter=="BATMAN") Color.rgb(48,53,70) else Color.rgb(55,145,255),jump,playerAttackFrames>0 || powerFrames>0,blocking,enemyX >= playerX,playerCharacter=="CAPITÃO AMÉRICA",playerCharacter)
        fighter(c,w*enemyX,h*.66f,Color.rgb(230,75,75),0f,enemyAttackFrames>0,false,playerX >= enemyX)
        
        // Direcional em cruz à esquerda; ações agrupadas à direita, como controles de jogo de luta mobile.
        roundControl(c,"◀",w*.035f,h*.865f,w*.155f,h*.985f,Color.rgb(55,90,150))
        roundControl(c,"▶",w*.205f,h*.865f,w*.325f,h*.985f,Color.rgb(55,90,150))
        roundControl(c,"↑",w*.12f,h*.735f,w*.24f,h*.855f,Color.rgb(130,85,190))
        roundControl(c,"↓",w*.12f,h*.88f,w*.24f,h*.999f,Color.rgb(85,105,130))
        roundControl(c,"DEF",w*.625f,h*.865f,w*.745f,h*.985f,Color.rgb(55,145,120))
        roundControl(c,"SOCO",w*.755f,h*.735f,w*.875f,h*.855f,Color.rgb(190,75,65))
        roundControl(c,"CHUTE",w*.855f,h*.865f,w*.975f,h*.985f,Color.rgb(190,125,45))
        roundControl(c,if(rechargeCooldown>0) "..." else "PODER",w*.755f,h*.88f,w*.875f,h*.999f,if(rechargeCooldown>0) Color.DKGRAY else Color.rgb(35,145,205))
        text(c,"SPRINT LIVRE",w*.5f,h*.805f,h*.019f,Color.LTGRAY)
        if(rechargeFlash>0) text(c,"PODER!",w*.5f,h*.37f,h*.03f,Color.CYAN)
        if (hp1 <= 0 || hp2 <= 0) text(c,if(hp2<=0) if(mode=="TOURNAMENT" && wins>=2) "CAMPEÃO!" else "VITÓRIA!" else "TENTE DE NOVO",w/2,h*.52f,h*.075f,Color.YELLOW)
        if(paused) {
            p.color=Color.argb(210,0,0,0); c.drawRect(0f,0f,w,h,p)
            text(c,"JOGO PAUSADO",w/2,h*.35f,h*.07f,Color.YELLOW)
            button(c,"CONTINUAR",w*.2f,h*.47f,w*.8f,h*.59f,Color.rgb(40,135,120))
            button(c,"REINICIAR",w*.2f,h*.63f,w*.8f,h*.75f,Color.rgb(40,135,230))
            button(c,"SAIR",w*.2f,h*.79f,w*.8f,h*.91f,Color.rgb(180,65,65))
        }
    }
    private fun portrait(c:Canvas,cx:Float,cy:Float,size:Float,character:String,accent:Int) {
        val captain=character=="CAPITÃO AMÉRICA"
        p.color=Color.rgb(8,15,29); c.drawRect(cx-size,cy-size,cx+size,cy+size,p)
        p.color=accent; c.drawRect(cx-size+3,cy-size+3,cx+size-3,cy+size-3,p)
        p.color=Color.rgb(238,190,150); c.drawRect(cx-size*.48f,cy-size*.43f,cx+size*.48f,cy+size*.42f,p)
        p.color=Color.rgb(20,24,35); c.drawRect(cx-size*.5f,cy-size*.52f,cx+size*.5f,cy-size*.30f,p)
        c.drawRect(cx-size*.5f,cy-size*.4f,cx-size*.28f,cy-size*.12f,p); c.drawRect(cx+size*.28f,cy-size*.4f,cx+size*.5f,cy-size*.12f,p)
        p.color=Color.WHITE; c.drawRect(cx-size*.3f,cy-size*.1f,cx-size*.12f,cy-size*.02f,p); c.drawRect(cx+size*.12f,cy-size*.1f,cx+size*.3f,cy-size*.02f,p)
        p.color=if(character=="HOMEM DE FERRO") Color.rgb(190,55,45) else if(character=="BATMAN") Color.rgb(25,28,40) else if(captain) Color.rgb(205,45,52) else Color.rgb(35,45,65)
        c.drawRect(cx-size*.45f,cy+size*.43f,cx+size*.45f,cy+size*.62f,p)
        if(captain) { p.color=Color.WHITE; c.drawRect(cx-size*.1f,cy+size*.46f,cx+size*.1f,cy+size*.6f,p); p.color=Color.rgb(35,83,160); c.drawRect(cx-size*.045f,cy+size*.49f,cx+size*.045f,cy+size*.57f,p) }
        if(character=="HOMEM DE FERRO") { p.color=Color.rgb(225,180,65); c.drawRect(cx-size*.5f,cy-size*.48f,cx+size*.5f,cy-size*.28f,p); p.color=Color.CYAN; c.drawRect(cx-size*.3f,cy-size*.08f,cx-size*.1f,cy,p); c.drawRect(cx+size*.1f,cy-size*.08f,cx+size*.3f,cy,p) }
        if(character=="BATMAN") { p.color=Color.rgb(18,20,28); c.drawRect(cx-size*.45f,cy-size*.58f,cx-size*.18f,cy-size*.32f,p); c.drawRect(cx+size*.18f,cy-size*.58f,cx+size*.45f,cy-size*.32f,p); p.color=Color.YELLOW; c.drawRect(cx-size*.3f,cy-size*.1f,cx-size*.1f,cy-size*.04f,p); c.drawRect(cx+size*.1f,cy-size*.1f,cx+size*.3f,cy-size*.04f,p) }
    }
    private fun fighter(c: Canvas,x:Float,base:Float,color:Int,j:Float,attacking:Boolean,guarding:Boolean,facingRight:Boolean,captain:Boolean=false,character:String="") {
        val u=height/480f
        val player=kotlin.math.abs(x-width*playerX)<2f
        val duck=player && crouching
        val bob=if(j==0f && !duck && animationFrame%24<12) 2f*u else 0f
        val y=base-j+bob+(if(duck) 12f*u else 0f)
        val d=if(facingRight) 1f else -1f
        val skin=Color.rgb(239,174,143)
        val skinLight=Color.rgb(255,207,174)
        val skinShade=Color.rgb(177,105,91)
        val ink=Color.rgb(17,15,27)
        val hair=Color.rgb(27,23,38)
        val hairLight=Color.rgb(66,57,79)
        val gi=Color.rgb(29,27,39)
        val giHi=Color.rgb(58,53,70)
        val pants=if(character=="BATMAN") Color.rgb(39,43,59) else Color.rgb(37,34,48)
        val pantsShade=Color.rgb(24,23,35)
        val red=Color.rgb(183,37,57)
        val wrap=Color.rgb(231,232,239)
        fun px(l:Float,t:Float,r:Float,b:Float,col:Int) { p.color=col; c.drawRect(l,t,r,b,p) }
        val walk=if(j==0f && !duck && animationFrame%18<9) 5f*u else if(j==0f && !duck) -5f*u else 0f
        val armSwing=if(j==0f && !duck && animationFrame%18<9) 4f*u else -4f*u
        val punch=if(attacking) 1f else 0f
        // Sombra e botas claras, seguindo a silhueta da folha de referência.
        px(x-36*u,base+2*u,x+36*u,base+9*u,Color.argb(105,0,0,0))
        px(x-19*u+walk,y-25*u,x-3*u+walk,y+1*u,ink)
        px(x-17*u+walk,y-23*u,x-6*u+walk,y-2*u,pants)
        px(x+3*u-walk,y-25*u,x+19*u-walk,y+1*u,ink)
        px(x+6*u-walk,y-23*u,x+16*u-walk,y-2*u,pants)
        // Botas e caneleiras em blocos brancos.
        px(x-22*u+walk,y-8*u,x-2*u+walk,y+3*u,ink)
        px(x-20*u+walk,y-7*u,x-4*u+walk,y+1*u,wrap)
        px(x+2*u-walk,y-8*u,x+23*u-walk,y+3*u,ink)
        px(x+4*u-walk,y-7*u,x+21*u-walk,y+1*u,wrap)
        // Calça larga escura com joelhos e dobras em pixel.
        px(x-23*u,y-77*u,x+23*u,y-22*u,ink)
        px(x-20*u,y-74*u,x+20*u,y-25*u,pants)
        px(x-19*u+walk*.35f,y-64*u,x-6*u+walk*.35f,y-32*u,pantsShade)
        px(x+6*u-walk*.35f,y-64*u,x+19*u-walk*.35f,y-32*u,pantsShade)
        px(x-15*u,y-54*u,x-7*u,y-49*u,giHi)
        px(x+7*u,y-57*u,x+15*u,y-52*u,giHi)
        // Faixa vermelha na cintura.
        px(x-22*u,y-82*u,x+22*u,y-72*u,ink)
        px(x-20*u,y-80*u,x+20*u,y-74*u,red)
        px(x-4*u,y-79*u,x+4*u,y-73*u,Color.rgb(238,78,83))
        // Tronco com ombros largos e uniforme escuro; o recorte preserva braços expostos.
        px(x-27*u,y-133*u,x+27*u,y-78*u,ink)
        px(x-23*u,y-130*u,x+23*u,y-82*u,gi)
        px(x-28*u,y-127*u,x-16*u,y-111*u,ink)
        px(x+16*u,y-127*u,x+28*u,y-111*u,ink)
        px(x-24*u,y-125*u,x-17*u,y-114*u,giHi)
        px(x+17*u,y-125*u,x+24*u,y-114*u,giHi)
        // Gola em V e linhas de tecido para dar volume ao peitoral.
        px(x-8*u,y-132*u,x+8*u,y-115*u,ink)
        px(x-5*u,y-129*u,x+5*u,y-116*u,skin)
        px(x-15*u,y-112*u,x-3*u,y-106*u,giHi)
        px(x+3*u,y-112*u,x+15*u,y-106*u,giHi)
        px(x-3*u,y-112*u,x+3*u,y-92*u,ink)
        px(x-13*u,y-100*u,x-3*u,y-95*u,giHi)
        px(x+3*u,y-100*u,x+13*u,y-95*u,giHi)
        px(x-17*u,y-88*u,x+17*u,y-82*u,ink)
        // Braços musculosos, com faixas claras nos punhos.
        if(guarding) {
            px(x-d*27*u,y-128*u,x-d*9*u,y-108*u,ink)
            px(x-d*24*u,y-124*u,x-d*12*u,y-111*u,skin)
            px(x+d*9*u,y-133*u,x+d*29*u,y-113*u,ink)
            px(x+d*12*u,y-129*u,x+d*25*u,y-116*u,skinLight)
            px(x-d*26*u,y-111*u,x-d*10*u,y-104*u,wrap)
            px(x+d*12*u,y-116*u,x+d*29*u,y-109*u,wrap)
        } else if(attacking) {
            px(x+d*16*u,y-125*u,x+d*36*u,y-108*u,ink)
            px(x+d*19*u,y-122*u,x+d*34*u,y-111*u,skin)
            px(x+d*32*u,y-116*u,x+d*55*u,y-101*u,ink)
            px(x+d*35*u,y-113*u,x+d*52*u,y-104*u,skinLight)
            px(x+d*50*u,y-117*u,x+d*66*u,y-99*u,skin)
            px(x+d*17*u,y-108*u,x+d*31*u,y-102*u,wrap)
        } else {
            px(x-d*30*u,y-125*u+armSwing,x-d*17*u,y-99*u+armSwing,ink)
            px(x-d*27*u,y-121*u+armSwing,x-d*19*u,y-102*u+armSwing,skin)
            px(x-d*32*u,y-103*u+armSwing,x-d*17*u,y-91*u+armSwing,ink)
            px(x-d*29*u,y-101*u+armSwing,x-d*19*u,y-94*u+armSwing,skinLight)
            px(x-d*31*u,y-95*u+armSwing,x-d*16*u,y-89*u+armSwing,wrap)
            px(x+d*17*u,y-125*u-armSwing,x+d*30*u,y-99*u-armSwing,ink)
            px(x+d*19*u,y-121*u-armSwing,x+d*28*u,y-102*u-armSwing,skin)
            px(x+d*19*u,y-103*u-armSwing,x+d*34*u,y-91*u-armSwing,ink)
            px(x+d*22*u,y-101*u-armSwing,x+d*31*u,y-94*u-armSwing,skinLight)
            px(x+d*18*u,y-95*u-armSwing,x+d*33*u,y-89*u-armSwing,wrap)
        }
        // Pescoço e cabeça.
        px(x-9*u,y-146*u,x+9*u,y-127*u,ink)
        px(x-6*u,y-143*u,x+6*u,y-128*u,skin)
        px(x-17*u,y-174*u,x+17*u,y-139*u,ink)
        px(x-13*u,y-170*u,x+13*u,y-143*u,skin)
        px(x-10*u,y-167*u,x+10*u,y-148*u,skinLight)
        px(x+d*4*u,y-159*u,x+d*11*u,y-154*u,ink)
        px(x+d*5*u,y-160*u,x+d*8*u,y-157*u,Color.WHITE)
        px(x+d*7*u,y-148*u,x+d*13*u,y-145*u,skinShade)
        // Cabelo em pontas, inspirado no visual da referência sem copiar um personagem específico.
        px(x-19*u,y-179*u,x+15*u,y-166*u,hair)
        px(x-22*u,y-174*u,x-11*u,y-158*u,hair)
        px(x-15*u,y-185*u,x-4*u,y-171*u,hair)
        px(x-5*u,y-190*u,x+6*u,y-171*u,hair)
        px(x+5*u,y-184*u,x+19*u,y-166*u,hair)
        px(x+13*u,y-177*u,x+23*u,y-164*u,hair)
        px(x-13*u,y-178*u,x-5*u,y-173*u,hairLight)
        px(x+1*u,y-184*u,x+8*u,y-179*u,hairLight)
        // Elementos próprios dos personagens continuam reconhecíveis.
        if(character=="HOMEM DE FERRO") {
            px(x-17*u,y-174*u,x+17*u,y-140*u,Color.rgb(177,45,39))
            px(x-11*u,y-160*u,x-3*u,y-155*u,Color.CYAN)
            px(x+3*u,y-160*u,x+11*u,y-155*u,Color.CYAN)
            px(x-7*u,y-111*u,x+7*u,y-99*u,Color.CYAN)
            px(x-18*u,y-130*u,x+18*u,y-124*u,Color.rgb(211,164,55))
        } else if(character=="BATMAN") {
            px(x-17*u,y-183*u,x-7*u,y-161*u,ink)
            px(x+7*u,y-183*u,x+17*u,y-161*u,ink)
            px(x-13*u,y-158*u,x-4*u,y-154*u,Color.YELLOW)
            px(x+4*u,y-158*u,x+13*u,y-154*u,Color.YELLOW)
            px(x-29*u,y-82*u,x-17*u,y+1*u,ink)
            px(x+17*u,y-82*u,x+29*u,y+1*u,ink)
        } else if(captain) {
            px(x-d*39*u,y-112*u,x-d*23*u,y-95*u,Color.WHITE)
            px(x-d*36*u,y-109*u,x-d*26*u,y-98*u,Color.rgb(205,45,52))
            px(x-d*33*u,y-106*u,x-d*29*u,y-101*u,Color.rgb(35,83,160))
        }
    }
    private fun roundControl(c:Canvas,s:String,l:Float,t:Float,r:Float,b:Float,color:Int) {
        val cx=(l+r)/2f; val cy=(t+b)/2f
        val radius=minOf((r-l)/2f,(b-t)/2f)*.88f
        val key=when(s) {
            "◀" -> "LEFT"; "▶" -> "RIGHT"; "↑" -> "JUMP"; "↓" -> "CROUCH"
            "DEF" -> "BLOCK"; "SOCO" -> "PUNCH"; "CHUTE" -> "KICK"; "PODER" -> "POWER"
            else -> ""
        }
        val active=key.isNotEmpty() && pressedControls.values.contains(key)
        val scale=if(active) .92f else 1f
        val rr=radius*scale
        // Botão arcade original: aro metálico, borda escura, face colorida e brilho superior.
        p.color=Color.rgb(5,9,18); c.drawRoundRect(RectF(cx-rr-4f,cy-rr+5f,cx+rr+4f,cy+rr+7f),rr*.42f,rr*.42f,p)
        p.color=Color.rgb(255,205,65); c.drawRoundRect(RectF(cx-rr-3f,cy-rr-3f,cx+rr+3f,cy+rr+3f),rr*.42f,rr*.42f,p)
        p.color=Color.rgb(24,31,48); c.drawRoundRect(RectF(cx-rr,cy-rr,cx+rr,cy+rr),rr*.40f,rr*.40f,p)
        p.color=if(active) Color.rgb(235,235,245) else color
        c.drawRoundRect(RectF(cx-rr+5f,cy-rr+5f,cx+rr-5f,cy+rr-5f),rr*.36f,rr*.36f,p)
        p.color=Color.argb(if(active) 105 else 65,255,255,255)
        c.drawRoundRect(RectF(cx-rr*.55f,cy-rr*.72f,cx+rr*.55f,cy-rr*.48f),rr*.12f,rr*.12f,p)
        text(c,s,cx,cy+height*(if(s.length>3) .008f else .012f),if(s.length>3) height*.018f else height*.032f,Color.WHITE)
    }
    private fun button(c:Canvas,s:String,l:Float,t:Float,r:Float,b:Float,color:Int) {
        rect(c,l,t,r,b,color,18f); text(c,s,(l+r)/2,(t+b)/2+10f,height*.031f)
    }
    private fun attack(damage: Float, label: String) {
        if (tick - lastPlayerAttack < 13) return
        lastPlayerAttack = tick
        val dir = if (enemyX >= playerX) 1f else -1f
        val distance = kotlin.math.abs(enemyX - playerX)
        // Mira assistida: vira para o oponente e avança um pouco ao atacar.
        if (distance > .115f) playerX = (playerX + dir * minOf(.018f, distance - .105f)).coerceIn(.04f,.96f)
        playerAttackFrames = 12
        if (kotlin.math.abs(enemyX - playerX) <= .105f) {
            hp2 = max(0f, hp2 - damage)
            enemyStun = 15
            enemyX = (enemyX + dir*.035f).coerceIn(.04f,.96f)
            message = ""
        } else message = ""
    }
    private fun controlAt(x:Float,y:Float):String? {
        fun hit(cx:Float,cy:Float)=kotlin.math.abs(x-cx)<.075f && kotlin.math.abs(y-cy)<.09f
        return when {
            hit(.095f,.925f) -> "LEFT"
            hit(.265f,.925f) -> "RIGHT"
            hit(.18f,.795f) -> "JUMP"
            hit(.18f,.94f) -> "CROUCH"
            hit(.685f,.925f) -> "BLOCK"
            hit(.815f,.795f) -> "PUNCH"
            hit(.915f,.925f) -> "KICK"
            hit(.815f,.94f) -> "POWER"
            else -> null
        }
    }
    private fun updateHeldControls() {
        val direction=pressedControls.values.lastOrNull { it=="LEFT" || it=="RIGHT" }
        moveDirection=when(direction) { "LEFT" -> -1; "RIGHT" -> 1; else -> 0 }
        blocking=pressedControls.values.contains("BLOCK")
        crouching=pressedControls.values.contains("CROUCH")
        if(moveDirection==0) sprinting=false
    }
    private fun pressControl(pointerId:Int,x:Float,y:Float) {
        val control=controlAt(x,y) ?: return
        pressedControls[pointerId]=control
        when(control) {
            "LEFT","RIGHT" -> {
                val now=System.currentTimeMillis()
                sprinting=now-lastMoveTap in 1..330
                lastMoveTap=now
            }
            "JUMP" -> if(jumpFrames==0) jumpFrames=36
            "PUNCH" -> attack(10f,"SOCO!")
            "KICK" -> attack(16f,"CHUTE!")
            "POWER" -> if(stamina>=25f && rechargeCooldown==0) {
                stamina-=25f; powerFrames=18; rechargeCooldown=28; rechargeFlash=18
                if(kotlin.math.abs(enemyX-playerX)<.30f) { hp2=max(0f,hp2-24f); enemyStun=25 }
            }
        }
        updateHeldControls()
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val action=e.actionMasked
        val index=e.actionIndex
        val x=e.getX(index)/width
        val y=e.getY(index)/height
        if(action==MotionEvent.ACTION_DOWN && !paused && y<.16f && x>.82f) {
            paused=true; pressedControls.clear(); updateHeldControls(); invalidate(); return true
        }
        if(action==MotionEvent.ACTION_DOWN && paused) {
            when {
                y in .45f.. .61f -> paused=false
                y in .61f.. .77f -> {
                    hp1=100f; hp2=100f; tick=0; playerX=.25f; enemyX=.75f
                    jump=0f; jumpFrames=0; wins=0; round=1; message=""; paused=false
                    pressedControls.clear(); updateHeldControls()
                }
                y>.77f -> { onExit(); return true }
            }
            invalidate(); return true
        }
        if(!paused && hp1>0f && hp2>0f) {
            when(action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                    pressControl(e.getPointerId(index),x,y)
                    invalidate()
                }
                MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> {
                    pressedControls.remove(e.getPointerId(index))
                    updateHeldControls()
                    invalidate()
                }
                MotionEvent.ACTION_CANCEL -> {
                    pressedControls.clear()
                    updateHeldControls()
                    invalidate()
                }
                MotionEvent.ACTION_MOVE -> { /* mantém cada botão pressionado até o dedo subir */ }
            }
        } else if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL) {
            pressedControls.clear(); updateHeldControls()
        }
        return true
    }
    override fun onDetachedFromWindow() {
        handler.removeCallbacks(loop)
        super.onDetachedFromWindow()
    }
}
