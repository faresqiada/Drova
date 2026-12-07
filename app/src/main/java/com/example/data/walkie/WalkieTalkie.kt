package com.example.data.walkie

import android.content.Context
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import java.util.concurrent.Executors

/** What the walkie-talkie button is doing right now. */
sealed interface WalkieState {
    data object Idle : WalkieState
    data object Connecting : WalkieState
    data object Live : WalkieState
    data class Failed(val messageAr: String) : WalkieState
}

/**
 * Walkie-talkie over WebRTC: the restaurant holds the button, the captain hears it live in the app.
 *
 * Signaling rides on Realtime Database at walkie/{orderId}:
 *   offer / answer                 the two session descriptions
 *   callerCandidates               restaurant's ICE candidates
 *   calleeCandidates               captain's ICE candidates
 *
 * Media never touches Firebase. Without a TURN relay the peer-to-peer link can fail on mobile
 * networks behind CGNAT; when that happens the button reports it instead of going silent.
 */
class WalkieTalkie(private val context: Context) {

    private val _state = MutableStateFlow<WalkieState>(WalkieState.Idle)
    val state: StateFlow<WalkieState> = _state.asStateFlow()

    private val database: FirebaseDatabase? by lazy {
        // google-services.json predates Realtime Database, so the instance is opened by URL.
        runCatching { FirebaseDatabase.getInstance(DATABASE_URL) }
            .recoverCatching { FirebaseDatabase.getInstance() }
            .getOrNull()
    }

    private var factory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var audioSource: AudioSource? = null
    private var audioTrack: AudioTrack? = null
    private var currentOrderId: String? = null
    private var asCaller = false
    private var answerListener: ValueEventListener? = null
    private var offerListener: ValueEventListener? = null
    private var candidateListener: ChildEventListener? = null
    private val executor = Executors.newSingleThreadExecutor()

    /** Restaurant side: hold to talk. */
    fun startTalking(orderId: String) {
        if (_state.value == WalkieState.Connecting || _state.value == WalkieState.Live) return
        val root = channel(orderId) ?: return fail("خدمة الإرسال المباشر غير مهيأة.")
        _state.value = WalkieState.Connecting
        currentOrderId = orderId
        asCaller = true
        runCatching {
            root.removeValue()
            val pc = createPeerConnection() ?: error("peer connection")
            val track = createAudioTrack() ?: error("audio track")
            pc.addTrack(track, listOf(STREAM_ID))
            pc.createOffer(object : SdpAdapter() {
                override fun onCreateSuccess(sdp: SessionDescription) {
                    pc.setLocalDescription(SdpAdapter(), sdp)
                    root.child(OFFER).setValue(mapOf("type" to "offer", "sdp" to sdp.description))
                }
            }, MediaConstraints())
            listenForAnswer(pc, root)
            listenForCandidates(pc, root.child(CALLEE_CANDIDATES))
        }.onFailure { fail("تعذر بدء الاتصال. جرّب تاني.") }
    }

    /** Restaurant side: release the button. */
    fun stopTalking() {
        if (!asCaller) return
        teardown()
    }

    /** Captain side: auto-answer anything the restaurant sends for this order. */
    fun listenForIncoming(orderId: String) {
        val root = channel(orderId) ?: return
        if (currentOrderId == orderId && offerListener != null) return
        stopListening()
        currentOrderId = orderId
        asCaller = false
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val sdp = snapshot.child("sdp").getValue(String::class.java) ?: return
                if (_state.value == WalkieState.Live) return
                answer(orderId, sdp)
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }
        offerListener = listener
        root.child(OFFER).addValueEventListener(listener)
    }

    fun stopListening() {
        val root = currentOrderId?.let { runCatching { database?.getReference("$ROOT/$it") }.getOrNull() }
        offerListener?.let { root?.child(OFFER)?.removeEventListener(it) }
        offerListener = null
        if (!asCaller) teardown()
    }

    private fun answer(orderId: String, offerSdp: String) {
        val root = channel(orderId) ?: return
        _state.value = WalkieState.Connecting
        runCatching {
            val pc = createPeerConnection() ?: error("peer connection")
            createAudioTrack()
            val offer = SessionDescription(SessionDescription.Type.OFFER, offerSdp)
            pc.setRemoteDescription(object : SdpAdapter() {
                override fun onSetSuccess() {
                    pc.createAnswer(object : SdpAdapter() {
                        override fun onCreateSuccess(sdp: SessionDescription) {
                            pc.setLocalDescription(SdpAdapter(), sdp)
                            root.child(ANSWER).setValue(mapOf("type" to "answer", "sdp" to sdp.description))
                        }
                    }, MediaConstraints())
                }
            }, offer)
            listenForCandidates(pc, root.child(CALLER_CANDIDATES))
        }.onFailure { fail("تعذر استقبال الصوت.") }
    }

    private fun listenForAnswer(pc: PeerConnection, root: DatabaseReference) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val sdp = snapshot.child("sdp").getValue(String::class.java) ?: return
                val answer = SessionDescription(SessionDescription.Type.ANSWER, sdp)
                pc.setRemoteDescription(SdpAdapter(), answer)
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }
        answerListener = listener
        root.child(ANSWER).addValueEventListener(listener)
    }

    private fun listenForCandidates(pc: PeerConnection, reference: DatabaseReference) {
        val listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val sdpMid = snapshot.child("sdpMid").getValue(String::class.java) ?: return
                val sdpMLineIndex = snapshot.child("sdpMLineIndex").getValue(Int::class.java) ?: 0
                val candidate = snapshot.child("candidate").getValue(String::class.java) ?: return
                runCatching { pc.addIceCandidate(IceCandidate(sdpMid, sdpMLineIndex, candidate)) }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) = Unit
            override fun onChildRemoved(snapshot: DataSnapshot) = Unit
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) = Unit
            override fun onCancelled(error: DatabaseError) = Unit
        }
        candidateListener = listener
        reference.addChildEventListener(listener)
    }

    private fun channel(orderId: String): DatabaseReference? {
        val db = database ?: run {
            fail("الإرسال المباشر محتاج تفعيل Realtime Database في المشروع.")
            return null
        }
        return db.getReference("$ROOT/$orderId")
    }

    private fun createPeerConnection(): PeerConnection? {
        if (factory == null) {
            runCatching {
                PeerConnectionFactory.initialize(
                    PeerConnectionFactory.InitializationOptions.builder(context)
                        .createInitializationOptions()
                )
            }
        }
        val connectionFactory = factory ?: PeerConnectionFactory.builder()
            .setOptions(PeerConnectionFactory.Options())
            .createPeerConnectionFactory()
            .also { factory = it }
        val config = PeerConnection.RTCConfiguration(iceServers()).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            bundlePolicy = PeerConnection.BundlePolicy.MAXBUNDLE
            rtcpMuxPolicy = PeerConnection.RtcpMuxPolicy.REQUIRE
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }
        val pc = connectionFactory.createPeerConnection(config, peerObserver()) ?: return null
        peerConnection = pc
        return pc
    }

    private fun createAudioTrack(): AudioTrack? {
        val connectionFactory = factory ?: return null
        val source = connectionFactory.createAudioSource(MediaConstraints())
        audioSource = source
        val track = connectionFactory.createAudioTrack("drova_audio", source)
        audioTrack = track
        return track
    }

    private fun iceServers(): List<PeerConnection.IceServer> {
        val servers = mutableListOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
            PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer()
        )
        if (TURN_USER.isNotBlank() && TURN_CREDENTIAL.isNotBlank()) {
            TURN_URLS.filter { it.isNotBlank() }.forEach { url ->
                runCatching {
                    servers += PeerConnection.IceServer.builder(url)
                        .setUsername(TURN_USER)
                        .setPassword(TURN_CREDENTIAL)
                        .createIceServer()
                }
            }
        }
        return servers
    }

    private fun peerObserver() = object : PeerConnection.Observer {
        override fun onIceCandidate(candidate: IceCandidate) {
            val root = currentOrderId?.let { runCatching { database?.getReference("$ROOT/$it") }.getOrNull() } ?: return
            val target = if (asCaller) root.child(CALLER_CANDIDATES) else root.child(CALLEE_CANDIDATES)
            target.push().setValue(
                mapOf(
                    "sdpMid" to candidate.sdpMid,
                    "sdpMLineIndex" to candidate.sdpMLineIndex,
                    "candidate" to candidate.sdp
                )
            )
        }

        override fun onIceCandidatesRemoved(candidates: Array<IceCandidate>) = Unit
        override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState) {
            when (newState) {
                PeerConnection.IceConnectionState.CONNECTED,
                PeerConnection.IceConnectionState.COMPLETED -> _state.value = WalkieState.Live

                PeerConnection.IceConnectionState.FAILED -> fail(FAILED_MESSAGE)
                PeerConnection.IceConnectionState.DISCONNECTED ->
                    if (_state.value == WalkieState.Live) fail(FAILED_MESSAGE)

                else -> Unit
            }
        }

        override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
        override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState) = Unit
        override fun onSignalingChange(newState: PeerConnection.SignalingState) = Unit
        override fun onAddStream(stream: MediaStream) = Unit
        override fun onRemoveStream(stream: MediaStream) = Unit
        override fun onDataChannel(channel: DataChannel) = Unit
        override fun onRenegotiationNeeded() = Unit
        override fun onAddTrack(receiver: RtpReceiver, streams: Array<MediaStream>) = Unit
        override fun onTrack(transceiver: RtpTransceiver) = Unit
    }

    private fun fail(message: String) {
        _state.value = WalkieState.Failed(message)
        teardown(keepState = true)
    }

    private fun teardown(keepState: Boolean = false) {
        answerListener?.let { listener ->
            currentOrderId?.let { id ->
                runCatching { database?.getReference("$ROOT/$id/answer")?.removeEventListener(listener) }
            }
        }
        answerListener = null
        candidateListener?.let { listener ->
            currentOrderId?.let { id ->
                runCatching { database?.getReference("$ROOT/$id/callerCandidates")?.removeEventListener(listener) }
                runCatching { database?.getReference("$ROOT/$id/calleeCandidates")?.removeEventListener(listener) }
            }
        }
        candidateListener = null
        runCatching {
            val pc = peerConnection
            val track = audioTrack
            if (pc != null && track != null) {
                pc.senders.firstOrNull { it.track()?.id() == track.id() }?.let { sender -> pc.removeTrack(sender) }
            }
        }
        runCatching { audioTrack?.dispose() }
        runCatching { audioSource?.dispose() }
        runCatching { peerConnection?.close() }
        runCatching { peerConnection?.dispose() }
        audioTrack = null
        audioSource = null
        peerConnection = null
        asCaller = false
        if (!keepState) {
            _state.value = WalkieState.Idle
            currentOrderId = null
        }
    }

    fun release() {
        stopListening()
        teardown()
        runCatching { factory?.dispose() }
        factory = null
        executor.shutdown()
    }

    /** No-op SDP callbacks; the flow only needs success paths. */
    private open class SdpAdapter : SdpObserver {
        override fun onCreateSuccess(sdp: SessionDescription) = Unit
        override fun onSetSuccess() = Unit
        override fun onCreateFailure(error: String) = Unit
        override fun onSetFailure(error: String) = Unit
    }

    companion object {
        private const val ROOT = "walkie"
        private const val OFFER = "offer"
        private const val ANSWER = "answer"
        private const val CALLER_CANDIDATES = "callerCandidates"
        private const val CALLEE_CANDIDATES = "calleeCandidates"
        private const val STREAM_ID = "drova-walkie"

        /** The project's Realtime Database (europe-west1), used for signaling only. */
        const val DATABASE_URL = "https://drova-92fc8-default-rtdb.europe-west1.firebasedatabase.app"

        const val FAILED_MESSAGE = "تعذر الاتصال المباشر. جرّب تاني أو ابعت رسالة صوتية."

        /**
         * No TURN relay is configured: the public Open Relay host now resolves to 192.0.2.1
         * (a documentation address) and answers no Allocate request on UDP 80, UDP 443,
         * TCP 443 or TLS 443, so listing it only delays ICE gathering.
         * STUN alone reaches the relay-free paths; behind carrier NAT the button reports
         * the failure instead of going silent. Fill these three when a real relay exists.
         */
        var TURN_URLS: List<String> = emptyList()
        var TURN_USER: String = ""
        var TURN_CREDENTIAL: String = ""
    }
}
