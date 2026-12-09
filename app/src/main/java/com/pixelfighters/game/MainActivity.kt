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
        showLobby()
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
        label(c,"VERSÃO 0.000.9",w*.5f,h*.075f,h*.027f,Color.LTGRAY)
        p.color=Color.rgb(55,68,96); c.drawCircle(w*.91f,h*.075f,h*.045f,p)
        label(c,"⚙",w*.91f,h*.091f,h*.055f)
        label(c,"PIXEL",w*.5f,h*.25f,h*.13f,Color.rgb(255,207,65))
        label(c,"FIGHTERS",w*.5f,h*.36f,h*.075f)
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
        txt(c,"CAPITÃO AMÉRICA",w*.5f,h*.76f,h*.05f)
        txt(c,if(selected=="CAPITÃO AMÉRICA") "SELECIONADO" else "TOQUE PARA SELECIONAR",w*.5f,h*.82f,h*.03f,Color.rgb(90,220,145))
        p.color=Color.rgb(75,85,110); c.drawRoundRect(RectF(w*.20f,h*.87f,w*.80f,h*.95f),18f,18f,p)
        txt(c,"VOLTAR",w*.5f,h*.925f,h*.034f)
        txt(c,"NOVOS LUTADORES EM BREVE",w*.5f,h*.985f,h*.023f,Color.GRAY)
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        if(e.action==MotionEvent.ACTION_DOWN) {
            val y=e.y/height
            if(y in .22f.. .85f) onSelect("CAPITÃO AMÉRICA")
            else if(y>=.86f) onBack()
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
    private var lastMoveTap = 0L
    private var sprinting = false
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
                if (!sprinting && !blocking && rechargeCooldown == 0) stamina = (stamina + 0.22f).coerceAtMost(100f)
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
        text(c,"PIXEL FIGHTERS",w/2,h*.12f,h*.065f,Color.rgb(255,210,75))
        text(c,if(mode=="TOURNAMENT") "TORNEIO - RODADA $round/3" else "CONTRA IA - $difficulty",w*.5f,h*.31f,h*.032f,Color.LTGRAY)
        button(c,"II",w*.86f,h*.035f,w*.97f,h*.13f,Color.rgb(90,95,120))
        portrait(c,w*.075f,h*.205f,h*.105f,playerCharacter=="CAPITÃO AMÉRICA",Color.rgb(55,145,255))
        portrait(c,w*.925f,h*.205f,h*.105f,false,Color.rgb(230,75,75))
        text(c,playerCharacter,w*.30f,h*.155f,h*.026f); text(c,"OPONENTE",w*.70f,h*.155f,h*.026f)
        rect(c,w*.15f,h*.18f,w*.46f,h*.225f,Color.rgb(35,39,53),5f)
        rect(c,w*.15f,h*.18f,w*.15f+(w*.31f*hp1/100f),h*.225f,Color.rgb(55,220,105),5f)
        rect(c,w*.54f,h*.18f,w*.85f,h*.225f,Color.rgb(35,39,53),5f)
        rect(c,w*.54f,h*.18f,w*.54f+(w*.31f*hp2/100f),h*.225f,Color.rgb(235,65,65),5f)
        rect(c,w*.15f,h*.235f,w*.46f,h*.258f,Color.rgb(35,39,53),4f)
        rect(c,w*.15f,h*.235f,w*.15f+(w*.31f*stamina/100f),h*.258f,Color.rgb(45,175,245),4f)
        text(c,"STAMINA",w*.305f,h*.285f,h*.018f,Color.rgb(120,205,255))
        rect(c,w*.54f,h*.235f,w*.85f,h*.258f,Color.rgb(35,39,53),4f)
        rect(c,w*.54f,h*.235f,w*.54f+(w*.31f*70f/100f),h*.258f,Color.rgb(45,175,245),4f)
        fighter(c,w*playerX,h*.66f,Color.rgb(55,145,255),jump,playerAttackFrames>0,blocking,enemyX >= playerX,playerCharacter=="CAPITÃO AMÉRICA")
        fighter(c,w*enemyX,h*.66f,Color.rgb(230,75,75),0f,enemyAttackFrames>0,false,playerX >= enemyX)
        
        button(c,"◀",w*.025f,h*.84f,w*.135f,h*.97f,Color.rgb(55,90,150))
        button(c,"▶",w*.145f,h*.84f,w*.255f,h*.97f,Color.rgb(55,90,150))
        button(c,"PULAR",w*.275f,h*.84f,w*.385f,h*.97f,Color.rgb(130,85,190))
        button(c,"AGACHAR",w*.405f,h*.84f,w*.515f,h*.97f,Color.rgb(85,105,130))
        button(c,"DEFESA",w*.535f,h*.84f,w*.645f,h*.97f,Color.rgb(55,145,120))
        button(c,"SOCO",w*.665f,h*.84f,w*.775f,h*.97f,Color.rgb(190,75,65))
        button(c,"CHUTE",w*.795f,h*.84f,w*.905f,h*.97f,Color.rgb(190,125,45))
        button(c,if(rechargeCooldown>0) "..." else "REC.",w*.91f,h*.84f,w*.99f,h*.97f,if(rechargeCooldown>0) Color.DKGRAY else Color.rgb(35,145,205))
        text(c,if(sprinting) "SPRINT!" else "TOQUE DUPLO = SPRINT",w*.5f,h*.805f,h*.019f,Color.LTGRAY)
        if(rechargeFlash>0) text(c,"STAMINA RECUPERADA!",w*.5f,h*.37f,h*.03f,Color.CYAN)
        if (hp1 <= 0 || hp2 <= 0) text(c,if(hp2<=0) if(mode=="TOURNAMENT" && wins>=2) "CAMPEÃO!" else "VITÓRIA!" else "TENTE DE NOVO",w/2,h*.52f,h*.075f,Color.YELLOW)
        if(paused) {
            p.color=Color.argb(210,0,0,0); c.drawRect(0f,0f,w,h,p)
            text(c,"JOGO PAUSADO",w/2,h*.35f,h*.07f,Color.YELLOW)
            button(c,"CONTINUAR",w*.2f,h*.47f,w*.8f,h*.59f,Color.rgb(40,135,120))
            button(c,"REINICIAR",w*.2f,h*.63f,w*.8f,h*.75f,Color.rgb(40,135,230))
            button(c,"SAIR",w*.2f,h*.79f,w*.8f,h*.91f,Color.rgb(180,65,65))
        }
    }
    private fun portrait(c:Canvas,cx:Float,cy:Float,size:Float,captain:Boolean,accent:Int) {
        p.color=Color.rgb(8,15,29); c.drawRect(cx-size,cy-size,cx+size,cy+size,p)
        p.color=accent; c.drawRect(cx-size+3,cy-size+3,cx+size-3,cy+size-3,p)
        p.color=Color.rgb(238,190,150); c.drawRect(cx-size*.48f,cy-size*.43f,cx+size*.48f,cy+size*.42f,p)
        p.color=Color.rgb(20,24,35); c.drawRect(cx-size*.5f,cy-size*.52f,cx+size*.5f,cy-size*.30f,p)
        c.drawRect(cx-size*.5f,cy-size*.4f,cx-size*.28f,cy-size*.12f,p); c.drawRect(cx+size*.28f,cy-size*.4f,cx+size*.5f,cy-size*.12f,p)
        p.color=Color.WHITE; c.drawRect(cx-size*.3f,cy-size*.1f,cx-size*.12f,cy-size*.02f,p); c.drawRect(cx+size*.12f,cy-size*.1f,cx+size*.3f,cy-size*.02f,p)
        p.color=if(captain) Color.rgb(205,45,52) else Color.rgb(35,45,65); c.drawRect(cx-size*.45f,cy+size*.43f,cx+size*.45f,cy+size*.62f,p)
        if(captain) { p.color=Color.WHITE; c.drawRect(cx-size*.1f,cy+size*.46f,cx+size*.1f,cy+size*.6f,p); p.color=Color.rgb(35,83,160); c.drawRect(cx-size*.045f,cy+size*.49f,cx+size*.045f,cy+size*.57f,p) }
    }
    private fun fighter(c: Canvas,x:Float,base:Float,color:Int,j:Float,attacking:Boolean,guarding:Boolean,facingRight:Boolean,captain:Boolean=false) {
        val u = height / 480f
        val y = base - j
        val dir = if (facingRight) 1f else -1f
        val skin = Color.rgb(238,190,150)
        val dark = Color.rgb(24,29,43)
        val pants = Color.rgb(39,48,69)
        val glove = Color.rgb(245,205,65)
        fun limb(x1:Float,y1:Float,x2:Float,y2:Float,width:Float,col:Int) {
            p.color=col; p.strokeWidth=width*u; p.strokeCap=Paint.Cap.ROUND
            c.drawLine(x1,y1,x2,y2,p)
            p.strokeCap=Paint.Cap.BUTT
        }
        p.color=Color.argb(100,0,0,0)
        c.drawOval(RectF(x-31*u,base+3*u,x+31*u,base+11*u),p)
        // Pernas e botas
        limb(x-8*u,y-35*u,x-17*u,y-5*u,15f,pants)
        limb(x-17*u,y-5*u,x-29*u,y+1*u,12f,dark)
        limb(x+8*u,y-35*u,x+18*u,y-8*u,15f,pants)
        limb(x+18*u,y-8*u,x+30*u,y-2*u,12f,dark)
        // Tronco, cinto e pescoço
        p.color=color
        c.drawRoundRect(RectF(x-17*u,y-91*u,x+17*u,y-34*u),10*u,10*u,p)
        p.color=Color.rgb(28,32,44)
        c.drawRoundRect(RectF(x-16*u,y-42*u,x+16*u,y-34*u),3*u,3*u,p)
        p.color=skin
        c.drawRoundRect(RectF(x-6*u,y-101*u,x+6*u,y-87*u),4*u,4*u,p)
        // Braço de trás
        limb(x-dir*12*u,y-79*u,x-dir*27*u,y-58*u,10f,color)
        limb(x-dir*27*u,y-58*u,x-dir*30*u,y-43*u,9f,skin)
        // Braço da frente
        if (guarding) {
            limb(x+dir*12*u,y-79*u,x+dir*23*u,y-98*u,11f,color)
            limb(x+dir*23*u,y-98*u,x+dir*13*u,y-111*u,10f,skin)
        } else if (attacking) {
            limb(x+dir*12*u,y-79*u,x+dir*34*u,y-70*u,11f,color)
            limb(x+dir*34*u,y-70*u,x+dir*51*u,y-69*u,10f,skin)
        } else {
            limb(x+dir*12*u,y-79*u,x+dir*25*u,y-61*u,11f,color)
            limb(x+dir*25*u,y-61*u,x+dir*31*u,y-48*u,10f,skin)
        }
        p.color=glove
        val gloveX = if (attacking) x+dir*51*u else if (guarding) x+dir*13*u else x+dir*31*u
        val gloveY = if (attacking) y-69*u else if (guarding) y-111*u else y-48*u
        c.drawRoundRect(RectF(gloveX-7*u,gloveY-7*u,gloveX+7*u,gloveY+7*u),4*u,4*u,p)
        // Cabeça de perfil, cabelo e olho
        p.color=skin
        c.drawOval(RectF(x-13*u,y-132*u,x+14*u,y-101*u),p)
        p.color=dark
        c.drawOval(RectF(x-13*u,y-135*u,x+12*u,y-125*u),p)
        if (facingRight) c.drawOval(RectF(x-13*u,y-132*u,x-3*u,y-112*u),p)
        else c.drawOval(RectF(x+3*u,y-132*u,x+13*u,y-112*u),p)
        p.color=Color.WHITE
        c.drawCircle(x+dir*7*u,y-119*u,2.2f*u,p)
        p.color=dark
        c.drawLine(x+dir*4*u,y-124*u,x+dir*11*u,y-125*u,p)
        if (captain) {
            p.color=Color.WHITE
            c.drawCircle(x-dir*29*u,y-60*u,16*u,p)
            p.color=Color.rgb(205,45,52)
            c.drawCircle(x-dir*29*u,y-60*u,12*u,p)
            p.color=Color.WHITE
            c.drawCircle(x-dir*29*u,y-60*u,8*u,p)
            p.color=Color.rgb(35,83,160)
            c.drawCircle(x-dir*29*u,y-60*u,4*u,p)
        }
        p.color=Color.argb(150,255,255,255)
        c.drawLine(x-8*u,y-85*u,x+8*u,y-85*u,p)
        p.strokeWidth=1f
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
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val x=e.x/width; val y=e.y/height
        if(e.action==MotionEvent.ACTION_DOWN && !paused && y<.16f && x>.82f) { paused=true; blocking=false; invalidate(); return true }
        if(e.action==MotionEvent.ACTION_DOWN && paused) {
            when {
                y in .45f.. .61f -> paused=false
                y in .61f.. .77f -> { hp1=100f; hp2=100f; tick=0; playerX=.25f; enemyX=.75f; jump=0f; jumpFrames=0; wins=0; round=1; message=""; paused=false }
                y>.77f -> { onExit(); return true }
            }
            invalidate(); return true
        }
        if (!paused && hp1>0 && hp2>0) {
            if (e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL) {
                blocking = false; crouching = false; sprinting = false
                invalidate()
                return true
            }
            if (y > .80f && e.action==MotionEvent.ACTION_DOWN) {
                when {
                    x < .135f -> { val now=System.currentTimeMillis(); sprinting=now-lastMoveTap<330 && stamina>=8f; lastMoveTap=now; val speed=if(sprinting) .045f else .018f; if(sprinting) stamina-=8f; playerX=(playerX-speed).coerceAtLeast(.04f) }
                    x < .255f -> { val now=System.currentTimeMillis(); sprinting=now-lastMoveTap<330 && stamina>=8f; lastMoveTap=now; val speed=if(sprinting) .045f else .018f; if(sprinting) stamina-=8f; playerX=(playerX+speed).coerceAtMost(.96f) }
                    x < .385f -> if(jumpFrames==0 && stamina>=4f) { jumpFrames=36; stamina-=4f }
                    x < .515f -> { crouching=true; blocking=false }
                    x < .645f -> { blocking=true; crouching=false }
                    x < .775f -> if(stamina>=2f) { stamina-=2f; attack(10f,"SOCO!") }
                    x < .905f -> if(stamina>=4f) { stamina-=4f; attack(16f,"CHUTE!") }
                    else -> if(rechargeCooldown==0 && stamina<100f) { stamina=(stamina+35f).coerceAtMost(100f); rechargeCooldown=300; rechargeFlash=45 }
                }
                invalidate()
            }
        }
        return true
    }
    override fun onDetachedFromWindow() {
        handler.removeCallbacks(loop)
        super.onDetachedFromWindow()
    }
}
