package com.cloud.paramedics.iotdevices.ecg;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.cloud.paramedics.R;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * ChartView class class.
 */
public class ChartView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    public static final int TIME_IN_FRAME = 30;

    private SurfaceHolder mHolder;
    private Canvas mCanvas;

    private Thread t;

    private boolean isRunning;

    private Paint linePaint;

    private List<PointF> datas;

    private float gapX = 0.2f;

    private int delGap = 50;

    private int index = 0;

    private PointF startPoint;
    private PointF endPoint;

    private boolean isDelEffect = true;

    private boolean isDraw = false;

    private Path path1, path2;

    private int pointIndex;
    private List<Integer> nativeDatas = null;

    volatile ThreadPoolExecutor singleThreadExecutor;

    private  int sampleRate = 512;
    private int drawPointCostTime = Math.round(1000F/512);

    private int pagerSpeed = 1;

    private float gain = 1f;

    private int allDataSize;
    private float totalLattices;
    private float dataSpacing;
    private float mViewWidth;
    private float mViewHalfHeight;
    private float xS;



    public ChartView(Context context) {
        this(context, null);
    }

    public ChartView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        mHolder = getHolder();
        mHolder.addCallback(this);

        setZOrderOnTop(true);
        mHolder.setFormat(PixelFormat.TRANSLUCENT);

        setFocusable(true);
        setFocusableInTouchMode(true);
        this.setKeepScreenOn(true);

        linePaint = new Paint();

        linePaint.setStrokeWidth(5f);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setAntiAlias(true);
        linePaint.setColor(getResources().getColor(R.color.textColorAccent));


        datas = new ArrayList<PointF>();

    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {

        isRunning = true;
        t = new Thread(this);
        t.start();

        startSingleThreadExecutor();
    }


    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {

    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mViewWidth = getWidth();
        mViewHalfHeight = getHeight() / 2.0f;
        xS = EcgBackgroundView.xS;
        totalLattices = EcgBackgroundView.totalLattices;
        final float dataPerLattice = sampleRate / (25.0f * pagerSpeed);
        allDataSize = (int) (totalLattices * dataPerLattice);
        dataSpacing = xS / dataPerLattice;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isRunning = false;

        if (datas != null) {
            datas.clear();
        }

        if (mHolder != null) {
            mHolder.removeCallback(null);
        }

        if (singleThreadExecutor != null && !singleThreadExecutor.isShutdown()) {
            singleThreadExecutor.shutdownNow();
        }


        index = 0;
    }

    @Override
    public void run() {
        while (isRunning) {
            if (isDraw) {
                long startTime = System.currentTimeMillis();
                draw();
                isDraw = false;
                long endTime = System.currentTimeMillis();
                int diffTime = (int) (endTime - startTime);
                while (diffTime <= TIME_IN_FRAME) {
                    diffTime = (int) (System.currentTimeMillis() - startTime);
                    Thread.yield();
                }
            }
        }
    }

    public synchronized void draw() {
        try {
            mCanvas = mHolder.lockCanvas();
            if (mCanvas != null) {
                mCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
                mCanvas.setDrawFilter(new PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
                drawLine();
            }
        } catch (Exception e) {
        } finally {
            if (mCanvas != null)
                mHolder.unlockCanvasAndPost(mCanvas);
        }
    }

    private void drawLine() {
        if (datas == null) {
            datas = new ArrayList<PointF>();
        }

        if (datas.size() < 4) {
            return;
        }

        if (startPoint == null || endPoint == null) {
            startPoint = new PointF();
            endPoint = new PointF();
        } else {
            startPoint.set(0, mViewHalfHeight / 2);
            endPoint.set(0, mViewHalfHeight / 2);
        }

        int size = datas.size();

        if (path1 == null) {
            path1 = new Path();
        } else {
            path1.reset();
        }

        path1.moveTo(datas.get(1).x, datas.get(1).y);
        for (int i = 2; i < index; i++) {
            path1.lineTo(datas.get(i).x, datas.get(i).y);
        }

        if (!isDelEffect || size < allDataSize || (index + delGap + 2) >= allDataSize) {
            mCanvas.drawPath(path1, linePaint);
            return;
        }

        if (path2 == null) {
            path2 = new Path();
        } else {
            path2.reset();
        }

        path2.moveTo(datas.get(index + delGap).x, datas.get(index + delGap).y);
        for (int i = index + delGap + 1; i < size - 1; i++) {
            path2.lineTo(datas.get(i).x, datas.get(i).y);
        }

        mCanvas.drawPath(path1, linePaint);
        mCanvas.drawPath(path2, linePaint);
    }


    public synchronized void addPoint(int y) {
        if (!isRunning) {
            return;
        }
        isClearData = false;
        if (nativeDatas == null) {
            nativeDatas = new ArrayList<>();
        }
        nativeDatas.add(y);
        if (sampleRate == 200){
            if (nativeDatas.size() >= 64) {
                addPointThreadExecutor(nativeDatas);
                nativeDatas = new ArrayList<>();
            }
        }else if (sampleRate == 512) {
            if (nativeDatas.size() >= 256) {
                addPointThreadExecutor(nativeDatas);
                nativeDatas = new ArrayList<>();
            }
        }
    }

    public synchronized void addPointThreadExecutor(final List<Integer> datas) {
        if (!isRunning) {
            return;
        }
        if (datas == null) {
            return;
        }
        if (singleThreadExecutor == null || singleThreadExecutor.isShutdown()) {
            startSingleThreadExecutor();
            return;
        }
        int threadQueueSize = singleThreadExecutor.getQueue().size();
        if (threadQueueSize >= 5) {
            Log.e("ChartView" ,"" + singleThreadExecutor.getQueue().size());
            return;
        }

        try {
            singleThreadExecutor.execute(() -> {
                List<Integer> nativeData = datas;
                for (int i = 0; i < nativeData.size(); i++) {
                    if (isClearData){
                        break;
                    }
                    if (sampleRate == 512) {
                        if (threadQueueSize >2){
                            if (i % 8 == 0) {
                                SystemClock.sleep(drawPointCostTime*8L - 2);
                            }
                        }else {
                            if (i % 8 == 0) {
                                SystemClock.sleep(drawPointCostTime*8L - 1);
                            }
                        }

                    }else if (sampleRate == 200) {

                        if (threadQueueSize >2){
                            if (i % 2 == 0) {
                                SystemClock.sleep(8);
                            }
                        }else {
                            if (i % 2 == 0) {
                                SystemClock.sleep(10);
                            }
                        }


                    }

                    addNativePoint(nativeData.get(i));
                }
            });
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void addNativePoint(int y) {
        if (!isRunning) {
            return;
        }

        if (datas == null) {
            datas = new ArrayList<>();
        }

        if (this.sampleRate == 512){
            y = (int) (mViewHalfHeight + y * 18.3 / 128 * xS / 100 * gain);
        }else if (this.sampleRate == 200){
            float realMv = calcRealMv(y);
            y = (int) (mViewHalfHeight + realMv * xS * gain * 10);
        }

        if (y > (mViewHalfHeight*2)) {
            y = (int) mViewHalfHeight*2;
        } else if (y < 0) {
            y = 0;
        }

        if (datas.size() < allDataSize) {
            PointF point = new PointF(index * dataSpacing, y);
            datas.add(point);
        } else {
            datas.get(index).set(index * dataSpacing, y);
        }

        index++;

        if (index >= allDataSize) {
            index = 0;
        }

        isDraw = true;

    }
    private boolean isClearData = false;
    public void clearDatas() {
        if (datas != null) {
            datas.clear();
        }
        isClearData = true;
        startSingleThreadExecutor();
        index = 0;
        draw();
    }



    public void drawView() {
        isDraw = true;
    }

    public void setDelGap(int delGap) {
        this.delGap = delGap;
    }

    public void setIsDelEffect(boolean isDelEffect) {
        this.isDelEffect = isDelEffect;
    }


    protected void startSingleThreadExecutor() {
        if (singleThreadExecutor != null && !singleThreadExecutor.isShutdown()) {
            singleThreadExecutor.shutdownNow();
        }

        singleThreadExecutor = new ThreadPoolExecutor(1, 1,
                0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(10));
    }

    public void setPagerSpeed(int pagerSpeed) {
        this.pagerSpeed = pagerSpeed;
    }

    public void setGain(float gain) {
        if (this.sampleRate == 512){
            this.gain = gain;
        } else if (this.sampleRate == 200){
            this.gain = gain;
        }

    }

    public float getGain() {
        return gain;
    }

    public void setSampleRate(int sampleRate) {
        this.sampleRate = sampleRate;
        final float dataPerLattice = sampleRate / (25.0f * pagerSpeed);
        allDataSize = (int) (totalLattices * dataPerLattice);
        dataSpacing = xS / dataPerLattice;
        drawPointCostTime = Math.round(1000F/sampleRate);
    }


    private float calcRealMv(int point){

        return (float) (((point) * 12.247 / 9.5 /8)/1000);

    }

}
