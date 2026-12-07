package amethyst.pvp.remote;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.codedisaster.steamworks.SteamAPI;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Locale;
import pvp_in_the_spire.AutomaticSocketServer;
import pvp_in_the_spire.MultiSocketServer;
import pvp_in_the_spire.screens.Buttons.AsServerButton;

/**
 * Shared helpers for the PvP In The Spire remote-play compatibility patch.
 *
 * <p>The Amethyst Android runtime replaces the Steamworks bindings with a纯 Java emulation whose
 * matchmaking / P2P entry points are stubs (lobby list is always empty, createLobby always fails,
 * no P2P packet can ever be sent or received). In that environment the mod's Steam lobby and Steam
 * friend connection are dead ends, while its plain TCP/IP transport works normally.
 */
public final class RemoteSupport {

    /** System property the Amethyst launcher watches to pop up the in-game Android keyboard. */
    public static final String KEYBOARD_REQUEST_PROPERTY = "amethyst.in_game_keyboard_request";

    /** Request source understood by the launcher's "text preview" keyboard dialog. */
    public static final String KEYBOARD_REQUEST_SOURCE = "system_keyboard_preview:pvp_in_the_spire_ip";

    /** Characters a remote address may contain (IPv4 / host name free form is not needed). */
    public static final String ALLOWED_ADDRESS_CHARS = "0123456789.:";

    /**
     * Same limit as the mod's own {@code IpInputProcessor}, plus one character so that a full
     * "255.255.255.255:65535" address still fits.
     */
    public static final int MAX_ADDRESS_LENGTH = 21;

    /** The mod's original 30 ms connect timeout cannot survive a real internet round trip. */
    public static final int CONNECT_TIMEOUT_MS = 6000;

    private static final String LAST_ADDRESS_FILE = "pvp_remote_last_address.txt";
    private static final String TAG = "[PvPRemote] ";

    private static Boolean steamMultiplayerUsable = null;

    /** "ip:port" the host must hand to the friends; null while this device is not hosting. */
    private static String hostAddress = null;

    private RemoteSupport() {
    }

    /** True only when real Steam lobbies / P2P networking are available. */
    public static boolean isSteamMultiplayerUsable() {
        Boolean cached = steamMultiplayerUsable;
        if (cached != null) {
            return cached.booleanValue();
        }
        boolean result;
        try {
            result = !hasEmulatedSteamRuntime() && SteamAPI.isSteamRunning();
        } catch (Throwable t) {
            result = false;
        }
        steamMultiplayerUsable = Boolean.valueOf(result);
        return result;
    }

    /**
     * The Amethyst runtime ships a pure-Java {@code AmethystSteamRuntime} replacement for the native
     * Steamworks library. Its presence means Steam lobbies and Steam P2P are emulated (no-ops).
     */
    private static boolean hasEmulatedSteamRuntime() {
        try {
            Class.forName("com.codedisaster.steamworks.AmethystSteamRuntime", false,
                    RemoteSupport.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Connects with a timeout that also works across the internet (used from the instrumentation). */
    public static void connectWithLongerTimeout(Socket socket, SocketAddress address) throws IOException {
        socket.connect(address, CONNECT_TIMEOUT_MS);
        tuneSocket(socket);
    }

    /**
     * Disables Nagle's algorithm on a game socket.
     *
     * <p>The whole PvP protocol is made of tiny request/response packets. With Nagle enabled every
     * segment waits for the delayed ACK of the previous one, which on a mobile network adds tens to
     * hundreds of milliseconds per exchange and makes the latency grow turn after turn.
     */
    public static void tuneSocket(Socket socket) {
        if (socket == null || socket.isClosed()) {
            return;
        }
        try {
            socket.setTcpNoDelay(true);
        } catch (Throwable t) {
            log("disabling Nagle failed: " + t);
        }
        try {
            socket.setKeepAlive(true);
        } catch (Throwable ignored) {
            // optional
        }
    }

    // ------------------------------------------------------------------ hosting address

    /**
     * Remembers the address announced to the friends. The mod itself writes the same text into the
     * IP input field, but switches to the lobby configuration page in the very same frame, so the
     * host never gets a chance to read it.
     */
    public static void setHostAddress(String address) {
        String clean = sanitizeAddress(address);
        hostAddress = clean.isEmpty() ? null : clean;
        if (hostAddress != null) {
            log("hosting on " + hostAddress);
        }
    }

    public static String getHostAddress() {
        return hostAddress;
    }

    public static void clearHostAddress() {
        hostAddress = null;
    }

    /** The "ip:port" a friend has to type in: a reachable local address plus the real game port. */
    public static String buildHostAddress(int idPort) {
        String ip = findBestLanAddress();
        if (!looksLikeIpv4(ip)) {
            try {
                ip = AsServerButton.getLocalIp();
            } catch (Throwable t) {
                log("reading the local IP failed: " + t);
            }
        }
        if (!looksLikeIpv4(ip)) {
            return null;
        }
        return ip + ":" + idPort;
    }

    private static boolean looksLikeIpv4(String value) {
        if (value == null || value.length() < 7 || value.length() > 15) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if ((c < '0' || c > '9') && c != '.') {
                return false;
            }
        }
        return value.indexOf('.') > 0;
    }

    /**
     * Picks the address a friend can actually reach. The parent's helper returns whatever interface
     * comes first, which on Android is often the mobile-data interface instead of Wi-Fi.
     */
    public static String findBestLanAddress() {
        String best = null;
        int bestScore = Integer.MIN_VALUE;
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (networkInterface == null || networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }
                String name = networkInterface.getName() == null
                        ? "" : networkInterface.getName().toLowerCase(Locale.US);
                int bonus = interfaceBonus(name);
                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses != null && addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (!(address instanceof Inet4Address) || address.isLoopbackAddress()
                            || address.isLinkLocalAddress()) {
                        continue;
                    }
                    String host = address.getHostAddress();
                    if (!looksLikeIpv4(host)) {
                        continue;
                    }
                    int score = addressScore(host) + bonus;
                    if (score > bestScore) {
                        bestScore = score;
                        best = host;
                    }
                }
            }
        } catch (Throwable t) {
            log("enumerating the network interfaces failed: " + t);
        }
        return best;
    }

    private static int addressScore(String host) {
        if (host.startsWith("192.168.")) {
            return 40;
        }
        if (host.startsWith("10.")) {
            return 30;
        }
        if (isPrivate172(host)) {
            return 25;
        }
        return 10;
    }

    private static boolean isPrivate172(String host) {
        if (!host.startsWith("172.")) {
            return false;
        }
        int end = host.indexOf('.', 4);
        if (end < 0) {
            return false;
        }
        try {
            int second = Integer.parseInt(host.substring(4, end));
            return second >= 16 && second <= 31;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static int interfaceBonus(String name) {
        if (name.startsWith("wlan") || name.contains("wifi") || name.contains("wi-fi")) {
            return 8;
        }
        if (name.startsWith("eth")) {
            return 6;
        }
        if (name.contains("ap") || name.contains("softap")) {
            return 5;
        }
        if (name.startsWith("tun") || name.startsWith("tap") || name.contains("tailscale")) {
            return 4;
        }
        if (name.startsWith("rmnet") || name.contains("ccmni") || name.contains("pdp")) {
            return -10;
        }
        return 0;
    }

    // ------------------------------------------------------------------ room sockets

    /**
     * Closes the listening socket of the current room. The mod only drops its {@code globalServer}
     * reference when a room is left, so the {@code ServerSocket} stays bound and a second room on
     * the same port fails silently with a {@code BindException}.
     */
    public static void releaseRoomServer() {
        AutomaticSocketServer server = AutomaticSocketServer.globalServer;
        AutomaticSocketServer.globalServer = null;
        if (!(server instanceof MultiSocketServer)) {
            return;
        }
        MultiSocketServer multi = (MultiSocketServer) server;
        if (multi.clientList != null) {
            multi.clientList.clear();
        }
        if (multi.clientManager == null) {
            return;
        }
        try {
            if (multi.clientManager.serverSocket != null) {
                multi.clientManager.serverSocket.close();
            }
        } catch (Throwable t) {
            log("closing the room socket failed: " + t);
        }
        try {
            if (multi.clientManager.executorService != null) {
                multi.clientManager.executorService.shutdownNow();
            }
        } catch (Throwable t) {
            log("stopping the room accept thread failed: " + t);
        }
        log("room socket released");
    }

    // ------------------------------------------------------------------ address text helpers

    public static String sanitizeAddress(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < raw.length() && builder.length() < MAX_ADDRESS_LENGTH; i++) {
            char c = raw.charAt(i);
            if ((c >= '0' && c <= '9') || c == '.' || c == ':') {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    public static String loadLastAddress() {
        try {
            FileHandle handle = Gdx.files.local(LAST_ADDRESS_FILE);
            if (handle != null && handle.exists()) {
                return sanitizeAddress(handle.readString("UTF-8").trim());
            }
        } catch (Throwable ignored) {
            // storage is optional, never let it break the menu
        }
        return "";
    }

    public static void saveLastAddress(String address) {
        String clean = sanitizeAddress(address);
        if (clean.isEmpty()) {
            return;
        }
        try {
            Gdx.files.local(LAST_ADDRESS_FILE).writeString(clean, false, "UTF-8");
        } catch (Throwable ignored) {
            // storage is optional
        }
    }

    // ------------------------------------------------------------------ Android keyboard bridge

    public static String keyboardRequestPath() {
        try {
            return System.getProperty(KEYBOARD_REQUEST_PROPERTY, "").trim();
        } catch (Throwable t) {
            return "";
        }
    }

    public static boolean isAndroidKeyboardAvailable() {
        return !keyboardRequestPath().isEmpty();
    }

    /** Asks the launcher to show the Android text keyboard; the result arrives as typed characters. */
    public static void requestAddressKeyboard(String initialText) {
        String path = keyboardRequestPath();
        if (path.isEmpty()) {
            return;
        }
        Object lock = RemoteSupport.class;
        synchronized (lock) {
            try {
                writeKeyboardRequest(new File(path), initialText == null ? "" : initialText);
            } catch (Throwable ignored) {
                // never break the menu because of the keyboard bridge
            }
        }
    }

    private static void writeKeyboardRequest(File requestFile, String initialText) throws IOException {
        File parent = requestFile.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            return;
        }
        Writer writer = null;
        try {
            writer = new FileWriter(requestFile, false);
            writer.write(KEYBOARD_REQUEST_SOURCE);
            writer.write('\n');
            writer.write(Long.toString(System.currentTimeMillis()));
            writer.write('\n');
            writer.write(encode(initialText));
            writer.write('\n');
            writer.write(encode(ALLOWED_ADDRESS_CHARS));
            writer.write('\n');
            writer.write(Integer.toString(MAX_ADDRESS_LENGTH));
            writer.write('\n');
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
    }

    private static String encode(String value) {
        String safe = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safe.getBytes(StandardCharsets.UTF_8));
    }

    public static String decodeKeyboardPayload(String payload) {
        if (payload == null || payload.isEmpty()) {
            return null;
        }
        try {
            return new String(Base64.getDecoder().decode(payload), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 同时写控制台（进 SlayTheSpire.log）和我自己的小日志文件（pvp-diag.log）。
     *
     * <p>游戏主日志在装了上百个 mod 时会涨到几十 MB，手机上根本发不出来，
     * 所以这里额外落一份只含关键行的文件，见 {@link DiagnosticFileLog}。
     */
    public static void log(String message) {
        System.out.println(TAG + message);
        try {
            DiagnosticFileLog.installOnce();
            DiagnosticFileLog.write(TAG + message);
        } catch (Throwable ignored) {
            // 记录失败绝不影响游戏流程
        }
    }
}
