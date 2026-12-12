package com.example.itantra

import android.Manifest
import androidx.compose.material.icons.filled.Pause
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.itantra.audio.capture.MicrophoneRecorder
import com.example.itantra.communication.BlueWifiViewModel
import com.example.itantra.communication.SocketManager
import com.example.itantra.viewmodel.CommunicationViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Translate
import com.example.itantra.translator.IndicTrans2Translator
import com.example.itantra.translator.TamilTranslationTest

//import com.example.itantra.translator.IndicTrans2Translator

private val Black = Color(0xFF000000)
private val Maroon = Color(0xFF800020)
private val Charcoal = Color(0xFF121212)
private val White = Color(0xFFFFFFFF)
private val Crimson = Color(0xFFDC143C)

class MainActivity : ComponentActivity() {

    private lateinit var blueWifiViewModel: BlueWifiViewModel
    private lateinit var communicationViewModel: CommunicationViewModel

    private val microphonePermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("TamilTranslationTest", "TEST STARTED")
        TamilTranslationTest(this).runTest()
        val ortTest = OrtTest()
        ortTest.test()
        val translator = IndicTrans2Translator(this)
        translator.printModelInfo()
        blueWifiViewModel =
            ViewModelProvider(this)[BlueWifiViewModel::class.java]

        communicationViewModel =
            ViewModelProvider(this)[CommunicationViewModel::class.java]


        requestMicrophonePermission()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = White
                ) {
                    ITantraApp(
                        blueWifiViewModel = blueWifiViewModel,
                        communicationViewModel = communicationViewModel
                    )
                }
            }
        }
    }

    private fun requestMicrophonePermission() {
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            microphonePermissionLauncher.launch(
                Manifest.permission.RECORD_AUDIO
            )
        }
    }
}

/* ---------------------------------------------------------
   MAIN APP
   --------------------------------------------------------- */

@Composable
fun ITantraApp(
    blueWifiViewModel: BlueWifiViewModel,
    communicationViewModel: CommunicationViewModel
) {
    var currentScreen by remember {
        mutableStateOf("language")
    }

    var selectedLanguage by remember {
        mutableStateOf<String?>(null)
    }

    /*
     * Bottom navigation inside the connected application.
     */
    var appTab by remember {
        mutableStateOf("communicate")
    }

    when (currentScreen) {

        /*
         * ---------------------------------------------
         * LANGUAGE
         * ---------------------------------------------
         */

        "language" -> {

            LanguageScreen(
                onLanguageSelected = { language ->

                    selectedLanguage = language

                    currentScreen = "devices"
                }
            )
        }

        /*
         * ---------------------------------------------
         * INITIAL DEVICE CONNECTION
         * ---------------------------------------------
         */

        "devices" -> {

            DeviceScreen(

                viewModel = blueWifiViewModel,

                onDeviceConnected = {

                    appTab = "communicate"

                    currentScreen = "connectedApp"
                },

                onBack = {

                    currentScreen = "language"
                }
            )
        }

        /*
         * ---------------------------------------------
         * CONNECTED APPLICATION
         * ---------------------------------------------
         */

        "connectedApp" -> {

            when (appTab) {

                /*
                 * COMMUNICATE
                 */

                "communicate" -> {

                    CommunicationScreen(

                        viewModel =
                            communicationViewModel,

                        selectedLanguage =
                            selectedLanguage ?: "தமிழ்",

                        onBack = {

                            /*
                             * Back from the connected
                             * application goes to the
                             * initial device screen.
                             */
                            currentScreen = "devices"
                        },

                        onCommunicate = {

                            appTab = "communicate"
                        },

                        onDevices = {

                            appTab = "devices"
                        },

                        onHistory = {

                            appTab = "history"
                        },

                        onSettings = {

                            appTab = "settings"
                        }
                    )
                }

                /*
                 * CONNECTED DEVICES
                 *
                 * IMPORTANT:
                 * This is NOT DeviceScreen().
                 *
                 * It does not disconnect the socket.
                 */

                "devices" -> {

                    ConnectedDevicesScreen(

                        onCommunicate = {
                            appTab = "communicate"
                        },

                        onDevices = {
                            appTab = "devices"
                        },

                        onHistory = {
                            appTab = "history"
                        },

                        onSettings = {
                            appTab = "settings"
                        }
                    )
                }

                /*
                 * HISTORY
                 */

                "history" -> HistoryScreen(
                    viewModel = communicationViewModel,
                    onCommunicate = { appTab = "communicate" },
                    onDevices = { appTab = "devices" },
                    onHistory = { appTab = "history" },
                    onSettings = { appTab = "settings" }
                )

                /*
                 * SETTINGS
                 */

                "settings" -> {

                    SettingsScreen(

                        selectedLanguage =
                            selectedLanguage ?: "தமிழ்",

                        onCommunicate = {
                            appTab = "communicate"
                        },

                        onDevices = {
                            appTab = "devices"
                        },

                        onHistory = {
                            appTab = "history"
                        },

                        onSettings = {
                            appTab = "settings"
                        }
                    )
                }
            }
        }
    }
}

/* ---------------------------------------------------------
   LANGUAGE SCREEN
   --------------------------------------------------------- */

@Composable
fun LanguageScreen(
    onLanguageSelected: (String) -> Unit
) {
    val languages = listOf(
        "தமிழ்" to "Tamil",
        "हिन्दी" to "Hindi",
        "తెలుగు" to "Telugu",
        "ಕನ್ನಡ" to "Kannada",
        "മലയാളം" to "Malayalam",
        "বাংলা" to "Bengali",
        "मराठी" to "Marathi",
        "ગુજરાતી" to "Gujarati",
        "ਪੰਜਾਬੀ" to "Punjabi",
        "اردو" to "Urdu",
        "English" to "English"
    )

    var selectedLanguage by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "iTantra",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Select your language",
            style = MaterialTheme.typography.titleMedium,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(30.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(languages) { (nativeName, englishName) ->

                val isSelected =
                    selectedLanguage == nativeName

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            if (isSelected) Maroon
                            else Color(0xFFF2F2F2)
                    ),
                    onClick = {
                        selectedLanguage = nativeName
                    }
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = nativeName,
                                fontWeight = FontWeight.Bold,
                                color =
                                    if (isSelected) White
                                    else Black
                            )

                            Text(
                                text = englishName,
                                color =
                                    if (isSelected)
                                        White.copy(alpha = 0.8f)
                                    else Color.DarkGray
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = White
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedLanguage != null,
            onClick = {
                selectedLanguage?.let {
                    onLanguageSelected(it)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                disabledContainerColor = Color.LightGray
            )
        ) {
            Text("Continue")
        }
    }
}

/* ---------------------------------------------------------
   DEVICE SCREEN
   --------------------------------------------------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceScreen(
    viewModel: BlueWifiViewModel,
    onDeviceConnected: () -> Unit,
    onBack: () -> Unit
) {
    val devices by viewModel.discoveredDevices.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()

    var selectedDevice by remember {
        mutableStateOf<android.net.nsd.NsdServiceInfo?>(null)
    }

    // True ONLY after the user presses Connect
    var connectionRequested by remember {
        mutableStateOf(false)
    }

    /*
     * Reset when entering the Devices screen.
     */
    LaunchedEffect(Unit) {
        connectionRequested = false
        selectedDevice = null
        viewModel.disconnect()
    }

    /*
     * Navigate ONLY after:
     * 1. User pressed Connect
     * 2. Actual TCP connection succeeded
     */
    LaunchedEffect(connectionState, connectionRequested) {

        if (
            connectionRequested &&
            connectionState is SocketManager.ConnectionState.Connected
        ) {
            onDeviceConnected()
        }
    }

    /*
     * Determine whether an actual connection attempt
     * is currently happening.
     *
     * Discovery/hosting states are NOT treated as
     * actual connection attempts.
     */
    val isActuallyConnecting =
        connectionRequested &&
                connectionState is SocketManager.ConnectionState.Connecting &&
                (connectionState as SocketManager.ConnectionState.Connecting)
                    .status
                    .contains("Connecting to", ignoreCase = true)

    /*
     * Clean status text for the UI.
     */
    val statusText = when (val state = connectionState) {

        is SocketManager.ConnectionState.Disconnected ->
            "Ready to connect"

        is SocketManager.ConnectionState.Connecting -> {

            if (
                state.status.contains(
                    "Searching",
                    ignoreCase = true
                )
            ) {
                "Searching for nearby devices..."
            } else if (
                state.status.contains(
                    "Host active",
                    ignoreCase = true
                )
            ) {
                "Waiting for another device..."
            } else if (
                state.status.contains(
                    "Connecting to",
                    ignoreCase = true
                )
            ) {
                state.status
            } else {
                state.status
            }
        }

        is SocketManager.ConnectionState.Connected ->
            "Connected"

        is SocketManager.ConnectionState.Error ->
            state.message
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nearby Devices",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {

            Text(
                text = "Connect to another iTantra device",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Both phones can discover and connect to each other.",
                color = Color.DarkGray
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            /*
             * FIND NEARBY DEVICES
             *
             * This only starts hosting + discovery.
             * It does NOT connect to a selected device.
             */
            Button(
                modifier = Modifier.fillMaxWidth(),

                onClick = {

                    connectionRequested = false
                    selectedDevice = null

                    viewModel.startNearbyDevices()
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = Maroon
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.size(8.dp)
                )

                Text("Find Nearby Devices")
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            /*
             * STATUS
             */
            Text(
                text = "Status: $statusText",
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            /*
             * DEVICE LIST
             */
            if (devices.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Devices,
                            contentDescription = null,
                            modifier = Modifier.size(50.dp),
                            tint = Color.Gray
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "No devices found",
                            color = Color.Gray
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = "Tap Find Nearby Devices",
                            color = Color.Gray
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(devices) { device ->

                        val isSelected =
                            selectedDevice == device

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),

                            shape =
                                RoundedCornerShape(14.dp),

                            colors =
                                CardDefaults.cardColors(
                                    containerColor =
                                        if (isSelected)
                                            Color(0xFFFFE8ED)
                                        else
                                            Color(0xFFF5F5F5)
                                ),

                            onClick = {

                                /*
                                 * IMPORTANT:
                                 *
                                 * Selecting a device does
                                 * NOT connect to it.
                                 */
                                selectedDevice = device

                                android.util.Log.d(
                                    "DeviceScreen",
                                    "DEVICE SELECTED: ${device.serviceName} " +
                                            "${device.host?.hostAddress}:${device.port}"
                                )
                            }
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier =
                                        Modifier.weight(1f)
                                ) {

                                    Text(
                                        text =
                                            device.serviceName
                                                ?: "iTantra Device",

                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    Text(
                                        text =
                                            device.host?.hostAddress
                                                ?.let {
                                                    "Available • $it:${device.port}"
                                                }
                                                ?: "Nearby device",

                                        color = Color.Gray
                                    )
                                }

                                if (isSelected) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Check,

                                        contentDescription =
                                            "Selected",

                                        tint = Maroon
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            /*
             * CONNECT BUTTON
             *
             * This is the ONLY place where
             * connectToDevice() is called.
             */
            Button(
                modifier = Modifier.fillMaxWidth(),

                enabled =
                    selectedDevice != null &&
                            !connectionRequested,

                onClick = {

                    val device = selectedDevice

                    if (device != null) {

                        android.util.Log.d(
                            "DeviceScreen",
                            "CONNECT CLICKED: " +
                                    "${device.serviceName} " +
                                    "${device.host?.hostAddress}:${device.port}"
                        )

                        connectionRequested = true

                        viewModel.connectToDevice(device)
                    }
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = Maroon,

                    disabledContainerColor =
                        Color.LightGray
                )
            ) {

                when {

                    isActuallyConnecting -> {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(18.dp),

                            color = White,

                            strokeWidth = 2.dp
                        )

                        Spacer(
                            modifier =
                                Modifier.size(8.dp)
                        )

                        Text("Connecting...")
                    }

                    connectionState is
                            SocketManager.ConnectionState.Connected -> {

                        Text("Connected")
                    }

                    connectionRequested -> {

                        Text("Connecting...")
                    }

                    else -> {

                        Text("Connect →")
                    }
                }
            }
        }
    }
}
/* ---------------------------------------------------------
   COMMUNICATION SCREEN
   --------------------------------------------------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunicationScreen(
    viewModel: CommunicationViewModel,
    selectedLanguage: String,
    onBack: () -> Unit,
    onCommunicate: () -> Unit,
    onDevices: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val transcriptionResult by viewModel.transcriptionResult.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val ttsError by viewModel.ttsError.collectAsState()

    var messageText by remember {
        mutableStateOf("")
    }

    var isRecording by remember {
        mutableStateOf(false)
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val microphoneRecorder = remember {
        MicrophoneRecorder()
    }

    /*
     * Automatically scroll to newest message
     */
    LaunchedEffect(chatMessages.size) {

        if (chatMessages.isNotEmpty()) {

            listState.animateScrollToItem(
                chatMessages.lastIndex
            )
        }
    }

    /*
     * Release recorder when screen is destroyed
     */
    DisposableEffect(Unit) {

        onDispose {
            microphoneRecorder.release()
        }
    }

    Scaffold(

        /*
         * TOP BAR
         */
        topBar = {

            TopAppBar(

                title = {

                    Column {

                        Text(
                            text = "Communicate",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = selectedLanguage,
                            style =
                                MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                },

                navigationIcon = {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,

                            contentDescription =
                                "Back"
                        )
                    }
                }
            )
        },

        /*
         * BOTTOM AREA
         */
        bottomBar = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Black)
                    .imePadding()
            ) {

                /*
                 * TTS ERROR
                 */
                if (ttsError.isNotBlank()) {

                    Text(
                        text = ttsError,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 4.dp
                            ),

                        color = Crimson,

                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }

                /*
                 * INPUT ROW
                 */
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    /*
                     * TEXT INPUT
                     */
                    OutlinedTextField(

                        value = messageText,

                        onValueChange = {
                            messageText = it
                        },

                        modifier =
                            Modifier.weight(1f),

                        placeholder = {
                            Text(
                                text =
                                    "Type a message..."
                            )
                        },

                        singleLine = true,

                        shape =
                            RoundedCornerShape(24.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(6.dp)
                    )

                    /*
                     * SEND BUTTON
                     */
                    IconButton(

                        onClick = {

                            if (messageText.isNotBlank()) {

                                viewModel.sendTextMessage(
                                    messageText.trim()
                                )

                                messageText = ""
                            }
                        },

                        enabled =
                            messageText.isNotBlank(),

                        modifier = Modifier
                            .size(48.dp)
                            .background(

                                color =
                                    if (
                                        messageText.isNotBlank()
                                    ) {
                                        Maroon
                                    } else {
                                        Color.LightGray
                                    },

                                shape =
                                    CircleShape
                            )
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Send,

                            contentDescription =
                                "Send",

                            tint = White
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.width(6.dp)
                    )

                    /*
                     * PUSH-TO-TALK
                     *
                     * HOLD = RECORD
                     * RELEASE = PROCESS
                     */
                    Column(
                        modifier =
                            Modifier.width(64.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Box(

                            modifier = Modifier
                                .size(48.dp)

                                .background(

                                    color =
                                        if (isRecording) {
                                            Crimson
                                        } else {
                                            Maroon
                                        },

                                    shape =
                                        CircleShape
                                )

                                .pointerInput(Unit) {

                                    detectTapGestures(

                                        onPress = {

                                            try {

                                                /*
                                                 * START RECORDING
                                                 */
                                                microphoneRecorder
                                                    .startRecording()

                                                isRecording = true

                                                /*
                                                 * Wait until
                                                 * finger release
                                                 */
                                                tryAwaitRelease()

                                            } catch (
                                                e: Exception
                                            ) {

                                                isRecording = false
                                            }

                                            /*
                                             * STOP + PROCESS
                                             */
                                            if (isRecording) {

                                                isRecording = false

                                                coroutineScope.launch(
                                                    kotlinx.coroutines.Dispatchers.IO
                                                ) {

                                                    try {

                                                        val samples =
                                                            microphoneRecorder
                                                                .stopRecording()

                                                        val pcmBytes =
                                                            shortArrayToPcm16(
                                                                samples
                                                            )

                                                        viewModel
                                                            .processPttAudio(
                                                                pcmBytes
                                                            )

                                                    } catch (
                                                        e: Exception
                                                    ) {

                                                        // Recording failed
                                                    }
                                                }
                                            }
                                        }
                                    )
                                },

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Icon(

                                imageVector =
                                    if (isRecording) {
                                        Icons.Default.Stop
                                    } else {
                                        Icons.Default.Mic
                                    },

                                contentDescription =
                                    if (isRecording) {
                                        "Release to process"
                                    } else {
                                        "Push to Talk"
                                    },

                                tint = White,

                                modifier =
                                    Modifier.size(24.dp)
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(

                            text =
                                if (isRecording) {
                                    "Release"
                                } else {
                                    "Hold to talk"
                                },

                            color =
                                if (isRecording) {
                                    Crimson
                                } else {
                                    Color.Gray
                                },

                            style =
                                MaterialTheme.typography.labelSmall,

                            fontWeight =
                                if (isRecording) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },

                            maxLines = 1
                        )
                    }
                }

                /*
                 * RECORDING STATUS
                 */
                if (isRecording) {

                    Text(

                        text =
                            "Listening... Release to process",

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                bottom = 6.dp
                            ),

                        textAlign =
                            androidx.compose.ui.text.style.TextAlign.Center,

                        color = Crimson,

                        fontWeight =
                            FontWeight.Bold
                    )
                }

                /*
                 * BOTTOM NAVIGATION
                 */
                ConnectedBottomNavigation(

                    selectedTab =
                        "communicate",

                    onCommunicate =
                        onCommunicate,

                    onDevices =
                        onDevices,

                    onHistory =
                        onHistory,

                    onSettings =
                        onSettings
                )
            }
        }

    ) { paddingValues ->

        /*
         * CHAT AREA
         */
        LazyColumn(

            state = listState,

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(
                    horizontal = 12.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            /*
             * TOP SPACE
             */
            item {

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )
            }

            /*
             * CONNECTION STATUS
             */
            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                Charcoal
                        ),

                    shape =
                        RoundedCornerShape(12.dp)
                ) {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(

                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    Color(0xFF4CAF50),
                                    CircleShape
                                )
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text(

                            text =
                                "Connected",

                            color =
                                White,

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }

            /*
             * EMPTY CHAT
             */
            if (chatMessages.isEmpty()) {

                item {

                    Column(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 70.dp,
                                bottom = 40.dp
                            ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.Mic,

                            contentDescription =
                                null,

                            modifier =
                                Modifier.size(48.dp),

                            tint =
                                Maroon
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(

                            text =
                                "Ready to communicate",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(

                            text =
                                "Type a message or hold the microphone",

                            color =
                                Color.Gray
                        )
                    }
                }
            }

            /*
             * CHAT MESSAGES
             */
            items(

                items =
                    chatMessages,

                key = {

                    "${it.timestamp}_${it.text}_${it.isSentByMe}"
                }

            ) { message ->

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        if (message.isSentByMe) {
                            Arrangement.End
                        } else {
                            Arrangement.Start
                        }
                ) {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(
                                0.82f
                            ),

                        shape =
                            RoundedCornerShape(

                                topStart =
                                    18.dp,

                                topEnd =
                                    18.dp,

                                bottomStart =
                                    if (message.isSentByMe) {
                                        18.dp
                                    } else {
                                        4.dp
                                    },

                                bottomEnd =
                                    if (message.isSentByMe) {
                                        4.dp
                                    } else {
                                        18.dp
                                    }
                            ),

                        colors =
                            CardDefaults.cardColors(

                                containerColor =
                                    if (message.isSentByMe) {
                                        Maroon
                                    } else {
                                        Color(0xFFF0F0F0)
                                    }
                            )
                    ) {

                        Column(

                            modifier =
                                Modifier.padding(14.dp)
                        ) {

                            /*
                             * SENDER
                             */
                            Text(

                                text =
                                    if (message.isSentByMe) {
                                        "You"
                                    } else {
                                        "Received"
                                    },

                                fontWeight =
                                    FontWeight.Bold,

                                color =
                                    if (message.isSentByMe) {
                                        White
                                    } else {
                                        Maroon
                                    }
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            /*
                             * MESSAGE TEXT
                             */
                            Text(

                                text =
                                    message.text,

                                color =
                                    if (message.isSentByMe) {
                                        White
                                    } else {
                                        Black
                                    },

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )

                            /*
                             * PLAY / PAUSE
                             *
                             * Only received messages
                             * can be played.
                             */
                            if (!message.isSentByMe) {

                                Spacer(
                                    modifier =
                                        Modifier.height(8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isSpeaking) {
                                                viewModel.stopSpeaking()
                                            } else {
                                                viewModel.speakTranslation(
                                                    message.text,
                                                    languageToCode(selectedLanguage)
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) {
                                                Icons.Default.Pause
                                            } else {
                                                Icons.Default.PlayArrow
                                            },
                                            contentDescription = if (isSpeaking) "Pause" else "Play",
                                            tint = Maroon
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = message.text,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            /*
             * STT RESULT
             */
            if (transcriptionResult.isNotBlank()) {

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    Color(0xFFF8F8F8)
                            )
                    ) {

                        Column(

                            modifier =
                                Modifier.padding(14.dp)
                        ) {

                            Text(

                                text =
                                    "Speech Recognition",

                                fontWeight =
                                    FontWeight.Bold,

                                color =
                                    Maroon
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    transcriptionResult
                            )
                        }
                    }
                }
            }

            /*
             * PROCESSING
             */
            if (isProcessing) {

                item {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        horizontalArrangement =
                            Arrangement.Center,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        CircularProgressIndicator(

                            modifier =
                                Modifier.size(24.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(10.dp)
                        )

                        Text(
                            text =
                                "Processing..."
                        )
                    }
                }
            }

            /*
             * BOTTOM SPACE
             */
            item {

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: CommunicationViewModel,
    onCommunicate: () -> Unit,
    onDevices: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    val chatMessages by viewModel.chatMessages.collectAsState()

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "History",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Recent conversations",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }
            )
        },

        bottomBar = {
            ConnectedBottomNavigation(
                selectedTab = "history",
                onCommunicate = onCommunicate,
                onDevices = onDevices,
                onHistory = onHistory,
                onSettings = onSettings
            )
        }

    ) { paddingValues ->

        if (chatMessages.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            color = Color(0xFFFFE8ED),
                            shape = CircleShape
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.History,

                        contentDescription = null,

                        tint = Maroon,

                        modifier =
                            Modifier.size(32.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "No communication history",

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text =
                        "Your sent and received messages will appear here.",

                    color = Color.Gray,

                    textAlign =
                        androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Button(
                    onClick = onCommunicate,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    ),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Mic,

                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text("Start Communicating")
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                item {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "${chatMessages.size} message" +
                                if (chatMessages.size == 1) {
                                    ""
                                } else {
                                    "s"
                                },

                        color = Color.Gray,

                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }

                items(
                    items = chatMessages,
                    key = {
                        "${it.timestamp}_${it.text}_${it.isSentByMe}"
                    }
                ) { message ->

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(16.dp),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    if (message.isSentByMe) {
                                        Color(0xFFFFE8ED)
                                    } else {
                                        Color(0xFFF5F5F5)
                                    }
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        if (message.isSentByMe) {
                                            Icons.Default.Send
                                        } else {
                                            Icons.Default.PlayArrow
                                        },

                                    contentDescription = null,

                                    tint = Maroon,

                                    modifier =
                                        Modifier.size(20.dp)
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(8.dp)
                                )

                                Text(
                                    text =
                                        if (message.isSentByMe) {
                                            "Sent"
                                        } else {
                                            "Received"
                                        },

                                    color = Maroon,

                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            Text(
                                text = message.text,

                                color = Black,

                                style =
                                    MaterialTheme.typography.bodyLarge
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    formatHistoryTime(
                                        message.timestamp
                                    ),

                                color = Color.Gray,

                                style =
                                    MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                item {

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )
                }
            }
        }
    }
}
private fun formatHistoryTime(timestamp: Long): String {
    val formatter =
        java.text.SimpleDateFormat(
            "dd MMM • hh:mm a",
            java.util.Locale.getDefault()
        )

    return formatter.format(
        java.util.Date(timestamp)
    )
}

/* ---------------------------------------------------------
   RESULT CARD
   --------------------------------------------------------- */

@Composable
fun ResultCard(
    title: String,
    text: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F5F5)
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Maroon
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = text,
                color = Black
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectedDevicesScreen(
    onCommunicate: () -> Unit,
    onDevices: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Devices",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },

        bottomBar = {
            ConnectedBottomNavigation(
                selectedTab = "devices",
                onCommunicate = onCommunicate,
                onDevices = onDevices,
                onHistory = onHistory,
                onSettings = onSettings
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {

            /*
             * CONNECTION HEADER
             */

            Text(
                text = "Connection",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            /*
             * ACTIVE CONNECTION CARD
             */

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Charcoal
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        /*
                         * CONNECTED INDICATOR
                         */

                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    color = Color(0xFF4CAF50),
                                    shape = CircleShape
                                )
                        )

                        Spacer(
                            modifier = Modifier.width(10.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Connected",
                                color = White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )

                            Text(
                                text = "iTantra peer-to-peer link is active",
                                color = White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    /*
                     * COMMUNICATION MODE
                     */

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.08f)
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector = Icons.Default.Devices,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column {

                                Text(
                                    text = "Communication Mode",
                                    color = White,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(
                                    modifier = Modifier.height(2.dp)
                                )

                                Text(
                                    text = "Offline • Peer-to-Peer",
                                    color = White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            /*
             * DEVICE INFORMATION
             */

            Text(
                text = "Connected Device",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F5F5)
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    /*
                     * DEVICE ICON
                     */

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = Color(0xFFFFE8ED),
                                shape = CircleShape
                            ),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Devices,

                            contentDescription = null,

                            tint = Maroon,

                            modifier =
                                Modifier.size(26.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(14.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "iTantra Device",
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = "Connected and ready",
                            color = Color.Gray,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }

                    /*
                     * ACTIVE STATUS
                     */

                    Text(
                        text = "Active",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        style =
                            MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            /*
             * QUICK INFORMATION
             */

            Text(
                text = "Connection Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF8F8F8)
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Network",
                                color = Color.Gray,
                                style =
                                    MaterialTheme.typography.bodySmall
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )

                            Text(
                                text = "Local Peer-to-Peer",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Status",
                                color = Color.Gray,
                                style =
                                    MaterialTheme.typography.bodySmall
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )

                            Text(
                                text = "Online",
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text =
                            "Messages and voice communication are transferred directly between connected iTantra devices.",
                        color = Color.Gray,
                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            /*
             * RETURN TO COMMUNICATION
             */

            Button(
                modifier = Modifier.fillMaxWidth(),

                onClick = onCommunicate,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Maroon
                ),

                shape = RoundedCornerShape(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Start Communicating"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    selectedLanguage: String,
    onCommunicate: () -> Unit,
    onDevices: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },

        bottomBar = {
            ConnectedBottomNavigation(
                selectedTab = "settings",
                onCommunicate = onCommunicate,
                onDevices = onDevices,
                onHistory = onHistory,
                onSettings = onSettings
            )
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {

            Text(
                text = "Communication Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Manage your iTantra communication preferences",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            /*
             * LANGUAGE
             */

            Text(
                text = "Language",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF8F8F8)
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                color = Color(0xFFFFE8ED),
                                shape = CircleShape
                            ),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = Maroon,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(14.dp)
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Selected Language",
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text = selectedLanguage,
                            color = Maroon,
                            style =
                                MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            /*
             * COMMUNICATION MODE
             */

            Text(
                text = "Communication",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Charcoal
                )
            ) {

                Column(
                    modifier =
                        Modifier.padding(18.dp)
                ) {

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Devices,

                            contentDescription = null,

                            tint = White,

                            modifier =
                                Modifier.size(26.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )

                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Communication Mode",

                                color = White,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    "Offline • Peer-to-Peer",

                                color =
                                    White.copy(alpha = 0.7f),

                                style =
                                    MaterialTheme.typography.bodySmall
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color =
                                        Color(0xFF1B5E20),

                                    shape =
                                        RoundedCornerShape(20.dp)
                                )
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                )
                        ) {

                            Text(
                                text = "Active",

                                color = White,

                                style =
                                    MaterialTheme.typography.labelSmall,

                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            /*
             * APP INFORMATION
             */

            Text(
                text = "About iTantra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF8F8F8)
                )
            ) {

                Column(
                    modifier =
                        Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "iTantra",

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.Bold,

                        color = Maroon
                    )

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Indian Multilingual Voice Communication",

                        color = Black,

                        style =
                            MaterialTheme.typography.bodyMedium
                    )

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Offline multilingual communication over peer-to-peer links.",

                        color = Color.Gray,

                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            /*
             * STATUS
             */

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(
                            color = Color(0xFF2E7D32),
                            shape = CircleShape
                        )
                )

                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )

                Text(
                    text =
                        "Offline communication ready",

                    color =
                        Color(0xFF2E7D32),

                    style =
                        MaterialTheme.typography.bodySmall,

                    fontWeight =
                        FontWeight.Medium
                )
            }
        }
    }
}
@Composable
fun ConnectedBottomNavigation(
    selectedTab: String,
    onCommunicate: () -> Unit,
    onDevices: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    NavigationBar(
        containerColor = White
    ) {

        NavigationBarItem(
            selected = selectedTab == "communicate",

            onClick = onCommunicate,

            icon = {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Communicate"
                )
            },

            label = {
                Text("Communicate")
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Maroon,
                selectedTextColor = Maroon,
                indicatorColor = Color(0xFFFFE8ED),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = selectedTab == "devices",

            onClick = onDevices,

            icon = {
                Icon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = "Devices"
                )
            },

            label = {
                Text("Devices")
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Maroon,
                selectedTextColor = Maroon,
                indicatorColor = Color(0xFFFFE8ED),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = selectedTab == "history",

            onClick = onHistory,

            icon = {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "History"
                )
            },

            label = {
                Text("History")
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Maroon,
                selectedTextColor = Maroon,
                indicatorColor = Color(0xFFFFE8ED),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = selectedTab == "settings",

            onClick = onSettings,

            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            },

            label = {
                Text("Settings")
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Maroon,
                selectedTextColor = Maroon,
                indicatorColor = Color(0xFFFFE8ED),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}

/* ---------------------------------------------------------
   LANGUAGE CODE HELPER
   --------------------------------------------------------- */

private fun languageToCode(
    language: String
): String {

    return when (language) {

        "தமிழ்" -> "ta"
        "हिन्दी" -> "hi"
        "తెలుగు" -> "te"
        "ಕನ್ನಡ" -> "kn"
        "മലയാളം" -> "ml"
        "বাংলা" -> "bn"
        "मराठी" -> "mr"
        "ગુજરાતી" -> "gu"
        "ਪੰਜਾਬੀ" -> "pa"
        "اردو" -> "ur"
        "English" -> "en"

        else -> "ta"
    }
}
fun shortArrayToPcm16(
    samples: ShortArray
): ByteArray {

    val bytes = ByteArray(samples.size * 2)

    for (i in samples.indices) {

        val value = samples[i].toInt()

        bytes[i * 2] =
            (value and 0xFF).toByte()

        bytes[i * 2 + 1] =
            ((value shr 8) and 0xFF).toByte()
    }

    return bytes
}