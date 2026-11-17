(function () {
    if (!requireAuth()) {
        return;
    }

    const WS_URL = buildAuthUrl('ws://localhost:8080/websocket/chat/vikas');
    let socket = null;
    let reconnectDelay = 1000; // start 1s
    const MAX_RECONNECT_DELAY = 30000; // 30s
    const queued = [];

    // DOM handles (if present)
    const sendBtn = document.getElementById('send');
    const inputMessage = document.getElementById('message');
    const messagesBox = document.getElementById('chat-messages');
    const statusEl = document.getElementById('ws-status');

    function log(...args) {
        console.log('[ws]', ...args);
    }

    function updateStatus(text) {
        if (statusEl) statusEl.textContent = text;
        else log('status:', text);
    }

    function appendMessage(text, cls) {
        if (!messagesBox) {
            log(`${cls || 'msg'}:`, text);
            return;
        }
        const messageElement = document.createElement('h3');
        messageElement.textContent = text;
        if (cls) messageElement.classList.add(cls);
        messagesBox.appendChild(messageElement);
        // keep newest visible
        messagesBox.scrollTop = messagesBox.scrollHeight;
    }

    function connect() {
        socket = new WebSocket(WS_URL);
        updateStatus('connecting');

        socket.addEventListener('open', () => {
            log('connected');
            updateStatus('connected');
            reconnectDelay = 1000;
            // flush queued messages
            while (queued.length && socket && socket.readyState === WebSocket.OPEN) {
                socket.send(queued.shift());
            }
        });

        socket.addEventListener('message', (ev) => {
            // try parse JSON, fallback to raw text
            let payload = ev.data;
            try {
                const obj = JSON.parse(ev.data);
                payload = typeof obj === 'string' ? obj : JSON.stringify(obj);
            } catch (e) {
                // not JSON — keep raw
            }
            appendMessage(payload, 'remote');
        });

        socket.addEventListener('close', (ev) => {
            log('closed', ev.code, ev.reason);
            updateStatus('disconnected');
            scheduleReconnect();
        });

        socket.addEventListener('error', (err) => {
            log('error', err);
            updateStatus('error');
            // socket will usually fire close after error
        });
    }

    function scheduleReconnect() {
        updateStatus(`reconnecting in ${Math.round(reconnectDelay/1000)}s`);
        setTimeout(() => {
            reconnectDelay = Math.min(MAX_RECONNECT_DELAY, reconnectDelay * 1.5);
            connect();
        }, reconnectDelay);
    }

    function sendMessage(text) {
        if (!text || !text.toString().trim()) return;
        const payload = text.toString();
        if (socket && socket.readyState === WebSocket.OPEN) {
            socket.send(payload);
            appendMessage(payload, 'local');
        } else {
            // queue while disconnected
            queued.push(payload);
            appendMessage('(queued) ' + payload, 'local-queued');
            updateStatus('queued message');
        }
    }

    // Wire UI if elements exist
    if (sendBtn) {
        sendBtn.addEventListener('click', (e) => {
            e.preventDefault();
            const text = inputMessage ? inputMessage.value : '';
            sendMessage(text);
            if (inputMessage) inputMessage.value = '';
            if (inputMessage) inputMessage.focus();
        });
    }

    if (inputMessage) {
        inputMessage.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                const text = inputMessage.value;
                sendMessage(text);
                inputMessage.value = '';
            }
        });
    }

    // expose a simple global API for debugging
    window.chatSocket = {
        connect: connect,
        send: sendMessage,
        close: () => socket && socket.close(),
        get readyState() { return socket ? socket.readyState : WebSocket.CLOSED; }
    };

    // cleanly close on page unload
    window.addEventListener('beforeunload', () => {
        if (socket && socket.readyState === WebSocket.OPEN) socket.close();
    });

    // auto-connect
    connect();
})();