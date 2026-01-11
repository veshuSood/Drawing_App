package com.example.drawing_app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.net.Uri
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View

class drawingView(context: Context,attrs: AttributeSet): View(context,attrs) {
    //drawing path
    private lateinit var drawPath: FingerPath
    //defines what to draw
    private lateinit var canvasPaint: Paint
    //defines how to draw
    private lateinit var drawPaint: Paint
    private var color= Color.BLACK
    private lateinit var canvas: Canvas
    private lateinit var canvasBitmap: Bitmap
    private var brushSize: Float=0.toFloat()
    private var paths=mutableListOf<FingerPath>()
    private var bgBitmap: Bitmap?=null
    init{
        setUpDrawing()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        canvasBitmap= Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
        canvas= Canvas(canvasBitmap)
    }

    // this fxn will be called by the system when the user is going to touch the screen
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val touchX=event?.x
        val touchY=event?.y

        when(event?.action){
            // this event will be fired when the user put the finger on the screen
            MotionEvent.ACTION_DOWN -> {
                drawPath.color=color
                drawPath.brushThickness=brushSize.toFloat()

                drawPath.reset() // resetting the path before we set initial point
                drawPath.moveTo(touchX!!,touchY!!)
            }
            // this event will be fired when the user starts to move its finger :
            // this will be fired continuously until user pickups the finger
            MotionEvent.ACTION_MOVE ->{
                drawPath.lineTo(touchX!!,touchY!!)
            }
            //this event will be fired when the usr will pickup the finger from screen
            MotionEvent.ACTION_UP ->{
                drawPath= FingerPath(color,brushSize)
                paths.add(drawPath)

            }
            else-> return false


        }
        invalidate() // refreshing the layout to reflect the drawing changes
        return true
        return super.onTouchEvent(event)

    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 1️⃣ Draw background image (gallery image)
        bgBitmap?.let {
            canvas.drawBitmap(it, null, Rect(0, 0, width, height), null)
        }

        // 2️⃣ Draw base bitmap (optional)
        canvas.drawBitmap(canvasBitmap, 0f, 0f, drawPaint)

        // 3️⃣ Draw all paths
        for (path in paths) {
            drawPaint.strokeWidth = path.brushThickness
            drawPaint.color = path.color
            canvas.drawPath(path, drawPaint)
        }
//        if(!drawPath.isEmpty){
//            drawPaint.strokeWidth=drawPath.brushThickness
//            drawPaint.color=drawPath.color
//            canvas.drawPath(drawPath,drawPaint)//drawing Path on canvas
//
//        }
    }
    private fun setUpDrawing(){
        drawPaint= Paint()
        drawPath=FingerPath(color,brushSize)
        drawPaint.color=color
        drawPaint.style= Paint.Style.STROKE
        drawPaint.strokeJoin=Paint.Join.ROUND
        drawPaint.strokeCap=Paint.Cap.ROUND
        canvasPaint= Paint(Paint.DITHER_FLAG)
        brushSize=20.toFloat()
    }
    fun changeBrushSize(newSize: Float){
        brushSize= TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            newSize,resources.displayMetrics
        )
        drawPaint.strokeWidth=brushSize
    }
    fun setColor(newColor: Any){
        if(newColor is String){
        color=Color.parseColor(newColor)
        drawPaint.color= color}
        else {
            color = newColor as Int
            drawPaint.color=color
        }
    }
    fun undoPath(){
        if(paths.size>0){
            paths.removeAt(paths.size-1)
            invalidate()
        }
    }
    fun setBackgroundImage(uri: Uri) {
        val inputStream = context.contentResolver.openInputStream(uri)
        bgBitmap = BitmapFactory.decodeStream(inputStream)
        invalidate()
    }
    internal inner class FingerPath(var color:Int, var brushThickness: Float): Path()
}