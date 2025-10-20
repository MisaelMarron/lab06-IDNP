package com.example.sample.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.sample.models.Ambiente
import com.example.sample.models.Punto

class PlanoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var ambientes: List<Ambiente> = emptyList()
    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintText = Paint(Paint.ANTI_ALIAS_FLAG)

    private var onAmbienteClickListener: ((Ambiente) -> Unit)? = null

    private var scaleX = 1f
    private var scaleY = 1f
    private var offsetX = 0f
    private var offsetY = 0f

    init {
        paintStroke.apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.BLACK
        }

        paintText.apply {
            color = Color.WHITE
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(4f, 2f, 2f, Color.BLACK)
        }
    }

    fun setAmbientes(ambientes: List<Ambiente>) {
        this.ambientes = ambientes
        calcularEscala()
        invalidate()
    }

    fun setOnAmbienteClickListener(listener: (Ambiente) -> Unit) {
        this.onAmbienteClickListener = listener
    }

    private fun calcularEscala() {
        if (ambientes.isEmpty() || width == 0 || height == 0) return

        var maxX = 0f
        var maxY = 0f

        ambientes.forEach { ambiente ->
            when {
                ambiente.vertices != null -> {
                    ambiente.vertices.forEach { punto ->
                        maxX = maxOf(maxX, punto.x)
                        maxY = maxOf(maxY, punto.y)
                    }
                }
                ambiente.centro != null && ambiente.radio != null -> {
                    maxX = maxOf(maxX, ambiente.centro.x + ambiente.radio)
                    maxY = maxOf(maxY, ambiente.centro.y + ambiente.radio)
                }
            }
        }

        val padding = 100f
        scaleX = (width - padding * 2) / maxX
        scaleY = (height - padding * 2) / maxY

        val scale = minOf(scaleX, scaleY)
        scaleX = scale
        scaleY = scale

        offsetX = (width - maxX * scale) / 2
        offsetY = (height - maxY * scale) / 2
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        calcularEscala()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.parseColor("#F5F5F5"))

        ambientes.forEach { ambiente ->
            dibujarAmbiente(canvas, ambiente)
        }
    }

    private fun dibujarAmbiente(canvas: Canvas, ambiente: Ambiente) {
        paintFill.style = Paint.Style.FILL
        paintFill.color = Color.parseColor(ambiente.color)

        when {
            ambiente.vertices != null && ambiente.vertices.isNotEmpty() -> {
                dibujarPoligono(canvas, ambiente)
            }
            ambiente.forma == "circulo" && ambiente.centro != null && ambiente.radio != null -> {
                dibujarCirculo(canvas, ambiente)
            }
        }
    }

    private fun dibujarPoligono(canvas: Canvas, ambiente: Ambiente) {
        val vertices = ambiente.vertices ?: return
        if (vertices.isEmpty()) return

        val path = Path()
        val primerPunto = escalarPunto(vertices[0])
        path.moveTo(primerPunto.x, primerPunto.y)

        for (i in 1 until vertices.size) {
            val punto = escalarPunto(vertices[i])
            path.lineTo(punto.x, punto.y)
        }
        path.close()

        canvas.drawPath(path, paintFill)
        canvas.drawPath(path, paintStroke)

        val centroide = calcularCentroide(vertices)
        val centroEscalado = escalarPunto(centroide)
        canvas.drawText(ambiente.nombre, centroEscalado.x, centroEscalado.y, paintText)
    }

    private fun dibujarCirculo(canvas: Canvas, ambiente: Ambiente) {
        val centro = ambiente.centro ?: return
        val radio = ambiente.radio ?: return

        val centroEscalado = escalarPunto(centro)
        val radioEscalado = radio * scaleX

        canvas.drawCircle(centroEscalado.x, centroEscalado.y, radioEscalado, paintFill)
        canvas.drawCircle(centroEscalado.x, centroEscalado.y, radioEscalado, paintStroke)
        canvas.drawText(ambiente.nombre, centroEscalado.x, centroEscalado.y, paintText)
    }

    private fun escalarPunto(punto: Punto): PointF {
        return PointF(
            punto.x * scaleX + offsetX,
            punto.y * scaleY + offsetY
        )
    }

    private fun calcularCentroide(vertices: List<Punto>): Punto {
        var sumX = 0f
        var sumY = 0f
        vertices.forEach {
            sumX += it.x
            sumY += it.y
        }
        return Punto(sumX / vertices.size, sumY / vertices.size)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y

            ambientes.forEach { ambiente ->
                if (puntoEnAmbiente(x, y, ambiente)) {
                    onAmbienteClickListener?.invoke(ambiente)
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }

    private fun puntoEnAmbiente(x: Float, y: Float, ambiente: Ambiente): Boolean {
        return when {
            ambiente.vertices != null -> {
                puntoEnPoligono(x, y, ambiente.vertices)
            }
            ambiente.forma == "circulo" && ambiente.centro != null && ambiente.radio != null -> {
                puntoEnCirculo(x, y, ambiente.centro, ambiente.radio)
            }
            else -> false
        }
    }

    private fun puntoEnPoligono(x: Float, y: Float, vertices: List<Punto>): Boolean {
        val path = Path()
        val primerPunto = escalarPunto(vertices[0])
        path.moveTo(primerPunto.x, primerPunto.y)

        for (i in 1 until vertices.size) {
            val punto = escalarPunto(vertices[i])
            path.lineTo(punto.x, punto.y)
        }
        path.close()

        val region = Region()
        val clip = RectF()
        path.computeBounds(clip, true)
        region.setPath(
            path,
            Region(clip.left.toInt(), clip.top.toInt(), clip.right.toInt(), clip.bottom.toInt())
        )

        return region.contains(x.toInt(), y.toInt())
    }

    private fun puntoEnCirculo(x: Float, y: Float, centro: Punto, radio: Float): Boolean {
        val centroEscalado = escalarPunto(centro)
        val radioEscalado = radio * scaleX
        val distancia = Math.sqrt(
            Math.pow((x - centroEscalado.x).toDouble(), 2.0) +
                    Math.pow((y - centroEscalado.y).toDouble(), 2.0)
        ).toFloat()
        return distancia <= radioEscalado
    }
}