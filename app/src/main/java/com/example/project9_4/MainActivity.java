package com.example.project9_4;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity
{
    final static int LINE =1,CIRCLE =2,RECTANGLE =3;
    static int curShape=LINE;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(new MyGraphicView(this));
        setTitle("간단 그림판");

    }
    public boolean onCreateOptionsMenu(Menu menu)
    {
        super.onCreateOptionsMenu(menu);
        menu.add(0,1,0,"선 추가");
        menu.add(0,2,0,"원 추가");
        menu.add(0,3,0,"사각형 추가");
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem item)
    {
        switch (item.getItemId())
        {
            case 1:
                curShape =LINE;
                return true;

            case 2:
                curShape=CIRCLE;
                return true;

            case 3:
                curShape=RECTANGLE;
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // 부모 클래스: 모든 도형의 공통 속성 정의
    abstract static class Shape {
        int startX, startY, stopX, stopY;
        // 각 도형마다 그리는 방식이 다르므로 추상 메소드로 선언
        public abstract void draw(Canvas canvas, Paint paint);
    }

    static class Line extends Shape {
        @Override
        public void draw(Canvas canvas, Paint paint) {
            canvas.drawLine(startX, startY, stopX, stopY, paint);
        }
    }

    static class Circle extends Shape {
        @Override
        public void draw(Canvas canvas, Paint paint) {
            int radius = (int) Math.sqrt(Math.pow(stopX - startX, 2) + Math.pow(stopY - startY, 2));
            canvas.drawCircle(startX, startY, radius, paint);
        }
    }

    static class Rect extends Shape {
        @Override
        public void draw(Canvas canvas, Paint paint) {
            canvas.drawRect(startX, startY, stopX, stopY, paint);
        }
    }


    private  static class MyGraphicView extends View
    {
        ArrayList<Shape> shapeList = new ArrayList<>();
        int startX=-1,startY = -1, stopX =-1, stopY= -1;
        public MyGraphicView(Context context)
        {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas)
        {
            super.onDraw(canvas);
            Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setStrokeWidth(10);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.RED);

            for (Shape s : shapeList) {
                s.draw(canvas, paint);
            }

            switch (curShape)
            {
                case LINE:
                    canvas.drawLine(startX,startY,stopX,stopY,paint);
                    break;

                case CIRCLE:
                    int radius = (int) Math.sqrt(Math.pow(stopX-startX,2)+Math.pow(stopY-startY,2));
                    canvas.drawCircle(startX,startY,radius,paint);
                    break;

                case RECTANGLE:
                    canvas.drawRect(startX, startY, stopX, stopY, paint);
                    break;
            }
        }
        @Override
        public boolean onTouchEvent(MotionEvent event)
        {
            switch (event.getAction())
            {
                case MotionEvent.ACTION_DOWN:
                    startX =(int) event.getX();
                    startY= (int) event.getY();
                    break;

                case MotionEvent.ACTION_MOVE:
                    stopX = (int) event.getX();
                    stopY = (int) event.getY();
                    this.invalidate();
                    break;

                case MotionEvent.ACTION_UP:
                    // 손가락을 떼면 현재 설정된 모드에 맞는 객체를 생성, 추가
                    Shape shape = null;
                    if (curShape == LINE) shape = new Line();
                    else if (curShape == CIRCLE) shape = new Circle();
                    else if (curShape == RECTANGLE) shape = new Rect();

                    if (shape != null) {
                        shape.startX = startX;
                        shape.startY = startY;
                        shape.stopX = stopX;
                        shape.stopY = stopY;
                        shapeList.add(shape); // 리스트에 저장!
                    }

                    // 미리보기 좌표 초기화 후 다시 그리기
                    startX = -1;
                    startY = -1;
                    stopX = -1;
                    stopY = -1;
                    this.invalidate();
                    break;
            }
            return true;
        }
    }
}