package com.cloud.paramedics.iotdevices.stethoscope;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

import java.util.LinkedList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 * AudioTrackPlayer class class.
 */
public class AudioTrackPlayer {

    private static AudioTrack mAudioTrack;
    private ExecutorService mSigleExecutorService = Executors.newSingleThreadExecutor();
    private int minBufferSize;
    private int streamType = AudioManager.STREAM_MUSIC;
    private int sampleRate = 8000;
    private int channelConfig = AudioFormat.CHANNEL_OUT_MONO;
    private int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
    private int mode = AudioTrack.MODE_STREAM;

    private static LinkedList<short[]> mInputQuene = new LinkedList<>();
    private final ConcurrentLinkedQueue<short[]> dataQueue = new ConcurrentLinkedQueue<>();
    private static boolean isStart = false; //控制是否播放


    public AudioTrackPlayer(){
        streamType = AudioManager.STREAM_MUSIC;
        sampleRate = 8000;
        channelConfig = AudioFormat.CHANNEL_OUT_MONO;
        audioFormat = AudioFormat.ENCODING_PCM_16BIT;
        mode = AudioTrack.MODE_STREAM;
        minBufferSize = AudioTrack.getMinBufferSize(sampleRate,channelConfig,audioFormat);
        mAudioTrack = new AudioTrack(streamType, sampleRate, channelConfig, audioFormat, minBufferSize*2, mode);
        mSigleExecutorService = Executors.newSingleThreadExecutor();

    }


    public void writeData(short[] data){

        if (!isStart){
            return;
        }
//        synchronized (mInputQuene){
//            mInputQuene.add(data);
//        }
        dataQueue.add(data);

    }

    public void play(){
        isStart = true;
        mInputQuene.clear();
        if (mAudioTrack == null){
            mAudioTrack = new AudioTrack(streamType, sampleRate, channelConfig, audioFormat, minBufferSize*2, mode);
        }
        mAudioTrack.play();
        mSigleExecutorService.execute(playRun);

    }

//    private Runnable playRun = new Runnable() {
//        @Override
//        public void run() {
////            mAudioTrack.play();
//            while (isStart){
//                synchronized (mInputQuene){
//
//                    if (mInputQuene!=null && mInputQuene.size()>0){
//                        short[] data = mInputQuene.getFirst().clone();
//                        mAudioTrack.write(data,0,data.length);
//                        mInputQuene.removeFirst();
//
//                    }else {
//                        Thread.yield();
//                    }
//                }
//            }
//        }
//    };

    private Runnable playRun = new Runnable() {
        @Override
        public void run() {
//            mAudioTrack.play();
            while (isStart){
                if (!dataQueue.isEmpty()) {
                    short[] data = dataQueue.poll();
                    mAudioTrack.write(data,0,data.length);
                }else {
                    Thread.yield();
                }

            }
        }
    };

    public void stop() {
        if ((mAudioTrack != null) && (mAudioTrack.getState() == AudioTrack.STATE_INITIALIZED)) {
            if (mAudioTrack.getPlayState() != AudioTrack.PLAYSTATE_STOPPED) {
                isStart = false;
                dataQueue.clear();
                mAudioTrack.pause();
                mAudioTrack.flush();
                mAudioTrack.release();
                mAudioTrack = null;
            }
        }

    }

    public void release(){

        try {
            if (mAudioTrack != null) {
                isStart = false;
                stop();
                mAudioTrack.release();
                mAudioTrack = null;
                mInputQuene.clear();
                mInputQuene = null;
                dataQueue.clear();
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
        }

    }

}
