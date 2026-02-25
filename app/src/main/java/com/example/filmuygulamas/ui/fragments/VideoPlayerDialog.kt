package com.example.filmuygulamas.ui.fragments

import com.example.filmuygulamas.R

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.fragment.app.DialogFragment
import com.example.filmuygulamas.databinding.DialogVideoPlayerBinding

class VideoPlayerDialog : DialogFragment() {

    private var _binding: DialogVideoPlayerBinding? = null
    private val binding get() = _binding!!
    
    private var videoKey: String = ""

    companion object {
        private const val TAG = "VideoPlayerDialog"
        private const val ARG_VIDEO_KEY = "video_key"
        
        fun newInstance(videoKey: String): VideoPlayerDialog {
            val fragment = VideoPlayerDialog()
            val args = Bundle()
            args.putString(ARG_VIDEO_KEY, videoKey)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        arguments?.let {
            videoKey = it.getString(ARG_VIDEO_KEY, "")
        }
        Log.d(TAG, "onCreate - videoKey: $videoKey")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogVideoPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonClose.setOnClickListener {
            dismiss()
        }

        setupWebView()
        
        if (videoKey.isNotEmpty()) {
            loadYouTubeVideo(videoKey)
        } else {
            Log.e(TAG, "Video key boş!")
            dismiss()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webViewVideo.apply {
            // Hardware acceleration
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                javaScriptCanOpenWindowsAutomatically = true
                cacheMode = WebSettings.LOAD_NO_CACHE
                allowFileAccess = true
                allowContentAccess = true
                setSupportMultipleWindows(true)
            }
            
            webChromeClient = object : WebChromeClient() {
                // Tam ekran video desteği
                private var customView: View? = null
                private var customViewCallback: CustomViewCallback? = null
                
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    super.onShowCustomView(view, callback)
                    customView = view
                    customViewCallback = callback
                    Log.d(TAG, "onShowCustomView")
                }
                
                override fun onHideCustomView() {
                    super.onHideCustomView()
                    customView = null
                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null
                    Log.d(TAG, "onHideCustomView")
                }
                
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    if (newProgress % 25 == 0) {
                        Log.d(TAG, "WebView progress: $newProgress%")
                    }
                }
            }
            
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url?.toString() ?: return false
                    Log.d(TAG, "URL loading: $url")
                    // YouTube ve Google domain'lerinde kal
                    if (url.contains("youtube.com") || url.contains("google.com") || url.contains("googleapis.com")) {
                        return false
                    }
                    return false
                }
                
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    Log.d(TAG, "Page finished: $url")
                }
            }
        }
    }

    private fun loadYouTubeVideo(videoKey: String) {
        Log.d(TAG, "Loading YouTube video with IFrame API: $videoKey")
        
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                <style>
                    * { margin: 0; padding: 0; box-sizing: border-box; }
                    html, body { 
                        width: 100%; 
                        height: 100%; 
                        background: #000; 
                        overflow: hidden;
                    }
                    #player-container {
                        position: absolute;
                        top: 50%;
                        left: 0;
                        right: 0;
                        transform: translateY(-50%);
                        width: 100%;
                        padding-bottom: 56.25%;
                        height: 0;
                    }
                    #player {
                        position: absolute;
                        top: 0;
                        left: 0;
                        width: 100%;
                        height: 100%;
                    }
                </style>
            </head>
            <body>
                <div id="player-container">
                    <div id="player"></div>
                </div>
                <script>
                    var tag = document.createElement('script');
                    tag.src = "https://www.youtube.com/iframe_api";
                    var firstScriptTag = document.getElementsByTagName('script')[0];
                    firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

                    var player;
                    function onYouTubeIframeAPIReady() {
                        player = new YT.Player('player', {
                            videoId: '$videoKey',
                            playerVars: {
                                'autoplay': 1,
                                'playsinline': 1,
                                'rel': 0,
                                'modestbranding': 1,
                                'controls': 1,
                                'showinfo': 0,
                                'fs': 1,
                                'iv_load_policy': 3,
                                'cc_load_policy': 0
                            },
                            events: {
                                'onReady': onPlayerReady,
                                'onError': onPlayerError
                            }
                        });
                    }

                    function onPlayerReady(event) {
                        event.target.playVideo();
                    }

                    function onPlayerError(event) {
                        console.log('Player error: ' + event.data);
                    }
                </script>
            </body>
            </html>
        """.trimIndent()
        
        binding.webViewVideo.loadDataWithBaseURL(
            "https://www.youtube.com",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.apply {
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
            )
            addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        return dialog
    }

    override fun onPause() {
        super.onPause()
        binding.webViewVideo.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.webViewVideo.onResume()
    }

    override fun onDestroyView() {
        binding.webViewVideo.stopLoading()
        binding.webViewVideo.loadUrl("about:blank")
        binding.webViewVideo.destroy()
        super.onDestroyView()
        _binding = null
    }
}

