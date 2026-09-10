package sonas.griever.shopee.core;

import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;

import griever.app.tools.GPref;
import sonas.griever.shopee.amain.R;

public class TTSManager {

    private TextToSpeech tts;
    private Context mContext;

    public TextToSpeech getTTS(){
        return tts;
    }

    public TTSManager(Context context) {
        mContext = context;
    }

    // TTS文字轉語音
    public void createLanguageTTS() {
        if (tts == null) {
            try {
                tts = new TextToSpeech(mContext,
                        new android.speech.tts.TextToSpeech.OnInitListener() {
                            @Override
                            public void onInit(int arg0) {
                                try {
                                    System.out.println("TextToSpeech onInit:"
                                            + arg0);
                                    // TTS 初始化成功
                                    if (arg0 == TextToSpeech.SUCCESS) {
                                        setLanguage(Locale.TAIWAN);
                                        tts.setOnUtteranceProgressListener(TTSListener);
                                    }

                                    try {
                                        Locale[] ls = Locale
                                                .getAvailableLocales();
                                        for (Locale l : ls) {
//                                            System.out.println("TTS CHECK:"
//                                                    + l.getCountry() + ","
//                                                    + l.getDisplayName()
//                                                    + "," + l.getLanguage());
//                                            if (tts.isLanguageAvailable(l) == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
//                                                System.out.println("TTS:"
//                                                        + l.getCountry() + ","
//                                                        + l.getDisplayName()
//                                                        + "," + l.getLanguage());
//                                            }
                                        }
                                    } catch (Exception e) {
//                                        e.printStackTrace();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // private boolean IsZH = true;
    private Locale NowLang = Locale.TAIWAN;// 英文需使用Locale.US

    public void setLanguage(String lang) {
        try {
            Locale[] ls = Locale.getAvailableLocales();
            for (Locale l : ls) {
                if (l.getLanguage() != null && l.getLanguage().equals(lang)) {
                    setLanguage(l);
                    System.out.println("setLanguage:" + lang + " success");
                    return;
                }
            }
            System.out.println("setLanguage:" + lang + " fail");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setLanguage(Locale lang) {
        try {
            if (lang.getLanguage() == NowLang.getLanguage()) {
                return;
            }
            // Locale l = is_zh ? Locale.TAIWAN : Locale.US; // 不要用
            // Locale.ENGLISH,
            // System.out.println("TextToSpeech isLanguageAvailable:"
            // + l.getCountry() + " > " + tts.isLanguageAvailable(l));
            int is_available = tts.isLanguageAvailable(lang);
            if (is_available == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                tts.setLanguage(lang);
                NowLang = lang;
                System.out.println("Set Language > " + lang.getLanguage());
            } else {
                System.out
                        .println("Set Language now available:" + is_available);
                lang = Locale.US;
                tts.setLanguage(lang);
                NowLang = lang;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public UtteranceProgressListener TTSListener = new UtteranceProgressListener() {
        @Override
        public void onStart(String s) {

        }

        @Override
        public void onDone(String s) {

        }

        @Override
        public void onError(String s) {

        }
    };

    public void releaseTTS() {
        try {
            if (tts != null) {
                tts.shutdown();
                tts = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int speak(java.lang.String text, Locale lang) {
        if (tts == null) {
            createLanguageTTS();
        }
        if (tts != null) {
            if (!NowLang.getCountry().equals(lang)) {
                setLanguage(lang);
            }
            return speak(text);
        } else {
            return -1;
        }
    }

    public int speak(java.lang.String text, String lang) {
        if (tts == null) {
            createLanguageTTS();
        }
        if (tts != null) {
            if (!NowLang.getCountry().equals(lang)) {
                setLanguage(lang);
            }
            return speak(text);
        } else {
            return -1;
        }
    }

    private int speak(java.lang.String text) {
        if (tts != null) {
            int audio_volume = 1;
            try {
                audio_volume = GPref.getPrefInt(mContext,
                        R.string.pref_audio_volume, 10);
            } catch (Exception e) {
            }
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,
                    audio_volume / 10f); //
            return tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, null);
        } else {
            return -1;
        }
    }

}
