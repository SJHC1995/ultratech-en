// Minimal local MC Pilot protocol client. No global MCP configuration changes.
// Protocol reference: kzheart/mc-pilot v0.20.2, protocol/actions.json.
import { randomUUID } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
const [action, raw = '{}'] = process.argv.slice(2);
if (!action) throw new Error('Usage: node scripts/mc-pilot-call.mjs action [json-params]');
const port = Number(process.env.MCT_CLIENT_WS_PORT || 25564);
if (!Number.isInteger(port) || port < 1024 || port > 65535) throw new Error('Invalid local port');
const request = { id: randomUUID(), action, params: JSON.parse(raw.startsWith('@') ? readFileSync(raw.slice(1), 'utf8') : raw), timeoutMs: 60000 };
// A valid resource snapshot is required before scripted hot reloads. This is a
// preflight, not a lock: never build resources concurrently with a reload.
const commandText = action === 'input.type' ? request.params.text : action === 'chat.command' ? request.params.command : '';
if (typeof commandText === 'string' && /^\/?copper_e2_reload$/.test(commandText.trim())) {
    const guard = fileURLToPath(new URL('./check-client-resource-snapshot.py', import.meta.url));
    const result = spawnSync('python', [guard, '--quick'], { encoding: 'utf8', windowsHide: true, timeout: 20000 });
    if (result.error || result.status !== 0) {
        throw new Error('Resource reload blocked by local preflight: ' + (result.error?.message || result.stdout || result.stderr));
    }
}
const socket = new WebSocket(`ws://127.0.0.1:${port}`);
const timeout = setTimeout(() => { console.error('Local MC Pilot request timed out'); socket.close(); process.exitCode = 1; }, 65000);
socket.addEventListener('open', () => socket.send(JSON.stringify(request)));
socket.addEventListener('message', event => {
    const reply = JSON.parse(String(event.data));
    if (reply.id !== request.id) return;
    console.log(JSON.stringify(reply, null, 2));
    if (!reply.success) process.exitCode = 1;
    clearTimeout(timeout);
    socket.close();
});
socket.addEventListener('error', () => { clearTimeout(timeout); console.error('Cannot reach local MC Pilot'); process.exitCode = 1; });
