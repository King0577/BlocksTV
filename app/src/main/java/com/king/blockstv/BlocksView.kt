package com.king.blockstv

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class BlocksView(
    context: Context,
    private val exitApp: () -> Unit
) : View(context) {

    private enum class Screen { HOME, LEVEL_PICKER, GAME }

    companion object {
        // La caduta veloce resta gestita dal gioco.
        // Gli spostamenti laterali usano invece direttamente il repeat nativo TCL/Android.
        private const val SOFT_DROP_REPEAT_MS = 35L
        private const val GAMEPAD_HORIZONTAL_CONFIRM_MS = 40L
        private const val TCL_EXIT_KEYCODE = 4095
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyFace = Typeface.create("sans-serif", Typeface.NORMAL)
    private val mediumFace = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val titleFace = Typeface.create("sans-serif", Typeface.BOLD)

    private val homeBitmap: Bitmap by lazy {
        BitmapFactory.decodeResource(resources, R.drawable.home_screen)
    }

    private var screen = Screen.HOME
    private var homeSelection = 0
    private var selectedLevel = 6
    private var engine: GameEngine? = null
    private val gameStore = GameStore(context)
    private var openedFromHomeCard = false

    private var paused = false
    private var exitDialog = false
    private var exitDialogSelection = 0 // 0 = ANNULLA, 1 = ESCI

    private var softDropHeld = false

    // Filtro dedicato al gamepad: quando il D-pad viene premuto verso il basso,
    // eventuali piccoli/diagonali impulsi laterali vengono ignorati. Il primo
    // impulso orizzontale viene confermato dopo pochi ms, così un DOWN quasi
    // simultaneo può annullarlo senza alterare il telecomando TCL.
    private var gamepadDownHeld = false
    private var pendingGamepadHorizontal: Runnable? = null

    // L2/R2 del gamepad sono assi analogici su questo controller. I latch separati
    // evitano ripetizioni: L2 = pausa/riprendi, R2 = funzione EXIT del telecomando.
    private var gamepadL2TriggerHeld = false
    private var gamepadR2TriggerHeld = false
    private var gamepadL2KeyHeld = false
    private var gamepadR2KeyHeld = false
    private var lastTclExitTime = -1000L

    private val backgroundColor = 0xFF101219.toInt()
    private val panelFill = 0xB91D2130.toInt()
    private val boardSurface = 0xFF1D2230.toInt()
    private val wellColor = 0xFF0D1019.toInt()
    private val gridColor = 0xFF242A3B.toInt()
    private val dialogFill = 0xFF232735.toInt()
    private val buttonFill = 0xC91F2432.toInt()
    private val keyFill = 0xFF303645.toInt()
    private val dividerColor = 0x28C1CBE7
    private val primaryText = 0xFFF6F7FC.toInt()
    private val secondaryText = 0xFFBBC3D6.toInt()
    private val focusFill = 0xFFF0F3FF.toInt()
    private val focusText = 0xFF171C2F.toInt()
    private val frame = RectF(0f, 0f, 1280f, 720f)
    private val cellSize = 30f
    private val gameGrid = RectF(490f, 60f, 490f + cellSize * GameEngine.COLS,
        60f + cellSize * GameEngine.ROWS)
    private val boardFrame = RectF(478f, 48f, 802f, 672f)
    private val gameBackground = RadialGradient(640f, 220f, 690f, 0xFF262B46.toInt(),
        backgroundColor, Shader.TileMode.CLAMP)
    private val blockInset = cellSize * 0.047f
    private val blockRect = RectF(blockInset, blockInset, cellSize - blockInset, cellSize - blockInset)
    private val blockRadius = cellSize * 0.18f
    // GameEngine piece order: I, O, T, S, Z, J, L.
    private val blockGradients = intArrayOf(
        0xFF6CBDE6.toInt(), 0xFFE7C674.toInt(), 0xFFAE94EA.toInt(),
        0xFF71CBB1.toInt(), 0xFFDF8795.toInt(), 0xFF828FEB.toInt(), 0xFFEAAA79.toInt()
    ).map { color ->
        LinearGradient(0f, 0f, cellSize * 0.30f, cellSize,
            mix(color, Color.WHITE, 0.27f), mix(color, 0xFF243251.toInt(), 0.27f),
            Shader.TileMode.CLAMP)
    }

    private val gravityRunnable = object : Runnable {
        override fun run() {
            val e = engine ?: return
            if (!isGameActive() || softDropHeld || e.gameOver) return
            e.stepDown()
            if (e.gameOver) saveProgress()
            invalidate()
            if (!e.gameOver && isGameActive()) {
                postDelayed(this, e.gravityDelayMs().toLong())
            }
        }
    }

    private val softDropRepeatRunnable = object : Runnable {
        override fun run() {
            if (!isGameActive() || !softDropHeld) return
            val e = engine ?: return
            if (!e.gameOver) {
                e.softDropStep()
                if (e.gameOver) saveProgress()
                invalidate()
            }
            if (!e.gameOver && softDropHeld && isGameActive()) {
                postDelayed(this, SOFT_DROP_REPEAT_MS)
            }
        }
    }

    init {
        isFocusable = true
        isFocusableInTouchMode = true
        requestFocus()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(backgroundColor)
        val scale = min(width / frame.width(), height / frame.height())
        canvas.save()
        canvas.translate((width - frame.width() * scale) / 2f, (height - frame.height() * scale) / 2f)
        canvas.scale(scale, scale)
        canvas.clipRect(frame)
        when (screen) {
            Screen.HOME -> drawHome(canvas)
            Screen.LEVEL_PICKER -> {
                drawHome(canvas)
                drawLevelPicker(canvas)
            }
            Screen.GAME -> drawGame(canvas)
        }
        canvas.restore()
    }

    override fun onDetachedFromWindow() {
        stopAllScheduledInput()
        removeCallbacks(gravityRunnable)
        super.onDetachedFromWindow()
    }

    private fun drawHome(canvas: Canvas) {
        canvas.drawBitmap(homeBitmap, null, frame, bitmapPaint)
        label(canvas, "BlocksTV", 104f, 272f, 94f, maxWidth = 490f, face = titleFace)
        button(canvas, RectF(106f, 359f, 382f, 421f), R.string.play, homeSelection == 0)
        button(canvas, RectF(106f, 435f, 382f, 497f), R.string.exit, homeSelection == 1)
        label(canvas, text(R.string.home_credit), 106f, 637f, 20f, secondaryText)
    }

    private fun drawLevelPicker(canvas: Canvas) {
        dim(canvas)
        surface(canvas, RectF(346f, 148f, 934f, 572f), 32f, dialogFill)
        label(canvas, text(R.string.starting_level), 640f, 218f, 43f,
            maxWidth = 500f, centered = true, face = titleFace)
        label(canvas, text(R.string.level_hint), 640f, 268f, 22f, secondaryText,
            maxWidth = 500f, centered = true)

        for (level in 1..10) {
            val x = 396f + (level - 1) % 5 * 100f
            val y = 316f + (level - 1) / 5 * 80f
            button(canvas, RectF(x, y, x + 88f, y + 66f),
                level.toString(), selectedLevel == level)
        }

        label(canvas, text(R.string.level_controls), 640f, 520f, 20f, secondaryText,
            maxWidth = 500f, centered = true)
    }

    private fun drawGame(canvas: Canvas) {
        val game = engine ?: return
        fill(canvas, frame, 0f, backgroundColor, gameBackground)

        val grid = gameGrid
        surface(canvas, boardFrame, 21f, boardSurface)
        fill(canvas, grid, 8f, wellColor)

        paint.color = gridColor
        paint.strokeWidth = 1f
        for (column in 1 until GameEngine.COLS) {
            val x = grid.left + column * cellSize
            canvas.drawLine(x, grid.top, x, grid.bottom, paint)
        }
        for (row in 1 until GameEngine.ROWS) {
            val y = grid.top + row * cellSize
            canvas.drawLine(grid.left, y, grid.right, y, paint)
        }

        for (row in 0 until GameEngine.ROWS) {
            for (column in 0 until GameEngine.COLS) {
                val type = game.board[row][column]
                if (type != 0) block(canvas, grid.left + column * cellSize,
                    grid.top + row * cellSize, cellSize, type - 1)
            }
        }
        for (cell in game.cellsFor()) {
            val row = game.current.y + cell.y
            if (row >= 0) {
                block(canvas, grid.left + (game.current.x + cell.x) * cellSize,
                    grid.top + row * cellSize, cellSize, game.current.type)
            }
        }

        drawStats(canvas, game)
        drawGameSidebar(canvas, game)

        when {
            exitDialog -> drawExitDialog(canvas)
            game.gameOver -> drawGameStatus(canvas, R.string.game_over,
                text(R.string.new_game_hint), text(R.string.best_score, gameStore.bestScore))
            paused -> drawGameStatus(canvas, R.string.pause, text(R.string.resume_hint))
        }
    }

    private fun drawStats(canvas: Canvas, game: GameEngine) {
        label(canvas, "BlocksTV", 88f, 97f, 38f, face = titleFace)
        surface(canvas, RectF(88f, 144f, 393f, 490f), 26f)

        val labels = intArrayOf(R.string.score, R.string.level, R.string.lines)
        val values = intArrayOf(game.score, game.level, game.lines)
        for (i in labels.indices) {
            val y = 190f + i * 108f
            label(canvas, text(labels[i]), 118f, y, 19f, secondaryText, maxWidth = 245f)
            label(canvas, values[i].toString(), 118f, y + 44f, 44f, maxWidth = 245f,
                face = titleFace)
            if (i < 2) {
                paint.color = dividerColor
                paint.strokeWidth = 1f
                canvas.drawLine(118f, y + 77f, 363f, y + 77f, paint)
            }
        }
    }

    private fun drawGameSidebar(canvas: Canvas, game: GameEngine) {
        surface(canvas, RectF(887f, 54f, 1192f, 238f), 26f)
        label(canvas, text(R.string.next), 917f, 93f, 19f, secondaryText, maxWidth = 245f)

        val cells = game.cellsForType(game.nextType)
        val size = 31f
        val pivotX = (cells.minOf { it.x } + cells.maxOf { it.x } + 1) * size / 2f
        val pivotY = (cells.minOf { it.y } + cells.maxOf { it.y } + 1) * size / 2f
        for (cell in cells) {
            block(canvas, 1039.5f - pivotX + cell.x * size, 168f - pivotY + cell.y * size,
                size, game.nextType)
        }

        surface(canvas, RectF(887f, 258f, 1192f, 552f), 26f)
        val keys = arrayOf("← →", "↓", "↑", text(R.string.confirm_key), text(R.string.exit_key))
        val actions = intArrayOf(R.string.move, R.string.soft_drop, R.string.rotate,
            R.string.pause_action, R.string.exit)
        for (i in actions.indices) {
            val y = 295f + i * 55f
            fill(canvas, RectF(913f, y - 15f, 977f, y + 15f), 9f, keyFill)
            label(canvas, keys[i], 945f, y, 17f, maxWidth = 54f, centered = true)
            label(canvas, text(actions[i]), 995f, y, 21f, secondaryText, maxWidth = 170f)
        }
    }

    private fun block(canvas: Canvas, x: Float, y: Float, size: Float, type: Int) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(size / cellSize, size / cellSize)
        fill(canvas, blockRect, blockRadius, Color.WHITE, blockGradients[type])
        outline(canvas, blockRect, blockRadius, 0x58FFFFFF, 1f)
        canvas.restore()
    }

    private fun drawGameStatus(canvas: Canvas, title: Int, hint: String, score: String? = null) {
        dim(canvas)
        val halfHeight = if (score == null) 98f else 124f
        surface(canvas, RectF(383f, 360f - halfHeight, 897f, 360f + halfHeight), 32f, dialogFill)
        val titleY = if (score == null) 333f else 310f
        label(canvas, text(title), 640f, titleY, 48f, maxWidth = 445f,
            centered = true, face = titleFace)
        if (score != null) {
            label(canvas, score, 640f, 373f, 25f, maxWidth = 445f, centered = true)
        }
        label(canvas, hint, 640f, 360f + halfHeight - 53f, 22f, secondaryText,
            maxWidth = 445f, centered = true)
    }

    private fun drawExitDialog(canvas: Canvas) {
        dim(canvas)
        surface(canvas, RectF(346f, 216f, 934f, 504f), 32f, dialogFill)
        label(canvas, text(R.string.exit_question), 640f, 283f, 40f,
            maxWidth = 495f, centered = true, face = titleFace)
        label(canvas, text(R.string.exit_warning), 640f, 341f, 22f, secondaryText,
            maxWidth = 495f, centered = true)
        button(canvas, RectF(393f, 394f, 630f, 456f), R.string.cancel,
            exitDialogSelection == 0)
        button(canvas, RectF(650f, 394f, 887f, 456f), R.string.exit,
            exitDialogSelection == 1)
    }

    private fun button(canvas: Canvas, rect: RectF, caption: Int, selected: Boolean) =
        button(canvas, rect, text(caption), selected)

    private fun button(canvas: Canvas, rect: RectF, caption: String, selected: Boolean) {
        val radius = 18f
        if (selected) {
            canvas.save()
            canvas.scale(1.035f, 1.055f, rect.centerX(), rect.centerY())
            paint.setShadowLayer(19f, 0f, 4f, 0x558CA9F8)
            fill(canvas, rect, radius, focusFill)
            paint.clearShadowLayer()
            outline(canvas, rect, radius, Color.WHITE, 1f)
        } else {
            surface(canvas, rect, radius, buttonFill)
        }
        label(canvas, caption, rect.centerX(), rect.centerY(), 24f,
            if (selected) focusText else primaryText, maxWidth = rect.width() - 24f,
            centered = true, face = mediumFace)
        if (selected) canvas.restore()
    }

    private fun text(id: Int, vararg args: Any): String = resources.getString(id, *args)

    private fun label(
        canvas: Canvas, value: String, x: Float, y: Float, size: Float,
        color: Int = primaryText, maxWidth: Float = Float.MAX_VALUE,
        centered: Boolean = false, face: Typeface = bodyFace
    ) {
        textPaint.typeface = face
        textPaint.textAlign = if (centered) Paint.Align.CENTER else Paint.Align.LEFT
        textPaint.textSize = size
        textPaint.color = color
        val textWidth = textPaint.measureText(value)
        if (textWidth > maxWidth) textPaint.textSize *= maxWidth / textWidth
        val baseline = y - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(value, x, baseline, textPaint)
    }

    private fun surface(canvas: Canvas, rect: RectF, radius: Float, color: Int = panelFill) {
        fill(canvas, rect, radius, color)
        outline(canvas, rect, radius, dividerColor, 1f)
    }

    private fun fill(canvas: Canvas, rect: RectF, radius: Float, color: Int, shader: Shader? = null) {
        paint.color = color
        paint.shader = shader
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.shader = null
    }

    private fun outline(canvas: Canvas, rect: RectF, radius: Float, color: Int, thickness: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = thickness
        paint.color = color
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.style = Paint.Style.FILL
    }

    private fun dim(canvas: Canvas) {
        fill(canvas, frame, 0f, 0xBD080A12.toInt())
    }

    private fun mix(color: Int, target: Int, amount: Float): Int {
        return Color.rgb(
            (Color.red(color) + (Color.red(target) - Color.red(color)) * amount).toInt(),
            (Color.green(color) + (Color.green(target) - Color.green(color)) * amount).toInt(),
            (Color.blue(color) + (Color.blue(target) - Color.blue(color)) * amount).toInt()
        )
    }

    fun handleKeyDown(inputCode: Int, event: KeyEvent): Boolean {
        val keyCode = if (screen != Screen.GAME && inputCode in listOf(
                KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
                KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y))
            KeyEvent.KEYCODE_DPAD_CENTER else inputCode
        val firstPress = event.repeatCount == 0
        val isGamepad = ControllerInput.isController(event)

        // Sul TCL il tasto EXIT reale è il keyCode proprietario 4095.
        // Durante una partita il firmware può inviare subito dopo anche KEYCODE_BACK (4):
        // lo filtriamo per 500 ms; BACK standard usa poi lo stesso flusso di EXIT.
        if (keyCode == KeyEvent.KEYCODE_BACK && SystemClock.uptimeMillis() - lastTclExitTime < 500L) return true
        if (keyCode == TCL_EXIT_KEYCODE && firstPress) lastTclExitTime = SystemClock.uptimeMillis()

        if (isExitKey(keyCode)) {
            if (!firstPress) return true
            when (screen) {
                Screen.HOME -> {
                    exitApp()
                    return true
                }
                Screen.LEVEL_PICKER -> {
                    leaveGame()
                    return true
                }
                Screen.GAME -> {
                    if (engine?.gameOver == true) {
                        goHomeFromGame()
                        return true
                    }
                    if (exitDialog) closeExitDialog() else openExitDialog()
                    return true
                }
            }
        }

        when (screen) {
            Screen.HOME -> {
                if (!firstPress) return true
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> {
                        homeSelection = 1 - homeSelection
                        invalidate()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        if (homeSelection == 0) {
                            selectedLevel = 6
                            screen = Screen.LEVEL_PICKER
                        } else {
                            exitApp()
                        }
                        invalidate()
                        return true
                    }
                }
            }

            Screen.LEVEL_PICKER -> {
                if (!firstPress) return true
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        selectedLevel = if (selectedLevel == 1) 10 else selectedLevel - 1
                        invalidate()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        selectedLevel = if (selectedLevel == 10) 1 else selectedLevel + 1
                        invalidate()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        selectedLevel = if (selectedLevel > 5) selectedLevel - 5 else selectedLevel + 5
                        invalidate()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        selectedLevel = if (selectedLevel <= 5) selectedLevel + 5 else selectedLevel - 5
                        invalidate()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        startGame(selectedLevel)
                        return true
                    }
                }
            }

            Screen.GAME -> {
                // Grilletti gamepad: L2 = pausa/riprendi, R2 = EXIT.
                // Li gestiamo prima degli stati GAME OVER/PAUSA per mantenerli sempre disponibili.
                if (isGamepad && keyCode == KeyEvent.KEYCODE_BUTTON_L2) {
                    if (firstPress && !gamepadL2KeyHeld) {
                        gamepadL2KeyHeld = true
                        if (!gamepadL2TriggerHeld && !exitDialog && engine?.gameOver != true) togglePause()
                    }
                    return true
                }

                if (isGamepad && keyCode == KeyEvent.KEYCODE_BUTTON_R2) {
                    if (firstPress && !gamepadR2KeyHeld) {
                        gamepadR2KeyHeld = true
                        if (!gamepadR2TriggerHeld) handleGamepadExit()
                    }
                    return true
                }

                if (exitDialog) {
                    if (!firstPress) return true
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            exitDialogSelection = 1 - exitDialogSelection
                            invalidate()
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
                        KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
                        KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y -> {
                            if (exitDialogSelection == 1) goHomeFromGame() else closeExitDialog()
                            return true
                        }
                    }
                    return true
                }

                val e = engine ?: return true
                if (e.gameOver) {
                    if (!firstPress) return true
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
                        KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
                        KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y -> {
                            startGame(selectedLevel)
                        }
                    }
                    return true
                }


                if (isPauseKey(keyCode)) {
                    if (firstPress) togglePause()
                    return true
                }

                if (paused) return true

                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        // Telecomando invariato. Sul gamepad ritardiamo solo il primo
                        // impulso laterale di pochi ms: se nello stesso gesto arriva DOWN
                        // (tipico D-pad sensibile/diagonale), lo scartiamo.
                        if (isGamepad) {
                            if (gamepadDownHeld) return true
                            if (firstPress) {
                                scheduleGamepadHorizontal(-1)
                            } else {
                                cancelPendingGamepadHorizontal()
                                e.move(-1)
                                invalidate()
                            }
                        } else {
                            e.move(-1)
                            invalidate()
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (isGamepad) {
                            if (gamepadDownHeld) return true
                            if (firstPress) {
                                scheduleGamepadHorizontal(1)
                            } else {
                                cancelPendingGamepadHorizontal()
                                e.move(1)
                                invalidate()
                            }
                        } else {
                            e.move(1)
                            invalidate()
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (isGamepad) {
                            gamepadDownHeld = true
                            cancelPendingGamepadHorizontal()
                        }
                        if (firstPress) startSoftDrop()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        // SU ruota su telecomando, D-pad e stick sinistro.
                        if (firstPress) {
                            e.rotate()
                            invalidate()
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_A,
                    KeyEvent.KEYCODE_BUTTON_B,
                    KeyEvent.KEYCODE_BUTTON_X,
                    KeyEvent.KEYCODE_BUTTON_Y -> {
                        // I quattro tasti colorati del gamepad hanno tutti la stessa funzione: rotazione.
                        if (isGamepad && firstPress) {
                            e.rotate()
                            invalidate()
                        }
                        return isGamepad
                    }
                }
            }
        }
        return false
    }

    fun handleKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        val isGamepad = ControllerInput.isController(event)

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> return true
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                if (isGamepad) gamepadDownHeld = false
                stopSoftDrop()
                return true
            }
            KeyEvent.KEYCODE_BUTTON_L2 -> if (isGamepad) {
                gamepadL2KeyHeld = false
                return true
            }
            KeyEvent.KEYCODE_BUTTON_R2 -> if (isGamepad) {
                gamepadR2KeyHeld = false
                return true
            }
            KeyEvent.KEYCODE_BACK -> return true
        }
        return isPauseKey(keyCode) || isExitKey(keyCode)
    }

    fun handleGenericMotionEvent(event: MotionEvent): Boolean {
        val isGamepad = (event.source and android.view.InputDevice.SOURCE_GAMEPAD) == android.view.InputDevice.SOURCE_GAMEPAD ||
            (event.source and android.view.InputDevice.SOURCE_JOYSTICK) == android.view.InputDevice.SOURCE_JOYSTICK
        if (!isGamepad || screen != Screen.GAME) return false

        // Mappatura verificata sul VA-003 in modalità 3:
        // L2 arriva sull'asse BRAKE, R2 sull'asse GAS.
        // LTRIGGER/RTRIGGER restano solo come fallback compatibile.
        val l2 = maxOf(event.getAxisValue(MotionEvent.AXIS_BRAKE), event.getAxisValue(MotionEvent.AXIS_LTRIGGER))
        val r2 = maxOf(event.getAxisValue(MotionEvent.AXIS_GAS), event.getAxisValue(MotionEvent.AXIS_RTRIGGER))
        var handled = false

        if (l2 > 0.50f && !gamepadL2TriggerHeld) {
            gamepadL2TriggerHeld = true
            if (!gamepadL2KeyHeld && !exitDialog && engine?.gameOver != true) togglePause()
            handled = true
        } else if (l2 < 0.25f && gamepadL2TriggerHeld) {
            gamepadL2TriggerHeld = false
            handled = true
        }

        if (r2 > 0.50f && !gamepadR2TriggerHeld) {
            gamepadR2TriggerHeld = true
            if (!gamepadR2KeyHeld) handleGamepadExit()
            handled = true
        } else if (r2 < 0.25f && gamepadR2TriggerHeld) {
            gamepadR2TriggerHeld = false
            handled = true
        }

        return handled || l2 > 0.50f || r2 > 0.50f
    }

    private fun handleGamepadExit() {
        if (screen != Screen.GAME) return
        if (engine?.gameOver == true) {
            goHomeFromGame()
            return
        }
        if (exitDialog) closeExitDialog() else openExitDialog()
    }

    private fun scheduleGamepadHorizontal(dx: Int) {
        cancelPendingGamepadHorizontal()
        val action = Runnable {
            pendingGamepadHorizontal = null
            if (!gamepadDownHeld && isGameActive()) {
                engine?.move(dx)
                invalidate()
            }
        }
        pendingGamepadHorizontal = action
        postDelayed(action, GAMEPAD_HORIZONTAL_CONFIRM_MS)
    }

    private fun cancelPendingGamepadHorizontal() {
        pendingGamepadHorizontal?.let { removeCallbacks(it) }
        pendingGamepadHorizontal = null
    }

    fun handleBackFallback(): Boolean {
        val now = SystemClock.uptimeMillis()
        val event = KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK, 0)
        return handleKeyDown(KeyEvent.KEYCODE_BACK, event)
    }

    fun suspendInput() {
        if (isGameActive()) togglePause() else stopAllScheduledInput()
        gamepadL2TriggerHeld = false
        gamepadR2TriggerHeld = false
        gamepadL2KeyHeld = false
        gamepadR2KeyHeld = false
    }

    internal fun openHomeAction(action: HomeAction) {
        openedFromHomeCard = true
        when (action) {
            HomeAction.RESUME -> {
                val save = gameStore.restore()
                val restored = save?.let { GameEngine.restore(it) }
                if (save != null && restored != null) {
                    showGame(restored, save.startLevel, startPaused = true)
                } else {
                    engine = null
                    selectedLevel = 6
                    screen = Screen.LEVEL_PICKER
                    stopAllScheduledInput()
                    removeCallbacks(gravityRunnable)
                    invalidate()
                }
            }
            HomeAction.EASY -> startGame(1)
            HomeAction.EXPERT -> startGame(10)
        }
    }

    internal fun saveProgress() {
        engine?.let(gameStore::save)
    }

    private fun startGame(level: Int) {
        showGame(GameEngine(level), level, startPaused = false)
        saveProgress()
    }

    private fun showGame(game: GameEngine, level: Int, startPaused: Boolean) {
        selectedLevel = level
        engine = game
        screen = Screen.GAME
        paused = startPaused
        exitDialog = false
        exitDialogSelection = 0
        stopAllScheduledInput()
        invalidate()
        scheduleGravity()
    }

    private fun goHomeFromGame() {
        saveProgress()
        leaveGame()
    }

    private fun leaveGame() {
        stopAllScheduledInput()
        removeCallbacks(gravityRunnable)
        screen = Screen.HOME
        engine = null
        paused = false
        exitDialog = false
        if (openedFromHomeCard) exitApp()
        invalidate()
    }

    private fun togglePause() {
        paused = !paused
        stopAllScheduledInput()
        removeCallbacks(gravityRunnable)
        if (!paused) scheduleGravity()
        invalidate()
    }

    private fun openExitDialog() {
        paused = true
        stopAllScheduledInput()
        removeCallbacks(gravityRunnable)
        exitDialog = true
        exitDialogSelection = 0
        invalidate()
    }

    private fun closeExitDialog() {
        exitDialog = false
        // ANNULLA deve tornare direttamente alla partita, anche se l'EXIT è stato
        // aperto mentre il gioco era in pausa.
        paused = false
        scheduleGravity()
        invalidate()
    }

    private fun startSoftDrop() {
        val e = engine ?: return
        softDropHeld = true
        removeCallbacks(softDropRepeatRunnable)
        removeCallbacks(gravityRunnable)
        e.softDropStep()
        if (e.gameOver) saveProgress()
        invalidate()
        if (!e.gameOver) postDelayed(softDropRepeatRunnable, SOFT_DROP_REPEAT_MS)
    }

    private fun stopSoftDrop() {
        if (!softDropHeld) return
        softDropHeld = false
        removeCallbacks(softDropRepeatRunnable)
        if (isGameActive() && engine?.gameOver == false) scheduleGravity()
    }

    private fun scheduleGravity() {
        removeCallbacks(gravityRunnable)
        val e = engine ?: return
        if (isGameActive() && !softDropHeld && !e.gameOver) {
            postDelayed(gravityRunnable, e.gravityDelayMs().toLong())
        }
    }

    private fun stopAllScheduledInput() {
        softDropHeld = false
        gamepadDownHeld = false
        cancelPendingGamepadHorizontal()
        removeCallbacks(softDropRepeatRunnable)
    }

    private fun isGameActive(): Boolean =
        screen == Screen.GAME && !paused && !exitDialog && engine?.gameOver == false

    private fun isPauseKey(code: Int): Boolean =
        code == KeyEvent.KEYCODE_DPAD_CENTER ||
            code == KeyEvent.KEYCODE_ENTER ||
            code == KeyEvent.KEYCODE_NUMPAD_ENTER ||
            code == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE ||
            code == KeyEvent.KEYCODE_MEDIA_PAUSE ||
            code == KeyEvent.KEYCODE_MEDIA_PLAY ||
            code == KeyEvent.KEYCODE_BUTTON_START

    private fun isExitKey(code: Int): Boolean =
        code == TCL_EXIT_KEYCODE || code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_BUTTON_SELECT
}
